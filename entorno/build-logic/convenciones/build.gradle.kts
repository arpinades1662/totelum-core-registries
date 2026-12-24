plugins { `kotlin-dsl` }

dependencies {
    // Stonecutter y Catalogo ya los carga el plugin de ajustes; aquí solo hacen falta para compilar.
    compileOnly(project(":ajustes"))
    implementation("net.fabricmc:fabric-loom:1.20.2")
    implementation("net.neoforged.moddev:net.neoforged.moddev.gradle.plugin:2.0.151")
    implementation("net.minecraftforge.gradle:net.minecraftforge.gradle.gradle.plugin:7.0.42")
    implementation("net.minecraftforge.renamer:net.minecraftforge.renamer.gradle.plugin:1.2.0")
}

gradlePlugin {
    plugins.register("mod") {
        id = "totelum.mod"
        implementationClass = "totelum.ModPlugin"
    }
}