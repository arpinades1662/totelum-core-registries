package totelum

import java.io.File
import java.util.Properties

/** Lee un .properties en UTF-8. */
fun leerPropiedades(archivo: File): Map<String, String> {
    require(archivo.isFile) { "No existe ${archivo.path}" }
    val p = Properties()
    archivo.reader(Charsets.UTF_8).use(p::load)
    return p.entries.associate { it.key.toString() to it.value.toString().trim() }
}

fun Map<String, String>.lista(clave: String): List<String> =
    this[clave].orEmpty().split(',').map(String::trim).filter(String::isNotEmpty)

/** Compara versiones de Minecraft por números: 1.9 < 1.20.1 < 26.4.1. */
object OrdenMc : Comparator<String> {
    override fun compare(a: String, b: String): Int {
        val x = a.split('.').map(String::toInt)
        val y = b.split('.').map(String::toInt)
        for (i in 0 until maxOf(x.size, y.size)) {
            val c = x.getOrElse(i) { 0 }.compareTo(y.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }
}

val CARGADORES = listOf("fabric", "forge", "neoforge")

/** Catálogo de entorno/versiones: un archivo por versión de Minecraft. */
class Catalogo(carpeta: File) {
    val versiones: Map<String, Map<String, String>> = carpeta
        .listFiles { f -> f.extension == "properties" }.orEmpty()
        .sortedWith(compareBy(OrdenMc) { it.nameWithoutExtension })
        .associate { it.nameWithoutExtension to leerPropiedades(it) }

    fun cargadores(mc: String): List<String> = CARGADORES.filter {
        versiones.getValue(mc).containsKey(if (it == "fabric") "fabric.loader" else it)
    }

    /** Nodos "<mc>-<cargador>" que pide un mod.properties. */
    fun nodos(mod: Map<String, String>): List<String> {
        val pedidas = mod.lista("versiones")
        val completas = pedidas == listOf("completas")
        val todas = completas || pedidas.isEmpty() || pedidas == listOf("todas")
        if (!todas) pedidas.forEach { require(it in versiones) { "mod.properties: la versión $it no está en entorno/versiones" } }
        val cargadores = mod.lista("cargadores").ifEmpty { CARGADORES }
        val excluir = mod.lista("excluir").toSet()
        // Las marcadas con completas=si solo las ven los mods que las piden: "todas" sigue siendo lo de siempre.
        return versiones.keys.filter { if (todas) completas || versiones.getValue(it)["completas"] != "si" else it in pedidas }
            .flatMap { mc -> cargadores(mc).filter { it in cargadores }.map { "$mc-$it" } }
            .filter { it !in excluir && it.substringBefore('-') !in excluir }
    }
}