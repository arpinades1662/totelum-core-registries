package totelum

import groovy.json.JsonSlurper
import net.fabricmc.mappingio.adapter.MappingDstNsReorder
import net.fabricmc.mappingio.adapter.MappingSourceNsSwitch
import net.fabricmc.mappingio.format.proguard.ProGuardFileReader
import net.fabricmc.mappingio.format.tiny.Tiny2FileReader
import net.fabricmc.mappingio.format.tiny.Tiny2FileWriter
import net.fabricmc.mappingio.tree.MemoryMappingTree
import java.io.File
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipInputStream

/**
 * Mojang publica sus nombres desde la 1.14.4. Los de Fabric (intermediary) no cambian de una versión a otra, así que
 * para la 1.14 a la 1.14.3 se usa la tabla intermediary -> Mojang de la 1.14.4.
 *
 * Lo que se quitó antes de la 1.14.4 se queda con su nombre de Fabric (class_1234, method_1234).
 * Se hace una vez y se guarda en .tools/mapeos: es solo para compilar y no se reparte.
 */
internal object MapeosViejos {
    private const val DE = "1.14.4"

    @Synchronized
    fun archivo(tools: File): File {
        val listo = tools.resolve("mapeos/intermediary-mojang-$DE.tiny")
        if (listo.isFile) return listo
        listo.parentFile.mkdirs()
        val arbol = MemoryMappingTree()
        intermediary().inputStream().reader().use { Tiny2FileReader.read(it, arbol) }
        mojang().inputStream().reader().use { ProGuardFileReader.read(it, "named", "official", MappingSourceNsSwitch(arbol, "official")) }
        val parcial = File.createTempFile("mapeos", ".tiny", listo.parentFile)
        Tiny2FileWriter(parcial.writer(), false).use { w ->
            // Los que no tienen nombre de Fabric no se cambian: son constructores y cosas de Java.
            arbol.accept(MappingSourceNsSwitch(MappingDstNsReorder(w, "named"), "intermediary", true))
        }
        Files.move(parcial.toPath(), listo.toPath(), StandardCopyOption.REPLACE_EXISTING)
        return listo
    }

    private fun intermediary(): ByteArray {
        ZipInputStream(bajar("https://maven.fabricmc.net/net/fabricmc/intermediary/$DE/intermediary-$DE-v2.jar").inputStream()).use { z ->
            while (true) {
                val e = z.nextEntry ?: error("intermediary $DE no trae mappings.tiny")
                if (e.name == "mappings/mappings.tiny") return z.readBytes()
            }
        }
    }

    fun mojang(mc: String = DE): ByteArray {
        val todas = json(bajar("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
        val una = (todas["versions"] as List<*>).map { it as Map<*, *> }.first { it["id"] == mc }
        val descargas = json(bajar(una["url"].toString()))["downloads"] as Map<*, *>
        return bajar((descargas["client_mappings"] as Map<*, *>)["url"].toString())
    }

    private fun json(b: ByteArray) = JsonSlurper().parse(b) as Map<*, *>

    fun bajar(url: String): ByteArray {
        var fallo: Exception? = null
        repeat(5) {
            try {
                return URI(url).toURL().openStream().use { it.readBytes() }
            } catch (e: java.io.IOException) {
                fallo = e
                Thread.sleep(2000)
            }
        }
        throw fallo!!
    }
}
