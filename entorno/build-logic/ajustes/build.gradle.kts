plugins { `kotlin-dsl` }

dependencies {
    api("dev.kikugie.stonecutter:dev.kikugie.stonecutter.gradle.plugin:0.10.1")
}

gradlePlugin {
    plugins.register("ajustes") {
        id = "totelum.ajustes"
        implementationClass = "totelum.AjustesPlugin"
    }
}