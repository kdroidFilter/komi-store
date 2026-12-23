plugins {
    alias(libs.plugins.convention.kmp.library)
    alias(libs.plugins.convention.web)
    // No UI here: the compiler only marks the states as stable, for the screens that read them
    alias(libs.plugins.compose.compiler)
}

val generateTexts by tasks.registering {
    val strings = layout.projectDirectory.file("../core/presentation/src/commonMain/composeResources/values/strings.xml")
    val output = layout.buildDirectory.dir("generated/texts")
    inputs.file(strings)
    outputs.dir(output)
    doLast {
        val xml = strings.asFile.readText()

        fun names(tag: String) = Regex("<$tag\\s+name=\"(\\w+)\"").findAll(xml).map { it.groupValues[1] }.sorted()
        val file = output.get().file("zed/rainxch/core/presentation/texts/Texts.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            buildString {
                appendLine("package zed.rainxch.core.presentation.texts\n")
                appendLine("/** The keys of strings.xml. */")
                appendLine("object Texts {")
                names("string").forEach { appendLine("    val $it get() = TextKey(\"$it\")") }
                appendLine("}\n")
                appendLine("object Plurals {")
                names("plurals").forEach { appendLine("    val $it get() = PluralKey(\"$it\")") }
                appendLine("}")
            },
        )
    }
}

kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(generateTexts)
            dependencies {
                implementation(projects.core.domain)
                implementation(projects.core.data)
                rootDir.resolve("feature").listFiles()!!.filter { it.resolve("domain").isDirectory }.sorted().forEach {
                    implementation(project(":feature:${it.name}:domain"))
                }

                api(libs.jetbrains.compose.runtime)
                api(libs.jetbrains.lifecycle.viewmodel)
                api(libs.jetbrains.lifecycle.viewmodel.savedstate)
                api(libs.kotlinx.collections.immutable)
                implementation(libs.kotlinx.datetime)
                implementation(libs.bundles.koin.common)
                implementation(libs.bundles.ktor.common)
                implementation(libs.touchlab.kermit)
                implementation(libs.markdown.parser)
                implementation(libs.highlights)
            }
        }
        jvmTest {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}
