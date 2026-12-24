package totelum

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.*
import java.io.File

/** Genera pack.mcmeta y, en 1.12.2, los .lang a partir de los .json. */
@CacheableTask
abstract class GenerarRecursos : DefaultTask() {
    @get:Input abstract val nombre: Property<String>
    @get:Input abstract val recursos: Property<String>
    @get:Input abstract val datos: Property<String>
    @get:Input abstract val legacy: Property<Boolean>
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val idiomas: ConfigurableFileCollection
    @get:Internal abstract val raizAssets: Property<String>
    @get:OutputDirectory abstract val salida: DirectoryProperty

    @TaskAction
    fun generar() {
        val raiz = salida.get().asFile
        raiz.deleteRecursively()
        raiz.mkdirs()

        val r = recursos.get().split('.').map(String::toInt)
        val d = datos.get().split('.').map(String::toInt)
        val pack = linkedMapOf<String, Any>("description" to nombre.get())
        if (r[0] >= 65) {
            // 1.21.9+ describe un intervalo; el mod sirve recursos y datos con el mismo archivo.
            val hasta = maxOf(r, d, compareBy<List<Int>>({ it[0] }, { it[1] }))
            // Minecraft lo comprueba como recursos (campos viejos prohibidos si empieza en 65 o más) y como datos
            // (obligatorios si empieza en 81 o menos). En 1.21.9 a 1.21.11 solo cumple las dos cosas empezando en 64.
            val desde = if (r[0] <= 81) listOf(64, 0) else r
            if (r[0] <= 81) {
                pack["pack_format"] = r[0]
                pack["supported_formats"] = listOf(desde[0], hasta[0])
            }
            pack["min_format"] = desde
            pack["max_format"] = hasta
        } else {
            pack["pack_format"] = r[0]
        }
        raiz.resolve("pack.mcmeta").writeText(JsonOutput.prettyPrint(JsonOutput.toJson(mapOf("pack" to pack))))

        if (legacy.get()) idiomas.files.forEach { f ->
            @Suppress("UNCHECKED_CAST") val textos = JsonSlurper().parse(f, "UTF-8") as Map<String, String>
            val destino = raiz.resolve(f.relativeTo(File(raizAssets.get())).path.removeSuffix(".json") + ".lang")
            destino.parentFile.mkdirs()
            destino.writeText(textos.entries.joinToString("\n", postfix = "\n") { (k, v) -> "${claveVieja(k)}=$v" })
        }
    }

    private fun claveVieja(k: String) = when {
        k.startsWith("item.") -> "$k.name"
        k.startsWith("block.") -> "tile." + k.removePrefix("block.") + ".name"
        else -> k
    }
}