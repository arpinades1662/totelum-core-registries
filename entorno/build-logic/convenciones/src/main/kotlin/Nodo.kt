package totelum

import org.gradle.api.Project
import java.io.File

/** Todo lo que se sabe de un nodo "<mc>-<cargador>". */
class Nodo(project: Project) {
    val entorno: File = project.rootDir
        .resolve(project.providers.gradleProperty("entorno").getOrElse("../../entorno")).canonicalFile
    val mc: String = project.name.substringBefore('-')
    val cargador: String = project.name.substringAfter('-')
    val mod: Map<String, String> = leerPropiedades(project.rootDir.resolve("mod.properties"))
    val version: Map<String, String> = leerPropiedades(entorno.resolve("versiones/$mc.properties"))

    val id = mod.getValue("id")
    val esFabric = cargador == "fabric"
    val esForge = cargador == "forge"
    val esNeoForge = cargador == "neoforge"

    /** 1.12.2 usa nombres MCP y una API totalmente distinta: tiene su propio código en src/legacy. */
    val esLegacy = menorQue("1.13")

    /** Minecraft va sin ofuscar desde 26.1. */
    val ofuscado = menorQue("26.1")

    /** Forge usa nombres SRG en ejecución hasta 1.20.4; después usa los de Mojang. */
    val forgeSrg = esForge && menorQue("1.20.5")
    /** Forge no trae Mixin hasta la 1.15.2. Ahí el mod usa, si lo necesita, un coremod: META-INF/coremods.json y sus .js. */
    val sinMixin = esForge && menorQue("1.15.2")
    val conMixins = !sinMixin && project.rootDir.resolve("src/main/resources/$id.mixins.json").isFile
    val conRefmap = conMixins && ((esFabric && ofuscado) || forgeSrg)

    val java = version.getValue("java").toInt()
    val bytecode = version["java.bytecode"]?.toInt() ?: java
    val compatibles = (if (mod["versiones"] == "completas") version.lista("compatibles.completas") else emptyList())
        .ifEmpty { version.lista("compatibles") }.sortedWith(OrdenMc)

    /** Otros mods del taller que usa este, como id:version. Se cogen de .tools/maven-local. */
    val dependencias = mod.lista("dependencias").map { "totelum:${it.substringBefore(':')}-$mc-$cargador:${it.substringAfter(':')}" }
    val mavenLocal: File = entorno.resolve("../.tools/maven-local").canonicalFile

    fun menorQue(otra: String) = OrdenMc.compare(mc, otra) < 0
    fun dato(clave: String) = requireNotNull(version[clave]) { "Falta '$clave' en entorno/versiones/$mc.properties" }

    /** Variables disponibles como ${nombre} en los archivos de metadatos. */
    fun variables(): Map<String, String> = mapOf(
        "id" to id,
        "nombre" to mod.getValue("nombre"),
        "version" to mod.getValue("version"),
        "descripcion" to mod.getValue("descripcion"),
        "autor" to mod.getValue("autor"),
        "licencia" to mod.getValue("licencia"),
        "web" to mod["web"].orEmpty(),
        "grupo" to mod.getValue("grupo"),
        "mc" to mc,
        // Forge y NeoForge antiguos no aceptan [1.19.2,1.19.2]: una sola versión se escribe [1.19.2].
        "mc_maven" to if (compatibles.size == 1) "[${compatibles.first()}]" else "[${compatibles.first()},${compatibles.last()}]",
        "mc_fabric" to compatibles.joinToString("\", \""),
        "java" to java.toString(),
        // Forge 1.20.6 usa Java 21 con Mixin 0.8.5, que no conoce ese nivel.
        "java_mixin" to if (esForge && mc == "1.20.6") "JAVA_17" else "JAVA_${minOf(bytecode, 21)}",
        "java_minimo" to bytecode.toString(),
        // El mínimo, no el de compilar: Quilt Loader se presenta como fabricloader 0.19.5.
            "fabric_loader" to (version["fabric.loader.minimo"] ?: "0.19.5"),
        "fabric_api" to version["fabric.api"].orEmpty(),
        // Fabric API se llamó "fabric" hasta la 0.58: es lo último que hay para la 1.18, la 1.18.1, la 1.19 y la 1.19.1.
        "fabric_api_id" to if (menorQue("1.18.2") || mc == "1.19" || mc == "1.19.1") "fabric" else "fabric-api",
        "neoforge" to version["neoforge"].orEmpty(),
    )
}