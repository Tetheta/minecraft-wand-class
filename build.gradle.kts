plugins {
    java
}

val rawName = providers.gradleProperty("studentName").getOrElse("demo")
val safeName = rawName.lowercase().replace(Regex("[^a-z0-9]"), "").ifEmpty { "demo" }
val capName = safeName.replaceFirstChar { it.uppercase() }
val pluginName = "${capName}Wand"
val mainPackage = "edu.classroom.$safeName"
val mainClass = "$mainPackage.WandPlugin"
val commandName = "${safeName}_wand"

group = mainPackage
version = providers.gradleProperty("pluginVersion").getOrElse("1.0.0")

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

val generatedJavaDir = layout.buildDirectory.dir("generated/sources/student/java")

val prepareStudentSource by tasks.registering(Copy::class) {
    from("src/main/java/edu/classroom/template")
    into(generatedJavaDir.map { it.dir("edu/classroom/$safeName") })
    filter { line ->
        line.replace("package edu.classroom.template;", "package $mainPackage;")
    }
}

sourceSets {
    main {
        java.setSrcDirs(listOf(generatedJavaDir))
    }
}

tasks.compileJava {
    dependsOn(prepareStudentSource)
    options.encoding = "UTF-8"
}

tasks.processResources {
    filesMatching("plugin.yml") {
        expand(
            "pluginName" to pluginName,
            "version" to project.version,
            "mainClass" to mainClass,
            "studentName" to safeName,
            "commandName" to commandName
        )
    }
}

tasks.jar {
    archiveBaseName.set("${safeName}-wand")
}
