package totelum

import net.fabricmc.tinyremapper.IMappingProvider
import net.fabricmc.tinyremapper.OutputConsumerPath
import net.fabricmc.tinyremapper.TinyRemapper
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.*
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Nombres de Mojang para los Forge que no los tienen (1.13.2, 1.14.2 y 1.14.3) y para el que no se recompila con ellos (1.16.1).
 *
 * Los números SRG (func_12345, field_12345) no cambian de una versión a otra, así que el nombre de Mojang de cada método y
 * campo se busca con su número en la 1.14.4, la primera que los tiene, o en la suya si es posterior. Las clases se casan por los números que comparten.
 * Lo que no estaba en la 1.14.4 se queda con su nombre de MCP.
 *
 * Se hace una vez y se guarda en .tools/mapeos: es solo para compilar y no se reparte.
 */
internal class NombresForge(tools: File, private val mc: String, private val canal: String, private val versionMcp: String) {
    private val de = if (mc.startsWith("1.13") || mc in setOf("1.14.2", "1.14.3")) "1.14.4" else mc

    private companion object {
        const val MCP = "https://maven.minecraftforge.net/de/oceanlabs/mcp"
        val NUMERO = Regex("^(func|field)_(\\d+)")

        /** Las que no comparten ningún número con la suya: enumerados y clases rehechas. */
        val A_MANO = mapOf(
            "1.13.2" to mapOf(
                "net.minecraft.world.InteractionHand" to "net/minecraft/util/EnumHand",
                "net.minecraft.world.InteractionResult" to "net/minecraft/util/EnumActionResult",
                "net.minecraft.world.phys.HitResult" to "net/minecraft/util/math/RayTraceResult",
                "net.minecraft.world.phys.HitResult\$Type" to "net/minecraft/util/math/RayTraceResult\$Type",
                "net.minecraft.world.level.block.RenderShape" to "net/minecraft/util/EnumBlockRenderType",
                "net.minecraft.world.entity.SpawnGroupData" to "net/minecraft/entity/IEntityLivingData",
                "net.minecraft.client.gui.GuiComponent" to "net/minecraft/client/gui/Gui",
                "net.minecraft.client.gui.screens.Screen" to "net/minecraft/client/gui/GuiScreen",
                "net.minecraft.client.model.EntityModel" to "net/minecraft/client/renderer/entity/model/ModelBase",
                "net.minecraft.world.level.block.state.BlockState" to "net/minecraft/block/state/IBlockState",
                // Lo que ahora se llama Potion es el frasco; antes era el efecto.
                "net.minecraft.world.effect.MobEffect" to "net/minecraft/potion/Potion",
                "net.minecraft.world.item.alchemy.Potion" to "net/minecraft/potion/PotionType",
                "net.minecraft.world.item.TridentItem" to "net/minecraft/item/ItemTrident",
                "net.minecraft.world.item.BedItem" to "net/minecraft/item/ItemBed",
                "net.minecraft.world.entity.monster.AbstractIllager" to "net/minecraft/entity/monster/AbstractIllager",
                "net.minecraft.world.entity.boss.EnderDragonPart" to "net/minecraft/entity/MultiPartEntityPart",
                "net.minecraft.world.entity.SpawnPlacements\$Type" to "net/minecraft/entity/EntitySpawnPlacementRegistry\$SpawnPlacementType",
                "net.minecraft.world.level.material.PushReaction" to "net/minecraft/block/material/EnumPushReaction",
                "net.minecraft.network.syncher.EntityDataSerializer" to "net/minecraft/network/datasync/DataSerializer",
            )
        )

        /** Forge ya tenía algo con el nombre de Mojang en la misma clase: se quedan con el de MCP. */
        val DE_MCP = setOf("field_70180_af", "func_174898_m", "field_71311_j", "func_177523_a", "func_238483_d_")

        fun numero(srg: String) = NUMERO.find(srg)?.value
    }

    private val carpeta = tools.resolve("mapeos/forge-$mc")
    /** "clase de Mojang" espacio "clase de MCP", con puntos y $. */
    val clases: File = carpeta.resolve("clases.txt")
    /** Clase, descriptor ("-" en los campos), nombre de MCP, de Mojang y SRG, separados por tabuladores. */
    val miembros: File = carpeta.resolve("miembros.txt")
    /** De los nombres de Mojang a los SRG, para el procesador de mixins. */
    val srg: File = carpeta.resolve("mojang-srg.tsrg")

    fun preparar() = synchronized(NombresForge::class.java) {
        if (!clases.isFile || !miembros.isFile) hacer()
        if (!srg.isFile) {
            val porClase = miembros.readLines().map { it.split('\t') }.groupBy { it[0] }
            srg.writeText(porClase.entries.joinToString("\n", postfix = "\n") { (c, filas) ->
                "$c $c\n" + filas.joinToString("\n") { f -> if (f[1] == "-") "\t${f[3]} ${f[4]}" else "\t${f[3]} ${f[1]} ${f[4]}" }
            })
        }
    }

    private class Clase(val obf: String, val mcp: String) {
        /** Nombre ofuscado, descriptor ofuscado o null, y SRG. */
        val miembros = ArrayList<Triple<String, String?, String>>()
        val numeros get() = miembros.mapNotNull { numero(it.third) }.toSet()
    }

    private fun tsrg(v: String): Map<String, Clase> {
        val salida = LinkedHashMap<String, Clase>()
        var actual: Clase? = null
        zip(MapeosViejos.bajar("$MCP/mcp_config/$v/mcp_config-$v.zip"), "config/joined.tsrg").lineSequence().filter { it.isNotBlank() }.forEach { l ->
            val p = l.trim().split(' ')
            if (l[0] != '\t') actual = Clase(p[0], p[1]).also { salida[p[0]] = it }
            else actual!!.miembros += if (p.size == 3) Triple(p[0], p[1], p[2]) else Triple(p[0], null, p[1])
        }
        return salida
    }

    private fun zip(datos: ByteArray, nombre: String): String {
        ZipInputStream(datos.inputStream()).use { z ->
            while (true) {
                val e = z.nextEntry ?: throw GradleException("Falta $nombre")
                if (e.name == nombre) return z.readBytes().toString(Charsets.UTF_8)
            }
        }
    }

    private fun hacer() {
        val nueva = tsrg(de)
        val vieja = tsrg(mc)

        // Mojang -> ofuscado de la 1.14.4: clases y, por su número, miembros.
        val mojangAObf = LinkedHashMap<String, String>()
        val lineas = MapeosViejos.mojang(de).toString(Charsets.UTF_8).lines().filter { it.isNotBlank() && !it.startsWith("#") }
        lineas.filter { it[0] != ' ' }.forEach { val (m, o) = it.removeSuffix(":").split(" -> "); mojangAObf[m] = o.replace('.', '/') }
        fun tipo(t: String): String = when (t) {
            "void" -> "V"; "int" -> "I"; "long" -> "J"; "float" -> "F"; "double" -> "D"; "boolean" -> "Z"; "byte" -> "B"; "char" -> "C"; "short" -> "S"
            else -> if (t.endsWith("[]")) "[" + tipo(t.dropLast(2)) else "L" + (mojangAObf[t] ?: t.replace('.', '/')) + ";"
        }
        val veces = HashMap<String, HashMap<String, Int>>()
        var dentro: Map<String, String> = emptyMap()
        val miembro = Regex("^\\s+(?:\\d+:\\d+:)?(\\S+) ([^\\s(]+)(?:\\(([^)]*)\\))? -> (\\S+)$")
        for (l in lineas) {
            if (l[0] != ' ') {
                dentro = nueva[mojangAObf[l.substringBefore(" -> ")]]?.miembros.orEmpty().associate { it.first + (it.second ?: "") to it.third }
                continue
            }
            val m = miembro.find(l) ?: continue
            val nombre = m.groupValues[2]
            if ("lambda$" in nombre || nombre.startsWith("<")) continue
            val desc = if (m.groups[3] == null) "" else m.groupValues[3].split(',').filter { it.isNotEmpty() }.joinToString("", "(", ")") { tipo(it) } + tipo(m.groupValues[1])
            val n = numero(dentro[m.groupValues[4] + desc] ?: continue) ?: continue
            veces.getOrPut(n) { HashMap() }.merge(nombre, 1, Int::plus)
        }
        val deMojang = veces.mapValues { (_, v) -> v.entries.sortedWith(compareBy({ -it.value }, { it.key })).first().key }

        // Clases: la que tenga más números de la suya; los que están en muchas clases valen menos.
        val donde = HashMap<String, MutableList<String>>()
        vieja.values.forEach { c -> c.numeros.forEach { donde.getOrPut(it) { ArrayList() } += c.mcp } }
        val existentes = vieja.values.map { it.mcp }.toSet()
        val casadas = LinkedHashMap<String, String>()
        for ((moj, obf) in mojangAObf) {
            val c = nueva[obf] ?: continue
            val numeros = c.numeros
            val votos = HashMap<String, Double>()
            numeros.forEach { i -> donde[i]?.let { d -> d.forEach { votos.merge(it, 1.0 / d.size, Double::plus) } } }
            val mejor = votos.entries.maxWithOrNull(compareBy({ it.value }, { it.key }))
            casadas[moj] = A_MANO[mc]?.get(moj) ?: when {
                c.mcp in existentes -> c.mcp
                mejor != null && (mejor.value >= 3 || mejor.value >= numeros.size * 0.3) -> mejor.key
                else -> continue
            }
        }
        // Las internas sin números, por el nombre de la de fuera.
        for ((moj, obf) in mojangAObf) {
            if (moj in casadas || '$' !in moj) continue
            val fuera = casadas[moj.substringBeforeLast('$')] ?: continue
            listOf(moj.substringAfterLast('$'), nueva[obf]?.mcp?.substringAfterLast('$')).map { "$fuera\$$it" }.firstOrNull { it in existentes }?.let { casadas[moj] = it }
        }

        val csv = MapeosViejos.bajar("$MCP/mcp_$canal/$versionMcp/mcp_$canal-$versionMcp.zip")
        val deMcp = listOf("methods.csv", "fields.csv").flatMap { zip(csv, it).lineSequence().drop(1) }.filter { ',' in it }
            .associate { val p = it.split(',', limit = 3); p[0] to p[1] }
        val clase = Regex("L([^;]+);")
        carpeta.mkdirs()
        val texto = StringBuilder()
        fun filas(c: Clase) = c.miembros.map { (_, desc, srg) ->
            val d = desc?.let { x -> clase.replace(x) { "L" + (vieja[it.groupValues[1]]?.mcp ?: it.groupValues[1]) + ";" } }
            Triple(d, srg, deMcp[srg] ?: srg)
        }
        fun mojang(srg: String) = if (srg in DE_MCP) null else numero(srg)?.let(deMojang::get)
        // Un método se llama igual en toda su familia: si en una clase choca con otro, en ninguna lleva el de Mojang.
        val chocan = HashSet<String>()
        for (c in vieja.values) {
            val usados = HashSet<String>()
            for ((d, srg, mcp) in filas(c).sortedBy { if (mojang(it.second) == null) 0 else 1 })
                if (!usados.add((mojang(srg) ?: mcp) + (d ?: ""))) chocan += srg
        }
        for (c in vieja.values) {
            for ((d, srg, mcp) in filas(c)) {
                val moj = if (srg in chocan) srg else mojang(srg) ?: mcp
                texto.append(c.mcp).append('\t').append(d ?: "-").append('\t').append(mcp).append('\t').append(moj).append('\t').append(srg).append('\n')
            }
        }
        miembros.writeText(texto.toString())
        clases.writeText(casadas.entries.joinToString("\n", postfix = "\n") { "${it.key} ${it.value.replace('/', '.')}" })
    }
}

/** Cambia los nombres de los métodos y campos de un jar con una tabla de [NombresForge]. */
@CacheableTask
abstract class RenombrarMiembros : DefaultTask() {
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE) abstract val entrada: ConfigurableFileCollection
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val miembros: RegularFileProperty
    @get:Classpath abstract val librerias: ConfigurableFileCollection
    /** Columnas de la tabla: 2 MCP, 3 Mojang, 4 SRG. */
    @get:Input abstract val desde: Property<Int>
    @get:Input abstract val hasta: Property<Int>
    @get:OutputFile abstract val salida: RegularFileProperty

    @TaskAction
    fun ejecutar() {
        val de = desde.get()
        val a = hasta.get()
        val filas = miembros.get().asFile.readLines().map { it.split('\t') }.filter { it[de] != it[a] }
        val renombrador = TinyRemapper.newRemapper().ignoreFieldDesc(true).ignoreConflicts(true).threads(2)
            .withMappings { salida ->
                for (f in filas) {
                    val m = IMappingProvider.Member(f[0], f[de], if (f[1] == "-") "" else f[1])
                    if (f[1] == "-") salida.acceptField(m, f[a]) else salida.acceptMethod(m, f[a])
                }
            }.build()
        val destino = salida.get().asFile
        destino.delete()
        val origen = entrada.singleFile.toPath()
        try {
            OutputConsumerPath.Builder(destino.toPath()).build().use { o ->
                o.addNonClassFiles(origen)
                renombrador.readClassPath(*librerias.files.filter { it.exists() }.map { it.toPath() }.toTypedArray())
                renombrador.readInputs(origen)
                renombrador.apply(o)
            }
        } finally {
            renombrador.finish()
        }
    }
}
