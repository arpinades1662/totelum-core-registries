package totelum

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.*
import org.objectweb.asm.*
import org.objectweb.asm.commons.ClassRemapper
import org.objectweb.asm.commons.MethodRemapper
import org.objectweb.asm.commons.Remapper
import org.objectweb.asm.signature.SignatureReader
import org.objectweb.asm.signature.SignatureVisitor
import java.io.File
import java.util.zip.*
import org.objectweb.asm.commons.Method as Firma

/*
 * Forge de 1.7.10 a 1.12.1. src/legacy se escribe una sola vez, con los nombres de 1.12.2 (MCP stable 39), y aquí se hace lo demás:
 *  - PrepararFuentes resuelve los comentarios //? if <1.11 { … //?} else { … //?}, con la misma forma que en Stonecutter.
 *  - NombresModernos copia el juego de cada versión con los nombres de 1.12.2, para compilar contra él. Va por los nombres SRG,
 *    que son los mismos en todas las versiones, así que no hay nombres ambiguos: si algo no existe o cambió de forma, no compila.
 *  - nombresNativos devuelve las clases ya compiladas a los nombres de su versión; desde ahí todo sigue como siempre.
 * Lo que una versión no tiene se le presta de dos maneras, y el código de los mods no se entera:
 *  - Una clase entera (EnumHand, BlockPos…): el core la trae en src/ancient con su nombre de siempre, y al compilar se muda a VIEJO.
 *  - Un método o un campo (ItemStack.isEmpty…): se anota en antiguas/puentes.txt y lo hace la clase VIEJO/On<Clase> del core,
 *    con un método estático que recibe antes el objeto. Así también vale cuando el objeto es null.
 * Hasta 1.8 el juego venía sin genéricos (Render, IProperty, List): se los devuelve antiguas/firmas.txt, sacado de 1.8.9.
 */

private const val VIEJO = "totelumarpinades/registries/old/"

/** "<1.11", ">=1.9 <1.11", ">=1.9,<1.11", "1.7.10", "<1.9 || >=1.12". */
private fun cumple(mc: String, c: String) = c.split("||").any { o ->
    o.replace("&&", " ").trim().split(Regex("[\\s,]+")).all { p ->
        val m = Regex("(<=|>=|<|>|=)?([\\d.]+)").matchEntire(p) ?: throw GradleException("Condición rara: $c")
        val d = OrdenMc.compare(mc, m.groupValues[2])
        when (m.groupValues[1]) { "<" -> d < 0; ">" -> d > 0; "<=" -> d <= 0; ">=" -> d >= 0; else -> d == 0 }
    }
}

/**
 * Un miembro prestado: [clave] es nombre y descriptor en los métodos, y solo nombre en los campos.
 * [firma] es la de Java con genéricos. Con [destino] no hace falta nadie que lo haga: es ese campo de la misma clase, o ese otro método si acaba en ().
 */
private class Puente(val clase: String, val clave: String, val tipo: String, val estatico: Boolean, val destino: String = "", val firma: String? = null) {
    val metodo get() = clave.contains('(')
    /** Un constructor se apunta como "void <init> (…)", y lo hace make(…), que devuelve el objeto. */
    val constructor get() = clave.startsWith("<init>")
    val nombre get() = if (constructor) "make" else clave.substringBefore('(')
    val quien get() = VIEJO + "On" + clase.substringAfterLast('/').replace("$", "")

    /** Descriptor del método estático que lo hace. */
    val desc: String get() {
        if (constructor) return clave.substring(6).replace(")V", ")L$clase;")
        val yo = if (estatico) "" else "L$clase;"
        return if (metodo) "($yo" + clave.substringAfter('(') else "($yo)$tipo"
    }
}

@CacheableTask
abstract class PrepararFuentes : DefaultTask() {
    /** De menos a más: un archivo de la segunda carpeta tapa al de la primera con la misma ruta. */
    @get:Internal abstract val carpetas: ConfigurableFileCollection
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) val fuentes get() = carpetas.asFileTree
    @get:Input abstract val mc: Property<String>
    @get:OutputDirectory abstract val salida: DirectoryProperty

    @TaskAction
    fun ejecutar() {
        val raiz = salida.get().asFile
        raiz.deleteRecursively()
        raiz.mkdirs()
        carpetas.files.filter { it.isDirectory }.forEach { c ->
            c.walkTopDown().filter { it.isFile }.forEach { f ->
                val ruta = f.relativeTo(c).invariantSeparatorsPath
                val texto = resolver(f.readText(), ruta).replace("acceptedMinecraftVersions = \"[1.12.2]\"", "acceptedMinecraftVersions = \"[${mc.get()}]\"")
                // Un archivo que se queda sin código no existe en esa versión.
                if (texto.isNotBlank()) raiz.resolve(ruta).apply { parentFile.mkdirs(); writeText(texto) }
            }
        }
    }

    private class Bloque(var activo: Boolean) { var hecho = activo; val lineas = ArrayList<String>() }

    private fun resolver(texto: String, ruta: String): String {
        val salida = ArrayList<String>()
        val pila = ArrayDeque<Bloque>()
        fun destino() = pila.lastOrNull()?.lineas ?: salida
        texto.replace("\r", "").split('\n').forEachIndexed { n, l ->
            val m = MARCA.matchEntire(l)
            if (m == null) { destino() += enLinea(l); return@forEachIndexed }
            val donde = "$ruta:${n + 1}"
            val resto = m.groupValues[3].trim()
            if (m.groupValues[2].isEmpty()) {
                val c = Regex("if\\s+(.*?)\\s*\\{").matchEntire(resto) ?: throw GradleException("$donde: no se entiende $l")
                destino() += ""
                pila.addLast(Bloque(cumple(mc.get(), c.groupValues[1])))
                return@forEachIndexed
            }
            val b = pila.removeLastOrNull() ?: throw GradleException("$donde: //?} sin abrir")
            if (b.activo && m.groupValues[1].isNotEmpty()) {
                val i = b.lineas.indexOfFirst { it.isNotBlank() }
                if (i < 0 || !b.lineas[i].trimStart().startsWith("/*")) throw GradleException("$donde: rama comentada sin /* al principio")
                b.lineas[i] = b.lineas[i].replaceFirst("/*", "")
            }
            // Lo que se quita se deja en blanco, para que los errores digan la línea buena.
            destino() += if (b.activo) b.lineas.toList() else b.lineas.map { "" }
            destino() += ""
            if (resto.isEmpty()) return@forEachIndexed
            val c = Regex("else(?:\\s+if\\s+(.*?))?\\s*\\{").matchEntire(resto) ?: throw GradleException("$donde: no se entiende $l")
            pila.addLast(Bloque(!b.hecho && (c.groupValues[1].isEmpty() || cumple(mc.get(), c.groupValues[1]))).apply { hecho = activo || b.hecho })
        }
        if (pila.isNotEmpty()) throw GradleException("$ruta: falta cerrar un //? if")
        return salida.joinToString("\n")
    }

    private fun enLinea(l: String) = if (!l.contains("/*?")) l else EN_LINEA.replace(l) { m ->
        val rama = if (cumple(mc.get(), m.groupValues[1])) m.groupValues[2] else m.groupValues[3]
        rama.trim().let { if (it.startsWith("/*") && it.endsWith("*/")) it.substring(2, it.length - 2) else it }
    }

    private companion object {
        val MARCA = Regex("\\s*(\\*/)?\\s*//\\?\\s*(})?(.*)")
        val EN_LINEA = Regex("/\\*\\?\\s*if\\s+([^{]*?)\\s*\\{\\*/(.*?)/\\*\\?}(?:\\s*else\\s*\\{\\*/(.*?)/\\*\\?})?\\*/")
    }
}

/** Qué clases hay, qué declaran y de quién heredan. */
private class Clases {
    class Campo(val desc: String, val firma: String?, val fijo: Boolean)
    /** [campos] son solo los públicos que no son estáticos. */
    class C(val padres: List<String>, val miembros: Set<String>, val campos: Map<String, Campo>, val delCliente: Set<String>)
    val todas = HashMap<String, C>()

    fun leer(bytes: ByteArray) {
        val cr = ClassReader(bytes)
        val m = HashSet<String>(); val f = LinkedHashMap<String, Campo>(); val cliente = HashSet<String>()
        fun lado(d: String, clave: String): AnnotationVisitor? = if (!d.endsWith("/SideOnly;")) null else object : AnnotationVisitor(Opcodes.ASM9) {
            override fun visitEnum(n: String?, d: String, v: String) { if (v == "CLIENT") cliente += clave }
        }
        cr.accept(object : ClassVisitor(Opcodes.ASM9) {
            override fun visitMethod(a: Int, n: String, d: String, s: String?, e: Array<String>?): MethodVisitor? {
                m += n + d
                return object : MethodVisitor(Opcodes.ASM9) { override fun visitAnnotation(x: String, v: Boolean) = lado(x, n + d) }
            }
            override fun visitAnnotation(d: String, v: Boolean) = lado(d, "")
            override fun visitField(a: Int, n: String, d: String, s: String?, v: Any?): FieldVisitor? {
                m += n
                if (a and (Opcodes.ACC_PUBLIC or Opcodes.ACC_STATIC) == Opcodes.ACC_PUBLIC) f[n] = Campo(d, s, a and Opcodes.ACC_FINAL != 0)
                return object : FieldVisitor(Opcodes.ASM9) { override fun visitAnnotation(x: String, v: Boolean) = lado(x, n) }
            }
        }, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
        todas[cr.className] = C(listOfNotNull(cr.superName) + cr.interfaces, m, f, cliente)
    }

    fun leer(jar: File) = ZipFile(jar).use { z -> z.entries().asSequence().filter { it.name.endsWith(".class") }.forEach { leer(z.getInputStream(it).readBytes()) } }

    /** Busca por la clase y todo lo que hereda. Para cuando [que] devuelve algo. */
    fun <T : Any> subir(clase: String, que: (String, C?) -> T?): T? {
        val cola = ArrayDeque(listOf(clase)); val vistas = HashSet<String>()
        while (cola.isNotEmpty()) {
            val c = cola.removeFirst()
            if (!vistas.add(c)) continue
            val k = todas[c]
            que(c, k)?.let { return it }
            if (k != null) cola += k.padres
        }
        return null
    }
}

/** Cambia clases y miembros, y también el método de una lambda de una interfaz del juego. */
private abstract class Cambio : Remapper(Opcodes.ASM9) {
    /** Lo que se le añade a una clase del juego, solo para compilar. */
    open fun prestado(clase: String): List<Puente> = emptyList()

    /** Los genéricos que le faltan a una clase ("-") o a un miembro del juego. */
    open fun firma(clase: String, clave: String): String? = null

    /** Lo que hizo javac para los genéricos y perdió la marca: doRender(Entity) junto a doRender(T). */
    open fun esDeJavac(clase: String, clave: String) = false

    /** Si aquí hereda de otros, solo valen sus parámetros. */
    private fun conPadres(firma: String, padres: List<String>): String? {
        val suyos = ArrayList<String>()
        SignatureReader(firma).accept(object : SignatureVisitor(Opcodes.ASM9) {
            private fun uno() = object : SignatureVisitor(Opcodes.ASM9) {
                override fun visitClassType(n: String) { suyos += n }
                override fun visitTypeArgument(c: Char) = object : SignatureVisitor(Opcodes.ASM9) {}
            }
            override fun visitClassBound() = object : SignatureVisitor(Opcodes.ASM9) {}
            override fun visitInterfaceBound() = object : SignatureVisitor(Opcodes.ASM9) {}
            override fun visitSuperclass() = uno()
            override fun visitInterface() = uno()
        })
        if (suyos == padres) return firma
        if (firma[0] != '<') return null
        var i = 0; var n = 0
        do { if (firma[i] == '<') n++ else if (firma[i] == '>') n--; i++ } while (n > 0)
        return firma.substring(0, i) + padres.joinToString("") { "L$it;" }
    }

    fun aplicar(b: ByteArray): ByteArray {
        val w = ClassWriter(0)
        ClassReader(b).accept(object : ClassRemapper(Opcodes.ASM9, w, this) {
            private val hay = HashSet<String>()
            private var prestados = emptyList<Puente>()

            override fun visit(v: Int, a: Int, n: String, s: String?, p: String?, i: Array<String>?) {
                prestados = prestado(map(n) ?: n)
                val conCuerpo = a and Opcodes.ACC_INTERFACE != 0 && prestados.isNotEmpty()
                if (s != null) { super.visit(if (conCuerpo) maxOf(v and 0xFFFF, Opcodes.V1_8) else v, a, n, s, p, i); return }
                // El remapper cambia los nombres de la firma: esta ya los trae puestos.
                val padres = (listOfNotNull(p) + i.orEmpty()).map { map(it) ?: it }
                className = n
                w.visit(if (conCuerpo) maxOf(v and 0xFFFF, Opcodes.V1_8) else v, a, mapType(n), firma(mapType(n), "-")?.let { conPadres(it, padres) }, mapType(p), i?.let { mapTypes(it) })
            }

            override fun visitMethod(a: Int, n: String, d: String, s: String?, e: Array<String>?): MethodVisitor? {
                val clave = mapMethodName(className, n, d) + mapMethodDesc(d)
                // El suyo devolvía otra cosa: con los dos no se sabría a cuál se llama.
                if (prestados.any { it.clave != clave && it.clave.substringBeforeLast(')') == clave.substringBeforeLast(')') }) return null
                hay += clave
                // Si lo tenía escondido, se enseña: quien lo hace es el puente.
                val acceso = if (prestados.any { it.clave == clave }) a and 6.inv() or Opcodes.ACC_PUBLIC else a
                val firma = if (s != null) null else firma(mapType(className), clave)
                if (firma == null) return super.visitMethod(if (esDeJavac(className, n + d)) acceso or Opcodes.ACC_SYNTHETIC or Opcodes.ACC_BRIDGE else acceso, n, d, s, e)
                return createMethodRemapper(w.visitMethod(acceso, clave.substringBefore('('), mapMethodDesc(d), firma, e?.let { mapTypes(it) }))
            }

            override fun visitField(a: Int, n: String, d: String, s: String?, v: Any?): FieldVisitor? {
                val nombre = mapFieldName(className, n, d)
                hay += nombre
                val firma = if (s != null) null else firma(mapType(className), nombre)?.takeIf { it.replace(Regex("<.*>"), "") == mapDesc(d) }
                return if (firma == null) super.visitField(a, n, d, s, v) else w.visitField(a, nombre, mapDesc(d), firma, v)
            }

            override fun visitEnd() {
                prestados.filter { it.clave !in hay }.forEach { p ->
                    val acceso = Opcodes.ACC_PUBLIC or if (p.estatico) Opcodes.ACC_STATIC else 0
                    if (!p.metodo) w.visitField(acceso, p.nombre, p.tipo, p.firma, null).visitEnd()
                    else w.visitMethod(acceso, p.clave.substringBefore('('), "(" + p.clave.substringAfter('('), p.firma, null).apply {
                        visitCode(); visitInsn(Opcodes.ACONST_NULL); visitInsn(Opcodes.ATHROW); visitMaxs(1, 20); visitEnd()
                    }
                }
                super.visitEnd()
            }

            override fun visitInnerClass(n: String, o: String?, i: String?, a: Int) {
                // La que era interior y ahora va suelta deja de decir que es interior.
                if (map(n)?.contains('$') != false) super.visitInnerClass(n, o, i, a)
            }

            override fun createMethodRemapper(mv: MethodVisitor) = object : MethodRemapper(Opcodes.ASM9, mv, remapper) {
                override fun visitInvokeDynamicInsn(n: String, d: String, h: Handle, vararg a: Any) {
                    val t = Type.getReturnType(d)
                    val nuevo = if (h.owner == "java/lang/invoke/LambdaMetafactory" && t.sort == Type.OBJECT) mapMethodName(t.internalName, n, (a[0] as Type).descriptor) else n
                    super.visitInvokeDynamicInsn(nuevo, d, h, *a)
                }
            }
        }, 0)
        return w.toByteArray()
    }
}

@CacheableTask
abstract class NombresModernos : DefaultTask() {
    /** Todo lo que hace falta para compilar; solo se reescribe lo que lleva clases del juego o mods. */
    @get:Classpath abstract val entrada: ConfigurableFileCollection
    /** Tabla de ForgeGradle: nombres de esta versión -> SRG. */
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val aSrg: RegularFileProperty
    /** SRG -> nombres de 1.12.2 (MCP stable 39). */
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val modernos: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val clases: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val puentes: RegularFileProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val firmas: RegularFileProperty
    @get:Input abstract val mc: Property<String>
    @get:OutputDirectory abstract val salida: DirectoryProperty

    @TaskAction
    fun ejecutar() {
        val raiz = salida.get().asFile
        raiz.deleteRecursively(); raiz.mkdirs()
        val juego = entrada.files.filter { it.isFile && esDelJuego(it) }
        val nativo = Clases().apply { juego.forEach { leer(it) } }

        val csv = HashMap<String, String>()
        modernos.get().asFile.forEachLine { csv[it.substringBefore(' ')] = it.substringAfter(' ') }
        // clase -> (miembro -> srg)
        val srg = HashMap<String, HashMap<String, String>>()
        val tabla = aSrg.get().asFile
        var actual = HashMap<String, String>()
        (if (tabla.name.endsWith(".gz")) GZIPInputStream(tabla.inputStream()) else tabla.inputStream()).bufferedReader().useLines { ls ->
            ls.filter { it.isNotBlank() && !it.startsWith("tsrg2") && !it.startsWith("\t\t") }.forEach { l ->
                val p = l.trim().split(' ')
                if (!l[0].isWhitespace()) actual = srg.getOrPut(p[0]) { HashMap() }
                else if (p[1].startsWith("(")) actual[p[0] + p[1]] = p[2]
                else actual[p[0]] = p.last()
            }
        }
        val paquetes = ArrayList<Pair<String, String>>()
        val nombres = nombresDeClases(nativo.todas.keys, paquetes)
        fun clase(c: String): String {
            nombres[c]?.let { return it }
            if (c.startsWith(VIEJO + "net/")) return c.substring(VIEJO.length)
            val i = c.lastIndexOf('$')
            if (i > 0) return clase(c.substring(0, i)) + c.substring(i)
            paquetes.forEach { (viejo, nuevo) -> if (c.startsWith(viejo)) return nuevo + c.substring(viejo.length) }
            return c
        }

        // Un miembro que 1.12.2 no conoce conserva su nombre; si ese nombre ya lo usa otro en la misma clase, lleva "_viejo".
        val chocan = HashMap<String, Set<String>>()
        srg.forEach { (c, ms) ->
            val puestos = ms.filterValues { csv.containsKey(it) }.map { (k, s) -> csv.getValue(s) + if (k.contains('(')) k.substring(k.indexOf('(')) else "" }.toSet()
            ms.filterValues { !csv.containsKey(it) }.keys.filter { it in puestos }.toSet().let { if (it.isNotEmpty()) chocan[c] = it }
        }
        fun miembro(owner: String, clave: String): String {
            val nombre = clave.substringBefore('(')
            return nativo.subir(owner) { c, _ -> srg[c]?.get(clave)?.let { s -> csv[s] ?: if (chocan[c]?.contains(clave) == true) nombre + "_viejo" else nombre } } ?: nombre
        }
        val lineas = puentes.get().asFile.readLines().map { it.trim() }.filter { it.isNotEmpty() && it[0] != '#' }
            .filter { cumple(mc.get(), it.substringBefore(' ')) }.map { it.substringAfter(' ').trim() }
        val anotados = lineas.filter { !it.startsWith("getters ") }.map { it.split(Regex("\\s+"), 2) }.map { (c, todo) ->
                val resto = todo.substringBefore(" :: "); val firma = todo.substringAfter(" :: ", "").trim().ifEmpty { null }
                val estatico = resto.startsWith("static ")
                val m = resto.removePrefix("static ").substringBefore(" = ").trim()
                val destino = resto.substringAfter(" = ", "").trim()
                val dueno = c.replace('.', '/')
                if (m.contains('(')) Firma.getMethod(m).let { Puente(dueno, it.name + it.descriptor, "", estatico, destino, firma) }
                else Puente(dueno, m.substringAfterLast(' '), Firma.getMethod(m.substringBeforeLast(' ') + " x ()").returnType.descriptor, estatico, destino, firma)
            }
        fun abiertos(prestados: List<Puente>, cambio: Cambio): List<Puente> {
            // Los eventos de Forge tenían los campos a la vista: getX(), isX() y setX() son ellos.
            val ya = prestados.map { it.clase + " " + it.clave }.toSet()
            val paquetes = lineas.filter { it.startsWith("getters ") }.map { it.substringAfter(' ').trim().replace('.', '/') }
            return nativo.todas.filterKeys { c -> paquetes.any { clase(c).startsWith(it) } }.flatMap { (c, k) ->
                k.campos.flatMap { (n, f) ->
                    val d = cambio.mapDesc(f.desc); val nombre = n.replaceFirstChar { it.uppercase() }
                    val firma = f.firma?.let { cambio.mapSignature(it, true) } ?: cambio.firma(clase(c), n)
                        ?: cambio.firma(clase(c), "get$nombre()$d")?.substringAfter(")")
                    listOfNotNull(Puente(clase(c), (if (f.desc == "Z") "is" else "get") + nombre + "()" + d, "", false, n, firma?.let { "()$it" }),
                        if (f.fijo) null else Puente(clase(c), "set$nombre($d)V", "", false, n, firma?.let { "($it)V" }))
                }.filter { p -> p.clave !in k.miembros && p.clase + " " + p.clave !in ya }
            }
        }
        var prestados = emptyMap<String, List<Puente>>()
        val genericos = HashMap<String, String>()
        val deJavac = HashSet<String>()
        if (cumple(mc.get(), "<1.8.8")) {
            firmas.get().asFile.forEachLine { if (it[0] != '#') it.split(' ', limit = 3).let { p -> genericos[p[0] + " " + p[1]] = p[2] } }
            juego.forEach { j -> ZipFile(j).use { z -> z.entries().asSequence().filter { it.name.endsWith(".class") }.forEach { deJavac += soloLlaman(z.getInputStream(it).readBytes()) } } }
        }
        val cambio = object : Cambio() {
            override fun firma(clase: String, clave: String) = genericos["$clase $clave"]
            override fun esDeJavac(clase: String, clave: String) = "$clase $clave" in deJavac
            override fun map(n: String) = clase(n)
            override fun mapMethodName(o: String, n: String, d: String) = if (n[0] == '<' || o[0] == '[') n else miembro(o, n + d)
            override fun mapFieldName(o: String, n: String, d: String) = miembro(o, n)
            override fun prestado(clase: String) = prestados[clase].orEmpty()
        }
        prestados = (anotados + abiertos(anotados, cambio)).groupBy { it.clase }

        val vuelta = StringBuilder()
        nativo.todas.forEach { (c, k) ->
            val nueva = clase(c)
            if (nueva != c) vuelta.append("C $nueva $c\n")
            k.miembros.forEach { m ->
                val viejo = m.substringBefore('(')
                val nuevo = if (viejo[0] == '<') viejo else miembro(c, m)
                if (nuevo != viejo) vuelta.append("M $nueva $nuevo${if (m.contains('(')) cambio.mapMethodDesc(m.substring(viejo.length)) else ""} $viejo\n")
            }
        }
        prestados.values.flatten().forEach { p -> vuelta.append("P ${p.clase} ${p.clave} ${p.tipo.ifEmpty { "-" }} ${p.estatico} ${p.destino.ifEmpty { "-" }}\n") }
        raiz.resolve("vuelta.txt").writeText(vuelta.toString())
        juego.forEachIndexed { i, j ->
            ZipOutputStream(raiz.resolve("$i-${j.name}").outputStream().buffered()).use { o ->
                o.setLevel(1)
                ZipFile(j).use { z ->
                    z.entries().asSequence().filter { it.name.endsWith(".class") }.forEach { e ->
                        val b = cambio.aplicar(z.getInputStream(e).readBytes())
                        o.putNextEntry(ZipEntry(ClassReader(b).className + ".class").apply { time = 0 }); o.write(b); o.closeEntry()
                    }
                }
            }
        }
    }

    /** Los métodos que solo llaman a otro de su clase con tipos más concretos. */
    private fun soloLlaman(b: ByteArray): List<String> {
        val r = ArrayList<String>(); val cr = ClassReader(b)
        cr.accept(object : ClassVisitor(Opcodes.ASM9) {
            override fun visitMethod(a: Int, n: String, d: String, s: String?, e: Array<String>?): MethodVisitor? = if (a and Opcodes.ACC_STATIC != 0 || n[0] == '<') null else object : MethodVisitor(Opcodes.ASM9) {
                var otro = ""; var igual = false; var cambia = false; var vale = true; var instrucciones = 0
                override fun visitMethodInsn(op: Int, o: String, m: String, md: String, i: Boolean) { if (otro.isEmpty() && o == cr.className && (m != n || md != d)) { otro = md; igual = m == n } else vale = false }
                override fun visitTypeInsn(op: Int, t: String) { if (op != Opcodes.CHECKCAST) vale = false else cambia = true }
                override fun visitVarInsn(op: Int, v: Int) { instrucciones++; if (op >= Opcodes.ISTORE) vale = false }
                override fun visitInsn(op: Int) { if (op < Opcodes.IRETURN || op > Opcodes.RETURN) vale = false }
                override fun visitFieldInsn(op: Int, o: String, m: String, md: String) { vale = false }
                override fun visitIntInsn(op: Int, v: Int) { vale = false }
                override fun visitLdcInsn(v: Any) { vale = false }
                override fun visitJumpInsn(op: Int, l: Label) { vale = false }
                override fun visitEnd() {
                    val suyos = Type.getArgumentTypes(d); val otros = if (otro.isEmpty()) return else Type.getArgumentTypes(otro)
                    if (vale && (igual || cambia) && instrucciones == suyos.size + 1 && otros.size == suyos.size && suyos.indices.all { suyos[it] == otros[it] || suyos[it].sort == Type.OBJECT }) r += "${cr.className} $n$d"
                }
            }
        }, ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
        return r
    }

    private fun nombresDeClases(hay: Set<String>, paquetes: MutableList<Pair<String, String>>): Map<String, String> {
        val lineas = clases.get().asFile.readLines().map { it.trim() }.filter { it.isNotEmpty() && it[0] != '#' }.map { it.split(Regex("\\s+")) }
            .filter { it.size < 3 || cumple(mc.get(), it[2]) }.map { it[0].replace('.', '/') to it[1].replace('.', '/') }
        lineas.filter { it.first.endsWith("/") }.forEach { paquetes += it.second to it.first }
        val r = LinkedHashMap<String, String>() // antigua -> nueva
        do {
            val antes = r.size
            lineas.filter { !it.first.endsWith("/") }.forEach { (nueva, vieja) ->
                if (vieja !in r && vieja in hay && nueva !in r.values && (nueva !in hay || nueva in r)) r[vieja] = nueva
            }
        } while (r.size != antes)
        return r
    }

    companion object {
        fun esDelJuego(f: File) = f.isFile && f.extension == "jar" && ZipFile(f).use { z ->
            z.getEntry("net/minecraft/item/Item.class") != null || z.getEntry("mcmod.info") != null
        }
    }
}

/** Devuelve las clases de [destino] a los nombres de su versión, con lo que dejó [NombresModernos] en [modernos]. */
fun nombresNativos(destino: File, modernos: File) {
    val clases = HashMap<String, String>()
    val miembros = HashMap<String, HashMap<String, String>>()
    val prestados = HashMap<String, HashMap<String, Puente>>()
    modernos.resolve("vuelta.txt").forEachLine {
        val p = it.split(' ')
        when (p[0]) {
            "C" -> clases[p[1]] = p[2]
            "M" -> miembros.getOrPut(p[1]) { HashMap() }[p[2]] = p[3]
            else -> prestados.getOrPut(p[1]) { HashMap() }[p[2]] = Puente(p[1], p[2], p[3], p[4] == "true", p[5].removePrefix("-"))
        }
    }
    val juego = Clases().apply { modernos.listFiles()!!.filter { it.extension == "jar" }.forEach { leer(it) } }
    val delJuego = juego.todas.keys.toSet()
    val mias = destino.walkTopDown().filter { it.extension == "class" }.associateWith { it.readBytes() }
    mias.values.forEach { juego.leer(it) }
    val propias = juego.todas.keys - delJuego
    // Las clases del juego que trae el core se mudan: no pueden vivir en los paquetes del juego.
    propias.filter { it.startsWith("net/minecraft") }.forEach { clases[it] = VIEJO + it }
    val problemas = LinkedHashSet<String>()

    val cambio = object : Cambio() {
        override fun map(n: String) = clases[n] ?: n
        fun miembro(o: String, clave: String): String {
            val nombre = clave.substringBefore('(')
            return juego.subir(o) { c, k -> miembros[c]?.get(clave) ?: if (k != null && c in delJuego && clave in k.miembros) nombre else null } ?: nombre
        }
        override fun mapMethodName(o: String, n: String, d: String) = if (n[0] == '<' || o[0] == '[') n else miembro(o, n + d)
        override fun mapFieldName(o: String, n: String, d: String) = miembro(o, n)
    }

    // Un método propio que se llame como otro del juego de esa versión lo taparía sin querer.
    propias.forEach { c ->
        juego.todas.getValue(c).miembros.filter { it.contains('(') && it[0] != '<' }.forEach { m ->
            val n = m.substringBefore('('); val d = m.substring(n.length)
            if (cambio.mapMethodName(c, n, d) == n) juego.subir(c) { p, _ -> p.takeIf { miembros[p]?.any { (nuevo, viejo) -> viejo == n && nuevo.endsWith(")" + d.substringAfter(')')) && nuevo.substring(nuevo.indexOf('(')) == d } == true } }
                ?.let { problemas += "$c.$m tapa sin querer a $it.$n, que en esta versión es otra cosa" }
        }
    }

    fun puente(o: String, clave: String, desde: String): Puente? {
        if (o[0] == '[') return null
        var p: Puente? = null
        juego.subir(o) { c, k ->
            p = prestados[c]?.get(clave)
            if (p != null || k != null && c in delJuego && clave in k.miembros) true else null
        }
        // Quien lo hace sí puede pedírselo al juego.
        return p?.takeIf { it.destino.isNotEmpty() || it.quien != desde.substringBefore('$') }?.also {
            if (it.destino.isEmpty() && juego.todas[it.quien]?.miembros?.contains(it.nombre + it.desc) != true) problemas += "$desde usa ${it.clase}.${it.clave}, y ${it.quien} no tiene ${it.nombre}${it.desc}"
        }
    }

    /** Avisa de lo que en esta versión solo está en el cliente y se usa desde un código que también es del servidor. */
    val avisos = LinkedHashSet<String>()
    fun soloCliente(yo: String, donde: String, o: String, clave: String) {
        if (o[0] == '[' || yo.contains("/client/") || juego.todas[yo]?.delCliente?.let { "" in it || donde in it } == true) return
        juego.subir(o) { c, k -> if (k == null || c !in delJuego) null else if ("" in k.delCliente || clave in k.delCliente) true.also { avisos += "$yo.${donde.substringBefore('(')} -> $c.${clave.substringBefore('(')}" } else if (clave in k.miembros) false else null }
    }

    /** Lo prestado se pide a quien lo hace. Va antes de cambiar los nombres. */
    fun conPuentes(b: ByteArray): ByteArray {
        val w = ClassWriter(0); val cr = ClassReader(b); val yo = cr.className
        cr.accept(object : ClassVisitor(Opcodes.ASM9, w) {
            override fun visitMethod(a: Int, n: String, d: String, s: String?, e: Array<String>?): MethodVisitor = object : MethodVisitor(Opcodes.ASM9, super.visitMethod(a, n, d, s, e)) {
                override fun visitMethodInsn(op: Int, o: String, m: String, md: String, i: Boolean) {
                    val p = puente(o, m + md, yo)
                    if (p == null) { soloCliente(yo, n + d, o, m + md); super.visitMethodInsn(op, o, m, md, i); return }
                    if (p.destino.endsWith("()")) { super.visitMethodInsn(op, o, p.destino.removeSuffix("()"), md, i); return }
                    if (p.destino.isNotEmpty()) {
                        val pone = md.endsWith(")V")
                        super.visitFieldInsn(if (pone) Opcodes.PUTFIELD else Opcodes.GETFIELD, p.clase, p.destino, if (pone) md.substring(1, md.length - 2) else md.substring(2))
                        return
                    }
                    if (p.constructor) {
                        if (n == "<init>" && o == cr.superName) problemas += "$yo hereda de $o con un constructor prestado"
                        // Debajo de lo que devuelve quedan los dos huecos del NEW, que ya no hacen falta.
                        super.visitMethodInsn(Opcodes.INVOKESTATIC, p.quien, p.nombre, p.desc, false)
                        super.visitInsn(Opcodes.DUP_X2)
                        repeat(3) { super.visitInsn(Opcodes.POP) }
                        return
                    }
                    if (op == Opcodes.INVOKESPECIAL) problemas += "$yo.$n llama a super.$m, que en esta versión es prestado"
                    super.visitMethodInsn(Opcodes.INVOKESTATIC, p.quien, p.nombre, p.desc, false)
                }

                override fun visitMaxs(pila: Int, locales: Int) = super.visitMaxs(pila + 1, locales)

                override fun visitFieldInsn(op: Int, o: String, m: String, md: String) {
                    val p = puente(o, m, yo)
                    if (p == null) { soloCliente(yo, n + d, o, m); super.visitFieldInsn(op, o, m, md); return }
                    if (p.destino.isNotEmpty()) { super.visitFieldInsn(op, o, p.destino, md); return }
                    if (op == Opcodes.PUTFIELD || op == Opcodes.PUTSTATIC) problemas += "$yo.$n escribe en $m, que en esta versión es prestado"
                    super.visitMethodInsn(Opcodes.INVOKESTATIC, p.quien, p.nombre, p.desc, false)
                }

                override fun visitInvokeDynamicInsn(m: String, md: String, h: Handle, vararg x: Any) {
                    val nuevos = x.map { v ->
                        if (v !is Handle || v.tag < Opcodes.H_INVOKEVIRTUAL) v
                        else puente(v.owner, v.name + v.desc, yo)?.let {
                            if (it.destino.endsWith("()")) return@let Handle(v.tag, v.owner, it.destino.removeSuffix("()"), v.desc, v.isInterface)
                            if (it.destino.isNotEmpty()) problemas += "$yo.$n usa ${v.owner}::${v.name}, que en esta versión es un campo: hace falta una lambda"
                            Handle(Opcodes.H_INVOKESTATIC, it.quien, it.nombre, it.desc, false)
                        } ?: v
                    }
                    super.visitInvokeDynamicInsn(m, md, h, *nuevos.toTypedArray())
                }
            }
        }, 0)
        return w.toByteArray()
    }
    val nuevas = mias.values.map { cambio.aplicar(conPuentes(it)) }
    avisos.forEach { println("solo del cliente: $it") }
    if (problemas.isNotEmpty()) throw GradleException(problemas.joinToString("\n"))
    mias.keys.forEach { it.delete() }
    nuevas.forEach { b -> destino.resolve(ClassReader(b).className + ".class").apply { parentFile.mkdirs(); writeBytes(b) } }
}

/**
 * Hasta 1.8.9 un modelo no puede llevar a la vez "parent" y "elements": se queda con los suyos y copia lo demás de sus padres.
 * De quién venía queda en "totelum_parent", que lee el core para saber cómo se coge ("display" de 1.9).
 */
fun modelosDeAntes(recursos: File) {
    val assets = recursos.resolve("assets")
    val leidos = HashMap<File, Map<*, *>>()
    fun leer(f: File) = leidos.getOrPut(f) { JsonSlurper().parse(f, "UTF-8") as Map<*, *> }
    fun archivo(id: String) = assets.resolve(id.substringBefore(':', "minecraft") + "/models/" + id.substringAfter(':') + ".json")
    val nuevos = LinkedHashMap<File, Map<*, *>>()
    assets.walkTopDown().filter { it.extension == "json" && it.relativeTo(assets).invariantSeparatorsPath.split('/').getOrNull(1) == "models" }.forEach { f ->
        val m = leer(f)
        if (m["parent"] == null || (m["elements"] as? List<*>).isNullOrEmpty()) return@forEach
        val r = LinkedHashMap(m)
        var padre = m["parent"] as String?
        var n = 0
        while (padre != null && n++ < 32) {
            val p = archivo(padre).takeIf { it.isFile }?.let { leer(it) } ?: break
            (p["textures"] as? Map<*, *>)?.let { r["textures"] = it + (r["textures"] as? Map<*, *>).orEmpty() }
            if ("ambientocclusion" !in r) p["ambientocclusion"]?.let { r["ambientocclusion"] = it }
            padre = p["parent"] as String?
        }
        r["totelum_parent"] = r.remove("parent")
        nuevos[f] = r
    }
    nuevos.forEach { (f, m) -> f.writeText(JsonOutput.toJson(m)) }
}
