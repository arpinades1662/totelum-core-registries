package totelum

import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.minecraftforge.gradle.ForgeGradleExtensionForProject
import net.minecraftforge.gradle.MinecraftExtensionForProject
import net.minecraftforge.renamer.gradle.RenamerExtension
import net.neoforged.moddevgradle.dsl.NeoForgeExtension
import net.neoforged.moddevgradle.legacyforge.internal.NonStrictDependencyTransform
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.tasks.Jar
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.*
import org.gradle.language.jvm.tasks.ProcessResources
import java.io.File

class ModPlugin : Plugin<Project> {
    override fun apply(project: Project) = with(project) {
        val nodo = Nodo(this)
        pluginManager.apply("java")
        group = nodo.mod.getValue("grupo")
        version = nodo.mod.getValue("version")

        configurarStonecutter(nodo)
        configurarJava(nodo)
        configurarRecursos(nodo)

        val jarFinal: Provider<File> = when {
            nodo.esFabric -> fabric(nodo)
            nodo.esNeoForge -> neoforge(nodo)
            else -> forge(nodo)
        }

        val recolectar = tasks.register<Copy>("recolectar") {
            group = "totelum"
            description = "Copia el jar listo para publicar a dist/"
            from(jarFinal)
            into(rootDir.resolve("dist/${nodo.mod["version"]}"))
            rename { nombreJar(nodo) }
            // Un jar que solo lleva src/core compila sin errores, pero no hace nada dentro del juego.
            val nucleo = rootDir.resolve("src/core/java")
            doFirst {
                val comunes = nucleo.walkTopDown().filter { it.extension == "java" }
                    .map { it.relativeTo(nucleo).invariantSeparatorsPath.removeSuffix(".java") }.toSet()
                val completo = java.util.zip.ZipFile(jarFinal.get()).use { z ->
                    z.entries().asSequence().map { it.name }.filter { it.endsWith(".class") }
                        .any { it.removeSuffix(".class").substringBefore('$') !in comunes }
                }
                if (!completo) throw GradleException("${jarFinal.get().name} solo contiene src/core: falta el código del cargador")
            }
        }        // Repositorio local para que otros mods del taller puedan depender de este.
        val artefacto = "${nodo.id}-${nodo.mc}-${nodo.cargador}"
        val numero = nodo.mod.getValue("version")
        val instalar = tasks.register<Copy>("instalar") {
            group = "totelum"
            description = "Deja el jar en .tools/maven-local"
            from(jarFinal)
            into(nodo.mavenLocal.resolve("totelum/$artefacto/$numero"))
            rename { "$artefacto-$numero.jar" }
            doLast {
                destinationDir.resolve("$artefacto-$numero.pom").writeText(
                    "<project><modelVersion>4.0.0</modelVersion><groupId>totelum</groupId>" +
                        "<artifactId>$artefacto</artifactId><version>$numero</version></project>"
                )
            }
        }
        tasks.named("build") { dependsOn(recolectar, instalar) }

        tasks.register<PublicarCurseForge>("publicarCurseForge") {
            group = "totelum"
            description = "Sube el jar a CurseForge (simulación salvo -Pconfirmar=si)"
            jar.fileProvider(jarFinal)
            nombreArchivo.set(nombreJar(nodo))
            nombreVisible.set("${nodo.mod["nombre"]} ${nodo.mod["version"]} (${nodo.cargador} ${nodo.mc})")
            proyecto.set(nodo.mod["curseforge.id"].orEmpty())
            tipo.set(nodo.mod["curseforge.tipo"] ?: "release")
            versionesMc.set(nodo.compatibles)
            etiquetas.set(
                listOf(mapOf("fabric" to "Fabric", "forge" to "Forge", "neoforge" to "NeoForge").getValue(nodo.cargador)) +
                    "Java ${nodo.java}" + nodo.mod.lista("curseforge.entorno").ifEmpty { listOf("Client", "Server") }
            )
            relaciones.set(nodo.mod.lista("curseforge.requiere") + if (nodo.esFabric) listOf("fabric-api") else emptyList())
            cambios.set(ultimosCambios(rootDir.resolve("CHANGELOG.md")))
            secretos.set(nodo.entorno.resolve("../.secrets/curseforge.env").canonicalFile)
            confirmar.set(providers.gradleProperty("confirmar").map { it == "si" }.orElse(false))
        }
        Unit
    }

    private fun nombreJar(n: Nodo) = "${n.id}-${n.mod["version"]}+${n.mc}-${n.cargador}.jar"

    private fun ultimosCambios(f: File): String {
        if (!f.isFile) return ""
        val lineas = f.readLines()
        val i = lineas.indexOfFirst { it.startsWith("## ") }
        return if (i < 0) "" else lineas.drop(i).let { l -> listOf(l.first()) + l.drop(1).takeWhile { !it.startsWith("## ") } }
            .joinToString("\n").trim()
    }

    private fun Project.principal() = extensions.getByType<JavaPluginExtension>().sourceSets.getByName("main")

    /** Constantes para los comentarios //? if fabric, //? if forge, //? if neoforge. */
    private fun Project.configurarStonecutter(n: Nodo) {
        extensions.getByType<StonecutterBuildExtension>().apply {
            CARGADORES.forEach { constants.put(it, it == n.cargador) }
            // Mojang renombró ResourceLocation a Identifier en 1.21.11: se escribe siempre el nombre antiguo.
            replacements.string(!n.menorQue("1.21.11")) { replace("ResourceLocation", "Identifier") }
        }
    }

    private fun Project.configurarJava(n: Nodo) {
        extensions.getByType<JavaPluginExtension>().toolchain.languageVersion.set(JavaLanguageVersion.of(n.java))
        tasks.withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
            if (n.java > 8) options.release.set(n.bytecode)
        }
        tasks.withType<Jar>().configureEach {
            isPreserveFileTimestamps = false
            isReproducibleFileOrder = true
            from(rootDir.resolve("LICENSE")) { rename { "META-INF/LICENSE_${n.id}" } }
        }
        repositories.mavenCentral()
        // Cada grupo se busca solo en su sitio: menos peticiones y menos fallos de red.
        repositories.exclusiveContent {
            forRepository { repositories.maven(n.mavenLocal) }
            filter { includeGroup("totelum") }
        }
        repositories.exclusiveContent {
            forRepository { repositories.maven("https://maven.fabricmc.net/") }
            filter { includeGroupAndSubgroups("net.fabricmc") }
        }

        val main = principal()
        main.java.srcDir(rootDir.resolve("src/core/java"))
        if (n.esLegacy) {
            // Las anteriores a 1.12.2 salen del mismo código, con sus comentarios //? if resueltos (Antiguas.kt).
            val preparar = if (!n.menorQue("1.12.2")) null else tasks.register<PrepararFuentes>("prepararFuentes") {
                carpetas.from(rootDir.resolve("src/legacy/java"))
                carpetas.from(rootDir.resolve("src/ancient/java"))
                mc.set(n.mc)
                salida.set(layout.buildDirectory.dir("generated/totelum/antiguas"))
            }
            // Stonecutter añade el código moderno al evaluar; aquí se sustituye por el de 1.12.2.
            afterEvaluate {
                main.java.setSrcDirs(listOf(rootDir.resolve("src/core/java"), preparar ?: rootDir.resolve("src/legacy/java")))
                main.resources.setSrcDirs(listOf(rootDir.resolve("src/main/resources"), rootDir.resolve("src/legacy/resources")))
                // Los modelos de los que parten los de los mods, y que el juego no trae hasta 1.9.
                if (n.menorQue("1.9")) main.resources.srcDir(rootDir.resolve("src/ancient/resources"))
            }
        }

        // La lógica pura (src/core) se prueba una sola vez, en el nodo base.
        val base = name == (n.mod["base"] ?: "1.20.1-fabric")
        if (base) {
            extensions.getByType<JavaPluginExtension>().sourceSets.getByName("test").java
                .srcDir(rootDir.resolve("src/core/test/java"))
            dependencies.add("testImplementation", "org.junit.jupiter:junit-jupiter:5.14.1")
            dependencies.add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher:1.14.1")
        }
        tasks.withType<Test>().configureEach {
            useJUnitPlatform()
            enabled = base
        }
    }

    private fun Project.configurarRecursos(n: Nodo) {
        val variables = n.variables()
        val generados = layout.buildDirectory.dir("generated/totelum/recursos")
        val generar = tasks.register<GenerarRecursos>("generarRecursos") {
            nombre.set(n.mod.getValue("nombre"))
            recursos.set(n.dato("pack.recursos"))
            datos.set(n.dato("pack.datos"))
            legacy.set(n.esLegacy)
            idiomas.from(fileTree(rootDir.resolve("src/main/resources/assets")) { include("*/lang/*.json") })
            raizAssets.set(rootDir.resolve("src/main/resources").path)
            salida.set(generados)
        }
        tasks.named<ProcessResources>("processResources") {
            duplicatesStrategy = DuplicatesStrategy.EXCLUDE
            inputs.properties(variables)
            from(generar)

            val plantillas = listOf(
                "fabric.mod.json", "mcmod.info", "version.properties", "META-INF/mods.toml", "META-INF/neoforge.mods.toml", "*.mixins.json"
            )
            filesMatching(plantillas) { expand(variables) }
            if (!n.conRefmap) filesMatching("*.mixins.json") { filter { l: String -> if (l.contains("\"refmap\"")) "" else l } }

            if (!n.esFabric) exclude("fabric.mod.json")
            if (!n.esNeoForge) exclude("META-INF/neoforge.mods.toml")
            if (!n.esForge || n.esLegacy) exclude("META-INF/mods.toml")
            // Gradle no ve los cambios de lo que hay dentro de filesMatching.
            if (n.esNeoForge && n.menorQue("1.20.4")) inputs.property("dependencias", "mandatory")
            if (n.esNeoForge && n.menorQue("1.20.5")) {
                // NeoForge estrenó su propio archivo en 1.20.5; antes leía mods.toml.
                filesMatching("META-INF/neoforge.mods.toml") {
                    path = "META-INF/mods.toml"
                    // Las dos primeras todavía preguntan como Forge si una dependencia hace falta.
                    if (n.menorQue("1.20.4")) filter { l: String -> l.replace(Regex("^(\\s*)type\\s*=\\s*\"(\\w+)\"")) { "${it.groupValues[1]}mandatory = ${it.groupValues[2] == "required"}" } }
                }
            }
            if (n.esLegacy) filesMatching("assets/*/blockstates/*.json") {
                // 1.12.2 llama "normal" a la variante única y ya busca los modelos dentro de block/.
                filter { l: String -> l.replace("\"\":", "\"normal\":").replace(Regex("(\"model\"\\s*:\\s*\"[a-z0-9_.-]+:)block/"), "$1") }
            }
            // Hasta 1.10.2 los idiomas se buscan como en_US.
            if (n.menorQue("1.11")) filesMatching("assets/*/lang/*.lang") {
                name = name.removeSuffix(".lang").let { it.substringBefore('_') + "_" + it.substringAfter('_').uppercase() } + ".lang"
            }
            if (n.menorQue("1.9")) doLast { modelosDeAntes(destinationDir) }
            if (n.esLegacy) exclude("assets/*/lang/*.json", "assets/*/items/**", "data/**")
            if (n.sinMixin) exclude("*.mixins.json")
            if (!n.sinMixin || n.esLegacy) exclude("META-INF/coremods.json", "META-INF/*.js")

            // Las carpetas de datos se escriben con los nombres nuevos (1.21+) y se adaptan a versiones viejas.
            if (n.menorQue("1.21")) {
                val viejos = mapOf(
                    "recipe" to "recipes", "loot_table" to "loot_tables", "advancement" to "advancements",
                    "structure" to "structures", "predicate" to "predicates", "item_modifier" to "item_modifiers",
                    "function" to "functions",
                )
                val etiquetas = mapOf("item" to "items", "block" to "blocks", "entity_type" to "entity_types", "fluid" to "fluids", "function" to "functions")
                eachFile {
                    val s = path.split('/').toMutableList()
                    if (s.size > 3 && s[0] == "data") {
                        if (s[2] == "tags") etiquetas[s[3]]?.let { s[3] = it } else viejos[s[2]]?.let { s[2] = it }
                        path = s.joinToString("/")
                    }
                }
                includeEmptyDirs = false
            }
        }
    }

    // ---------------------------------------------------------------- Fabric

    private fun Project.fabric(n: Nodo): Provider<File> {
        pluginManager.apply(if (n.ofuscado) "net.fabricmc.fabric-loom-remap" else "net.fabricmc.fabric-loom")
        val loom = extensions.getByType<LoomGradleExtensionAPI>()
        val impl = if (n.ofuscado) "modImplementation" else "implementation"
        dependencies.apply {
            add("minecraft", "com.mojang:minecraft:${n.mc}")
            if (n.menorQue("1.14.4")) add("mappings", loom.layered { mappings(MapeosViejos.archivo(n.entorno.resolve("../.tools").canonicalFile)) })
            else if (n.ofuscado) add("mappings", loom.officialMojangMappings())
            add(impl, "net.fabricmc:fabric-loader:${n.dato("fabric.loader")}")
            // La de la 1.14 es de antes de partirla en módulos.
            add(impl, "${if (n.mc == "1.14") "net.fabricmc:fabric" else "net.fabricmc.fabric-api:fabric-api"}:${n.dato("fabric.api")}")
            n.dependencias.forEach { add(impl, it) }
        }
        if (n.ofuscado) {
            loom.mixin.useLegacyMixinAp.set(true)
            loom.mixin.defaultRefmapName.set("${n.id}.refmap.json")
        }
        loom.runs.configureEach { runDir("run/$name") }
        // Loom guarda estas librerías en el disco: preguntar por ellas a Mojang solo satura la conexión.
        repositories.withType<MavenArtifactRepository>().configureEach {
            if (url.host == "libraries.minecraft.net") content {
                excludeGroupAndSubgroups("remapped")
                excludeGroup("net.minecraft")
            }
        }
        return tasks.named<Jar>(if (n.ofuscado) "remapJar" else "jar").flatMap { it.archiveFile }.map { it.asFile }
    }

    // -------------------------------------------------------------- NeoForge

    private fun Project.neoforge(n: Nodo): Provider<File> {
        pluginManager.apply("net.neoforged.moddev")
        val main = principal()
        extensions.getByType<NeoForgeExtension>().apply {
            version = n.dato("neoforge")
            runs.register("client") { client(); gameDirectory.set(file("run/client")) }
            runs.register("server") { server(); gameDirectory.set(file("run/server")); programArgument("--nogui") }
            mods.register(n.id) { sourceSet(main) }
        }
        if (n.menorQue("1.20.4") || n.mc == "1.20.5") dependencies.components {
            withModule<NeoForgeViejo>("net.neoforged:neoforge")
            withModule<NeoFormViejo>("net.neoforged:neoform")
            // Mojang pide versiones exactas de sus librerías, y no son las de NeoForge.
            withModule<NonStrictDependencyTransform>("net.neoforged:minecraft-dependencies")
        }
        n.dependencias.forEach { dependencies.add("implementation", it) }
        return tasks.named<Jar>("jar").flatMap { it.archiveFile }.map { it.asFile }
    }

    // ----------------------------------------------------------------- Forge

    private fun Project.forge(n: Nodo): Provider<File> {
        pluginManager.apply("net.minecraftforge.gradle")
        val main = principal()
        // Forge 1.17+ carga cada mod como un módulo: clases y recursos deben ir en la misma carpeta.
        val unida = layout.buildDirectory.dir("sourcesSets/main")
        main.java.destinationDirectory.set(unida)
        main.output.setResourcesDir(unida)
        // processResources borra lo que no es suyo: si escribiera ahí se llevaría las clases ya compiladas.
        // Por eso los recursos se preparan aparte y se unen al acabar de compilar.
        val recursos = layout.buildDirectory.dir("recursos/main")
        val procesar = tasks.named<ProcessResources>("processResources") { destinationDir = recursos.get().asFile }
        tasks.named<JavaCompile>("compileJava") {
            inputs.files(procesar).withPropertyName("recursosUnidos")
            doLast {
                val origen = recursos.get().asFile
                val destino = unida.get().asFile
                destino.walkTopDown().filter { it.isFile && it.extension != "class" && !origen.resolve(it.relativeTo(destino)).exists() }
                    .toList().forEach { it.delete() }
                origen.copyRecursively(destino, overwrite = true)
            }
        }

        if (n.sinMixin && !n.esLegacy) tasks.named<JavaCompile>("compileJava") { exclude("**/mixin/**") }

        val minecraft = extensions.getByType<MinecraftExtensionForProject>()
        val fg = extensions.getByType<ForgeGradleExtensionForProject>()
        if (n.version.containsKey("forge.mapeos")) minecraft.mappings(n.dato("forge.mapeos"), n.dato("forge.mapeos.version"))
        else minecraft.mappings("official", n.mc)

        repositories.apply {
            minecraft.mavenizer(this)
            maven(fg.forgeMaven)
            maven(fg.minecraftLibsMaven)
        }

        val config = "${n.id}.mixins.json"
        minecraft.runs {
            for (lado in listOf("client", "server")) register(lado) {
                workingDir.set(layout.projectDirectory.dir("run/$lado"))
                if (lado == "server") args("--nogui")
                if (n.conMixins) args("-mixin.config=$config")
                // El BootstrapLauncher de 1.17 y 1.18 no exporta su paquete y el lanzador de ForgeGradle no puede abrirlo.
                if (!n.menorQue("1.17") && n.menorQue("1.19")) jvmArgs("--add-exports=cpw.mods.bootstraplauncher/cpw.mods.bootstraplauncher=ALL-UNNAMED")
                mods { register(n.id) { source(main) } }
            }
        }
        val forge = minecraft.dependency("net.minecraftforge:forge:${n.mc}-${n.dato("forge")}")
        dependencies.addProvider("implementation", forge.asProvider())

        // Mojang no publicó sus nombres hasta la 1.14.4: antes se compila con un Forge al que se los ponemos nosotros.
        val nombres = if (n.esLegacy || !n.version.containsKey("forge.mapeos")) null
        else NombresForge(n.entorno.resolve("../.tools").canonicalFile, n.mc, n.dato("forge.mapeos"), n.dato("forge.mapeos.version")).also { it.preparar() }
        val esForge = { f: File -> f.name.startsWith("forge-${n.mc}") && !f.name.endsWith("-launcher.jar") }
        val conMojang = nombres?.let {
            tasks.register<RenombrarMiembros>("ponerNombresDeMojang") {
                entrada.from(main.compileClasspath.filter(esForge))
                librerias.from(main.compileClasspath.filter { f -> !esForge(f) })
                miembros.set(it.miembros)
                desde.set(2)
                hasta.set(3)
                salida.set(layout.buildDirectory.file("mojang/forge-${n.mc}-mojang.jar"))
            }.also { tarea ->
                val clases = files(tarea) + main.compileClasspath.filter { f -> !esForge(f) }
                tasks.named<JavaCompile>("compileJava") { classpath = clases }
            }
        }

        if (!n.esLegacy && n.menorQue("1.17")) {
            val traducir = tasks.register<TraducirClases>("traducirClases") {
                if (nombres != null) hecha.set(nombres.clases)
                else {
                    mojang.set(gradle.gradleUserHomeDir.resolve("caches/minecraftforge/forgegradle/mavenizer/caches/minecraft_tasks/${n.mc}/client_mappings.txt"))
                    mcp.fileProvider(forge.toObfFile)
                }
                salida.set(layout.buildDirectory.dir("generated/totelum/java"))
            }
            // Las carpetas de main no se tocan: Stonecutter las lee para saber qué generar.
            val activo = extensions.getByType<StonecutterBuildExtension>().current.isActive
            traducir.configure {
                dependsOn("stonecutterGenerate")
                if (activo) fuentes.from(rootDir.resolve("src/main/java"))
                else fuentes.from(layout.buildDirectory.dir("generated/stonecutter/main/java"))
            }
            afterEvaluate {
                tasks.named<JavaCompile>("compileJava") { setSource(files(rootDir.resolve("src/core/java"), traducir)) }
            }
        }

        // La consola remota de desarrollo de las antiguas se cierra tras el primer mensaje: "mods probar" escribe en la del servidor.
        if (n.esLegacy) tasks.withType<JavaExec>().configureEach { if (name == "runServer") standardInput = System.`in` }
        if (n.menorQue("1.12.2")) {
            // Se compila con los nombres de 1.12.2 y las clases vuelven después a los de su versión (Antiguas.kt).
            val nombres = tasks.register<NombresModernos>("nombresModernos") {
                entrada.from(configurations.named("compileClasspath"))
                aSrg.fileProvider(forge.toSrgFile)
                modernos.set(n.entorno.resolve("antiguas/nombres-39-1.12.txt"))
                clases.set(n.entorno.resolve("antiguas/clases.txt"))
                puentes.set(n.entorno.resolve("antiguas/puentes.txt"))
                firmas.set(n.entorno.resolve("antiguas/firmas.txt"))
                mc.set(n.mc)
                salida.set(layout.buildDirectory.dir("antiguas"))
            }
            tasks.named<JavaCompile>("compileJava") {
                val carpeta = nombres.flatMap { it.salida }
                inputs.files(nombres).withPropertyName("nombresModernos")
                options.isIncremental = false
                options.compilerArgs.addAll(listOf("-Xmaxerrs", "1000"))
                classpath = files(nombres.map { t -> t.salida.asFileTree.matching { include("*.jar") } }, configurations.getByName("compileClasspath").filter { !NombresModernos.esDelJuego(it) })
                doLast { nombresNativos(unida.get().asFile, carpeta.get().asFile) }
            }
        }

        val jar = tasks.named<Jar>("jar") {
            if (n.conMixins) manifest.attributes(mapOf("MixinConfigs" to config))
        }
        if (!n.forgeSrg) {
            n.dependencias.forEach { dependencies.add("implementation", it) }
            return jar.flatMap { it.archiveFile }.map { it.asFile }
        }

        if (nombres != null && !n.conMixins) {
            n.dependencias.forEach { dependencies.add("implementation", it) }
            val srg = tasks.register<RenombrarMiembros>("ponerNombresSrg") {
                entrada.from(jar)
                librerias.from(conMojang, main.compileClasspath.filter { !esForge(it) })
                miembros.set(nombres.miembros)
                desde.set(3)
                hasta.set(4)
                salida.set(layout.buildDirectory.file("libs/${n.id}-${project.version}-srg.jar"))
            }
            return srg.flatMap { it.salida }.map { it.asFile }
        }

        // Hasta 1.20.4 el jar publicado tiene que llevar nombres SRG.
        pluginManager.apply("net.minecraftforge.renamer")
        val renamer = extensions.getByType<RenamerExtension>()
        if (nombres != null) renamer.setMappings(files(nombres.srg)) else renamer.mappings(forge.toSrg)
        n.dependencias.forEach { dependencies.addProvider("implementation", renamer.dependency(it)) }
        if (!n.conMixins) {
            return renamer.classes(jar) { archiveClassifier.set("srg") }.flatMap { it.output }.map { it.asFile }
        }
        dependencies.add("annotationProcessor", "org.spongepowered:mixin:0.8.7:processor")
        renamer.enableMixinRefmaps {
            config(config)
            refMap.set("${n.id}.refmap.json")
        }
        val mixin = renamer.mixin
        return renamer.classes(jar) {
            archiveClassifier.set("srg")
            mappings(mixin.generatedMappings)
            if (nombres != null) libraries.setFrom(conMojang, main.compileClasspath.filter { f -> !esForge(f) })
        }.flatMap { it.output }.map { it.asFile }
    }
}