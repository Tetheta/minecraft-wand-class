val rawName = providers.gradleProperty("studentName").getOrElse("demo")
val safeName = rawName.lowercase().replace(Regex("[^a-z0-9]"), "").ifEmpty { "demo" }
rootProject.name = "$safeName-wand"
