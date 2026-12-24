package totelum

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.*
import org.gradle.work.DisableCachingByDefault
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.UUID

/** Sube un jar con la API de autores. Sin confirmar=true solo enseña lo que enviaría. */
@DisableCachingByDefault(because = "Habla con un servicio externo")
abstract class PublicarCurseForge : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val jar: RegularFileProperty
    @get:Input abstract val nombreArchivo: Property<String>
    @get:Input abstract val nombreVisible: Property<String>
    @get:Input abstract val proyecto: Property<String>
    @get:Input abstract val tipo: Property<String>
    @get:Input abstract val versionesMc: ListProperty<String>
    @get:Input abstract val etiquetas: ListProperty<String>
    @get:Input abstract val relaciones: ListProperty<String>
    @get:Input abstract val cambios: Property<String>
    @get:Input abstract val confirmar: Property<Boolean>
    @get:Internal abstract val secretos: Property<File>

    init { outputs.upToDateWhen { false } }

    private val api = "https://minecraft.curseforge.com/api"

    @TaskAction
    fun publicar() {
        val token = System.getenv("CURSEFORGE_TOKEN")
            ?: secretos.get().takeIf(File::isFile)?.let { leerPropiedades(it)["CURSEFORGE_TOKEN"] }
            ?: throw GradleException("No hay token: ni variable CURSEFORGE_TOKEN ni ${secretos.get()}")
        val http = HttpClient.newHttpClient()

        val tipos = lista(http, token, "/game/version-types").associate { it["id"] to it["slug"].toString() }
        val versiones = lista(http, token, "/game/versions")
        fun buscar(nombre: String, vale: (String) -> Boolean): Any = versiones
            .firstOrNull { it["name"] == nombre && vale(tipos[it["gameVersionTypeID"]].orEmpty()) }?.get("id")
            ?: throw GradleException("CurseForge no conoce la versión o etiqueta '$nombre'")
        val ids = versionesMc.get().map { v -> buscar(v) { it.startsWith("minecraft-") } } +
            etiquetas.get().map { e -> buscar(e) { it == "modloader" || it == "java" || it == "environment" } }

        val metadatos = linkedMapOf<String, Any>(
            "changelog" to cambios.get(), "changelogType" to "markdown", "displayName" to nombreVisible.get(),
            "gameVersions" to ids, "releaseType" to tipo.get(),
        )
        if (relaciones.get().isNotEmpty()) metadatos["relations"] =
            mapOf("projects" to relaciones.get().map { mapOf("slug" to it, "type" to "requiredDependency") })
        val json = JsonOutput.toJson(metadatos)

        if (!confirmar.get()) {
            logger.lifecycle("SIMULACIÓN ${nombreArchivo.get()} -> proyecto '${proyecto.get().ifEmpty { "(sin curseforge.id)" }}'\n  $json")
            return
        }
        if (!proyecto.get().matches(Regex("\\d+"))) throw GradleException("Pon curseforge.id (número) en mod.properties")

        val limite = "----totelum${UUID.randomUUID()}"
        val cuerpo = ByteArrayOutputStream().apply {
            write("--$limite\r\nContent-Disposition: form-data; name=\"metadata\"\r\nContent-Type: application/json; charset=utf-8\r\n\r\n$json\r\n".toByteArray())
            write("--$limite\r\nContent-Disposition: form-data; name=\"file\"; filename=\"${nombreArchivo.get()}\"\r\nContent-Type: application/java-archive\r\n\r\n".toByteArray())
            write(jar.get().asFile.readBytes())
            write("\r\n--$limite--\r\n".toByteArray())
        }.toByteArray()
        val r = http.send(
            HttpRequest.newBuilder(URI("$api/projects/${proyecto.get()}/upload-file"))
                .header("X-Api-Token", token).header("Content-Type", "multipart/form-data; boundary=$limite")
                .POST(HttpRequest.BodyPublishers.ofByteArray(cuerpo)).build(),
            HttpResponse.BodyHandlers.ofString()
        )
        if (r.statusCode() !in 200..299) throw GradleException("CurseForge respondió ${r.statusCode()}: ${r.body()}")
        logger.lifecycle("SUBIDO ${nombreArchivo.get()} -> ${r.body()}")
    }

    @Suppress("UNCHECKED_CAST")
    private fun lista(http: HttpClient, token: String, ruta: String): List<Map<String, Any>> {
        val r = http.send(
            HttpRequest.newBuilder(URI(api + ruta)).header("X-Api-Token", token).build(),
            HttpResponse.BodyHandlers.ofString()
        )
        if (r.statusCode() != 200) throw GradleException("CurseForge respondió ${r.statusCode()} en $ruta (¿token revocado?)")
        return JsonSlurper().parseText(r.body()) as List<Map<String, Any>>
    }
}