package totelum

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.*
import java.io.File
import java.util.zip.GZIPInputStream

/**
 * En Forge 1.16.5 los métodos llevan los nombres de Mojang, pero las clases aún los de MCP
 * (net.minecraft.item.Item en vez de net.minecraft.world.item.Item).
 *
 * Reescribe el código con las tablas oficiales, para que el mod se escriba una sola vez con los nombres de Mojang.
 * Entiende imports, nombres simples importados, nombres completos y descriptores "Lnet/minecraft/...;" de mixins.
 */
@CacheableTask
abstract class TraducirClases : DefaultTask() {
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val fuentes: ConfigurableFileCollection
    /** client_mappings.txt de Mojang: nombre de Mojang -> ofuscado. */
    @get:Optional @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val mojang: RegularFileProperty
    /** Tabla de ForgeGradle: nombre de MCP -> ofuscado. */
    @get:Optional @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val mcp: RegularFileProperty
    /** En lugar de las dos anteriores, la tabla ya hecha: nombre de Mojang -> nombre de MCP. */
    @get:Optional @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val hecha: RegularFileProperty
    @get:OutputDirectory abstract val salida: DirectoryProperty

    @TaskAction
    fun ejecutar() {
        val clases = if (hecha.isPresent) hecha.get().asFile.readLines().filter { it.isNotEmpty() }.associate { it.substringBefore(' ') to it.substringAfter(' ') } else tablas()
        if (clases.size < 1000) throw GradleException("Tablas de nombres incompletas: ${clases.size} clases")

        if (fuentes.asFileTree.none { it.extension == "java" }) throw GradleException("No hay código que traducir en ${fuentes.files}")

        val raiz = salida.get().asFile
        raiz.deleteRecursively()
        raiz.mkdirs()
        for (dir in fuentes.files.filter(File::isDirectory)) dir.walkTopDown().filter { it.isFile }.forEach { origen ->
            val destino = raiz.resolve(origen.relativeTo(dir).path)
            destino.parentFile.mkdirs()
            if (origen.extension == "java") destino.writeText(traducir(origen.readText(), clases, origen.name))
            else origen.copyTo(destino, true)
        }
    }

    private fun tablas(): Map<String, String> {
        val obfAMcp = HashMap<String, String>()
        val tabla = mcp.get().asFile
        (if (tabla.name.endsWith(".gz")) GZIPInputStream(tabla.inputStream()) else tabla.inputStream()).bufferedReader().useLines { ls ->
            ls.filter { it.isNotEmpty() && !it[0].isWhitespace() && !it.startsWith("tsrg2") }.forEach {
                val (a, b) = it.split(' ')
                obfAMcp[b] = a
            }
        }
        // net.minecraft.a.B$C -> net.minecraft.x.Y$Z
        val clases = HashMap<String, String>()
        mojang.get().asFile.forEachLine { l ->
            if (l.isNotEmpty() && !l[0].isWhitespace() && l[0] != '#') {
                val (moj, obf) = l.removeSuffix(":").split(" -> ")
                obfAMcp[obf.replace('.', '/')]?.let { clases[moj] = it.replace('/', '.') }
            }
        }
        return clases
    }

    private fun traducir(texto: String, clases: Map<String, String>, archivo: String): String {
        val importadas = IMPORT.findAll(texto).map { it.groupValues[1] }.filter { it in clases }.associateBy { it.substringAfterLast('.') }
        val repetidos = importadas.values.map(clases::getValue).groupBy { it.substringAfterLast('.') }.filter { it.value.size > 1 }
        if (repetidos.isNotEmpty()) {
            throw GradleException("$archivo: en 1.16.5 estas clases se llaman igual, usa su nombre completo: ${repetidos.values}")
        }
        return TROZO.replace(texto) { m ->
            val t = m.value
            when {
                t.startsWith("//") || t.startsWith("/*") -> t
                t.startsWith("\"") -> DESCRIPTOR.replace(t) { d ->
                    clases[d.value.replace('/', '.')]?.replace('.', '/') ?: d.value
                }
                else -> nombre(t, importadas, clases)
            }
        }
    }

    /** Un nombre con puntos: "Level", "Item.Properties", "net.minecraft.core.BlockPos.ZERO"... */
    private fun nombre(t: String, importadas: Map<String, String>, clases: Map<String, String>): String {
        val partes = t.split('.')
        val completo = t.startsWith("net.minecraft.") || t.startsWith("com.mojang.")
        var usadas = if (completo) partes.indexOfFirst { it.isNotEmpty() && it[0].isUpperCase() } + 1 else 1
        if (usadas == 0) return t
        var moj = if (completo) partes.take(usadas).joinToString(".") else importadas[partes[0]] ?: return t
        var nuevo = clases[moj] ?: return t
        if (!completo) nuevo = nuevo.substringAfterLast('.')
        // Clases internas, que también pueden cambiar de nombre.
        while (usadas < partes.size) {
            val interna = clases[moj + "$" + partes[usadas]] ?: break
            moj += "$" + partes[usadas]
            nuevo += "." + interna.substringAfterLast('$')
            usadas++
        }
        return (listOf(nuevo) + partes.drop(usadas)).joinToString(".")
    }

    private companion object {
        val IMPORT = Regex("""(?m)^import\s+([\w.]+);""")
        val DESCRIPTOR = Regex("""(net/minecraft|com/mojang)/[\w/$]+""")

        // Comentarios, textos y nombres. El nombre no puede ir detrás de un punto ni ser parte de otro.
        val TROZO = Regex("//[^\\n]*|/\\*[\\s\\S]*?\\*/|\"(?:\\\\.|[^\"\\\\\\n])*\"|(?<![\\w.$])[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*")
    }
}
