package totelum

import groovy.json.JsonSlurper
import org.gradle.api.GradleException
import org.gradle.api.artifacts.CacheableRule
import org.gradle.api.artifacts.ComponentMetadataContext
import org.gradle.api.artifacts.ComponentMetadataRule
import org.gradle.api.artifacts.DirectDependenciesMetadata
import org.gradle.api.artifacts.repositories.RepositoryResourceAccessor
import org.gradle.api.attributes.Bundling
import org.gradle.api.attributes.Category
import org.gradle.api.attributes.DocsType
import org.gradle.api.attributes.LibraryElements
import org.gradle.api.attributes.Usage
import org.gradle.api.attributes.java.TargetJvmVersion
import org.gradle.api.model.ObjectFactory
import org.gradle.kotlin.dsl.named
import java.util.zip.ZipInputStream
import javax.inject.Inject

private const val GRUPO = "net.neoforged"

/** "grupo:nombre:version:clasificador@tipo" -> "grupo:nombre:version". */
private fun sencilla(coordenada: String) = coordenada.substringBefore('@').split(':').take(3).joinToString(":")

/** Otras librerías piden un ModLauncher más nuevo, al que le faltan clases: se queda el de su instalador. */
private fun DirectDependenciesMetadata.tal(coordenadas: List<String>) = coordenadas.forEach { c ->
    if (c.startsWith("cpw.mods:")) add(c.substringBeforeLast(':')) { version { strictly(c.substringAfterLast(':')) } } else add(c)
}

private fun RepositoryResourceAccessor.configuracion(ruta: String): Map<*, *> {
    var leida: Map<*, *>? = null
    withResource(ruta) {
        ZipInputStream(buffered()).use { z ->
            while (leida == null) {
                val e = z.nextEntry ?: break
                if (e.name == "config.json") leida = JsonSlurper().parse(z.readBytes()) as Map<*, *>
            }
        }
    }
    return leida ?: throw GradleException("$ruta no trae config.json")
}

/**
 * ModDevGradle pregunta a NeoForge por unos datos que este publica en la 20.4 y desde la 20.6. La 20.2, la 20.3 y la 20.5 los llevan dentro de su
 * jar "userdev", y aquí se cuentan como en las siguientes. El propio ModDevGradle hace lo mismo con los Forge de 1.17 a 1.20.1.
 */
@CacheableRule
abstract class NeoForgeViejo @Inject constructor(
    private val objetos: ObjectFactory,
    private val repositorio: RepositoryResourceAccessor,
) : ComponentMetadataRule {
    override fun execute(contexto: ComponentMetadataContext) = with(contexto.details) {
        val v = id.version
        if (!v.startsWith("20.2.") && !v.startsWith("20.3.") && !v.startsWith("20.5.")) return
        val config = repositorio.configuracion("net/neoforged/neoforge/$v/neoforge-$v-userdev.jar")
        val neoform = (config["mcp"] as String).let(::sencilla)
        val mc = "net.neoforged:minecraft-dependencies:1.${v.split('.').take(2).joinToString(".")}"
        val librerias = (config["libraries"] as List<*>).map { sencilla(it as String) }.filter { it != neoform }
        val modulos = (config["modules"] as List<*>).map { sencilla(it as String) }

        for ((nombre, capacidad) in listOf("modDevConfig" to "neoforge-moddev-config", "modDevBundle" to "neoforge-moddev-bundle")) {
            addVariant(nombre) {
                attributes {
                    attribute(Category.CATEGORY_ATTRIBUTE, objetos.named("data"))
                    attribute(Bundling.BUNDLING_ATTRIBUTE, objetos.named(Bundling.EXTERNAL))
                }
                withFiles { addFile("neoforge-$v-userdev.jar") }
                if (nombre == "modDevBundle") withDependencies { add(neoform) }
                withCapabilities { solo(GRUPO, "neoforge", capacidad, v) }
            }
        }
        addVariant("modDevModulePath") {
            attributes {
                attribute(Category.CATEGORY_ATTRIBUTE, objetos.named(Category.LIBRARY))
                attribute(Bundling.BUNDLING_ATTRIBUTE, objetos.named(Bundling.EXTERNAL))
            }
            withDependencies { tal(modulos) }
            withCapabilities { solo(GRUPO, "neoforge", "neoforge-moddev-module-path", v) }
        }
        for ((nombre, uso) in listOf("modDevApiElements" to Usage.JAVA_API, "modDevRuntimeElements" to Usage.JAVA_RUNTIME)) {
            addVariant(nombre) {
                attributes {
                    attribute(Category.CATEGORY_ATTRIBUTE, objetos.named(Category.LIBRARY))
                    attribute(Bundling.BUNDLING_ATTRIBUTE, objetos.named(Bundling.EXTERNAL))
                    attribute(Usage.USAGE_ATTRIBUTE, objetos.named(uso))
                }
                withDependencies { tal(librerias + mc) }
                withCapabilities { solo(GRUPO, "neoforge", "neoforge-dependencies", v) }
            }
        }
        addVariant("universalJar") {
            attributes {
                attribute(Category.CATEGORY_ATTRIBUTE, objetos.named(Category.LIBRARY))
                attribute(Bundling.BUNDLING_ATTRIBUTE, objetos.named(Bundling.EXTERNAL))
                attribute(Usage.USAGE_ATTRIBUTE, objetos.named(Usage.JAVA_RUNTIME))
                attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objetos.named(LibraryElements.JAR))
            }
            withFiles { addFile("neoforge-$v-universal.jar") }
        }
        addVariant("sourcesElements") {
            attributes {
                attribute(Category.CATEGORY_ATTRIBUTE, objetos.named(Category.DOCUMENTATION))
                attribute(Bundling.BUNDLING_ATTRIBUTE, objetos.named(Bundling.EXTERNAL))
                attribute(DocsType.DOCS_TYPE_ATTRIBUTE, objetos.named(DocsType.SOURCES))
                attribute(Usage.USAGE_ATTRIBUTE, objetos.named(Usage.JAVA_RUNTIME))
            }
            withFiles { addFile("neoforge-$v-sources.jar") }
        }
        esconder("compile", "runtime", "sources", "javadoc")
    }
}

/** Lo mismo con NeoForm, que lo publica en la 1.20.4 y desde la 1.20.6. */
@CacheableRule
abstract class NeoFormViejo @Inject constructor(
    private val objetos: ObjectFactory,
    private val repositorio: RepositoryResourceAccessor,
) : ComponentMetadataRule {
    override fun execute(contexto: ComponentMetadataContext) = with(contexto.details) {
        val v = id.version
        if (!v.startsWith("1.20.2-") && !v.startsWith("1.20.3-") && !v.startsWith("1.20.5-")) return
        val java = if (v.startsWith("1.20.5-")) 21 else 17
        val config = repositorio.configuracion("net/neoforged/neoform/$v/neoform-$v.zip")
        val mc = "net.neoforged:minecraft-dependencies:${v.substringBefore('-')}"
        val propias = ((config["libraries"] as Map<*, *>)["joined"] as List<*>).map { sencilla(it as String) }
        addVariant("neoformData") {
            attributes { attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, java) }
            withFiles { addFile("neoform-$v.zip") }
            withDependencies { (config["functions"] as Map<*, *>).values.forEach { add(sencilla((it as Map<*, *>)["version"] as String)) } }
            withCapabilities { addCapability(GRUPO, "neoform", v) }
        }
        for ((nombre, uso) in listOf("neoformApiElements" to Usage.JAVA_API, "neoformRuntimeElements" to Usage.JAVA_RUNTIME)) {
            addVariant(nombre) {
                attributes {
                    attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, java)
                    attribute(Usage.USAGE_ATTRIBUTE, objetos.named(uso))
                }
                withDependencies {
                    if (uso == Usage.JAVA_API) propias.forEach { add(it) }
                    add(mc)
                }
                withCapabilities { solo(GRUPO, "neoform", "neoform-dependencies", v) }
            }
        }
        esconder("compile", "runtime")
    }
}

/** En lugar de la que tiene cualquier variante por el nombre de su módulo. */
private fun org.gradle.api.capabilities.MutableCapabilitiesMetadata.solo(grupo: String, modulo: String, nombre: String, version: String) {
    removeCapability(grupo, modulo)
    addCapability(grupo, nombre, version)
}

/** Las variantes que Gradle saca del pom estorban: nadie las tiene que elegir. */
private fun org.gradle.api.artifacts.ComponentMetadataDetails.esconder(vararg nombres: String) {
    for (n in nombres) withVariant(n) {
        withCapabilities {
            removeCapability(id.group, id.name)
            addCapability("totelum.nadie", id.name, id.version)
        }
    }
}