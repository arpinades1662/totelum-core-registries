package totelum

import dev.kikugie.stonecutter.settings.StonecutterSettingsExtension
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings

/**
 * Crea un subproyecto por cada pareja versión-cargador del mod.
 *
 * -Pnodos=1.20.1-fabric,26.4.1   limita la compilación a esos nodos (acepta versión, cargador o nodo).
 */
class AjustesPlugin : Plugin<Settings> {
    override fun apply(settings: Settings) = with(settings) {
        val entorno = settingsDir.resolve(providers.gradleProperty("entorno").getOrElse("../../entorno")).canonicalFile
        val mod = leerPropiedades(settingsDir.resolve("mod.properties"))
        rootProject.name = mod.getValue("id")

        val todos = Catalogo(entorno.resolve("versiones")).nodos(mod)
        val base = mod["base"] ?: "1.20.1-fabric"
        val activo = Regex("""stonecutter active "([^"]+)"""")
            .find(settingsDir.resolve("stonecutter.gradle.kts").readText())?.groupValues?.get(1) ?: base
        require(base in todos) { "mod.properties: base=$base no está entre los nodos del mod" }
        require(activo in todos) { "stonecutter.gradle.kts: el nodo activo $activo no está entre los nodos del mod" }

        val filtro = providers.gradleProperty("nodos").orNull.orEmpty().split(',').map(String::trim).filter(String::isNotEmpty)
        filtro.forEach { f -> require(todos.any { coincide(it, f) }) { "-Pnodos: '$f' no coincide con ningún nodo. Hay: $todos" } }
        // El nodo activo y el base tienen que existir siempre para Stonecutter.
        val elegidos = todos.filter { n -> filtro.isEmpty() || n == base || n == activo || filtro.any { coincide(n, it) } }

        pluginManager.apply("dev.kikugie.stonecutter")
        extensions.getByType(StonecutterSettingsExtension::class.java).create(rootProject) {
            elegidos.forEach { version(it, it.substringBefore('-')) }
            vcsVersion.set(base)
        }
    }

    private fun coincide(nodo: String, f: String) =
        nodo == f || nodo.substringBefore('-') == f || nodo.substringAfter('-') == f
}