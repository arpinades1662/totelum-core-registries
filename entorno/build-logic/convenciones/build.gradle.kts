plugins { `kotlin-dsl` }

dependencies {
    // Stonecutter y Catalogo ya los carga el plugin de ajustes; aquí solo hacen falta para compilar.
    compileOnly(project(":ajustes"))
    implementation("net.fabricmc:fabric-loom:1.20.2")
    // La usa Loom; aquí, para fabricar los nombres de la 1.14 a la 1.14.3.
    implementation("net.fabricmc:mapping-io:0.8.0")
    // Las dos las trae Loom. Esta, para los nombres de Forge 1.13.2, 1.14.2 y 1.14.3.
    implementation("net.fabricmc:tiny-remapper:0.15.0")
    implementation("net.neoforged.moddev:net.neoforged.moddev.gradle.plugin:2.0.151")
    implementation("net.minecraftforge.gradle:net.minecraftforge.gradle.gradle.plugin:7.0.42")
    implementation("org.ow2.asm:asm-commons:9.9.1")
    implementation("net.minecraftforge.renamer:net.minecraftforge.renamer.gradle.plugin:1.2.0")
}

gradlePlugin {
    plugins.register("mod") {
        id = "totelum.mod"
        implementationClass = "totelum.ModPlugin"
    }
}