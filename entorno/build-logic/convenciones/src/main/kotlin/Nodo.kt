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
    val conMixins = !esLegacy && project.rootDir.resolve("src/main/resources/$id.mixins.json").isFile
    val conRefmap = conMixins && ((esFabric && ofuscado) || forgeSrg)

    val java = version.getValue("java").toInt()
    val bytecode = version["java.bytecode"]?.toInt() ?: java
    val compatibles = version.lista("compatibles").sortedWith(OrdenMc)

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
        "mc_maven" to "[${compatibles.first()},${compatibles.last()}]",
        "mc_fabric" to compatibles.joinToString("\", \""),
        "java" to java.toString(),
        "java_mixin" to "JAVA_${minOf(bytecode, 21)}",
        "java_minimo" to bytecode.toString(),
        "fabric_loader" to version["fabric.loader"].orEmpty(),
        "fabric_api" to version["fabric.api"].orEmpty(),
        "neoforge" to version["neoforge"].orEmpty(),
    )
}