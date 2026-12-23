import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication
import groovy.json.JsonOutput
import kotlinx.html.link
import kotlinx.html.meta
import kotlinx.html.script
import kotlinx.html.unsafe
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

// The app as a website: Compose HTML with Kobweb over the view models of :viewmodels.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kobweb.application)
}

group = "zed.rainxch.site"

private val siteDescription = "Find, compare and download the apps published on GitHub, Codeberg and other forges."
private val appResources = rootDir.resolve("core/presentation/src/commonMain/composeResources")

kobweb {
    app {
        index {
            lang.set("en")
            description.set(siteDescription)
            faviconPath.set("/favicon.png")
            head.add {
                meta("theme-color", "#F1EADC")
                link(rel = "manifest", href = basePath.prependTo("/manifest.webmanifest"))
                link(rel = "apple-touch-icon", href = basePath.prependTo("/icon-192.png"))
                link(rel = "stylesheet", href = basePath.prependTo("/fonts/fonts.css"))
                link(rel = "stylesheet", href = basePath.prependTo("/themes.css"))
                script { unsafe { raw(file("head.js").readText()) } }
            }
        }
    }
}

/** strings.xml of each language as JSON: a page loads its own only. */
val generateTexts by tasks.registering {
    val sources = fileTree(appResources) { include("values*/*.xml") }
    val output = layout.buildDirectory.dir("generated/texts")
    inputs.files(sources)
    outputs.dir(output)
    doLast {
        val builder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val escape = Regex("""\\(u([0-9a-fA-F]{4})|.)""")

        fun text(element: Element): String =
            element.textContent.trim().replace(escape) { match ->
                match.groupValues[2].toIntOrNull(16)?.toChar()?.toString()
                    ?: when (val character = match.groupValues[1]) {
                        "n" -> "\n"
                        "t" -> "\t"
                        else -> character
                    }
            }
        // A text without translation comes in English
        lateinit var english: Map<String, Any>
        val folder = output.get().dir("public/texts").asFile.apply { mkdirs() }
        sources.files.groupBy { it.parentFile.name.removePrefix("values").removePrefix("-").replace("-r", "-").ifEmpty { "en" } }.toList().sortedByDescending { it.first == "en" }.forEach { (language, files) ->
            val texts = sortedMapOf<String, Any>()
            files.forEach { file ->
                val root = builder.parse(file).documentElement.childNodes
                (0 until root.length).map(root::item).filterIsInstance<Element>().forEach { element ->
                    texts[element.getAttribute("name")] =
                        if (element.tagName == "plurals") {
                            val items = element.getElementsByTagName("item")
                            (0 until items.length).map { items.item(it) as Element }.associate { it.getAttribute("quantity") to text(it) }
                        } else {
                            text(element)
                        }
                }
            }
            if (language == "en") english = texts
            folder.resolve("$language.json").writeText(JsonOutput.toJson(english + texts))
        }
    }
}

/** The pictures and files the app keeps in its Compose resources, served as they are. */
val copyAppFiles by tasks.registering(Sync::class) {
    from(appResources.resolve("files")) { into("public/files") }
    from(appResources.resolve("drawable/app_icon.png")) { into("public") }
    into(layout.buildDirectory.dir("generated/files"))
}

kotlin {
    configAsKobwebApplication("komi")

    js {
        useEsModules()
        compilerOptions {
            target = "es2015"
            // Without it a Long is an object, and each computation on a date makes several
            freeCompilerArgs.add("-Xes-long-as-bigint")
        }
    }

    sourceSets {
        jsMain {
            resources.srcDir(generateTexts)
            resources.srcDir(copyAppFiles)
            dependencies {
                implementation(projects.viewmodels)
                implementation(projects.core.domain)
                implementation(projects.core.data)
                rootDir.resolve("feature").listFiles()!!.sorted().forEach { feature ->
                    listOf("domain", "data").filter { feature.resolve(it).isDirectory }.forEach {
                        implementation(project(":feature:${feature.name}:$it"))
                    }
                }
                implementation(libs.compose.html.core)
                implementation(libs.jetbrains.compose.runtime)
                implementation(libs.compose.runtime.saveable)
                implementation(libs.kobweb.core)
                implementation(libs.kobweb.silk.foundation)
                implementation(libs.bundles.koin.common)
                implementation(libs.bundles.ktor.common)
                implementation(libs.kotlinx.datetime)
                implementation(libs.markdown.parser)
                implementation(libs.highlights)
                implementation(libs.material.color.utilities)
            }
        }
    }
}

// Repositories, developers… are not known in advance: a static host answers their addresses with this page, which has
// no content of its own. The export of a route with a parameter comes out empty in Kobweb 0.25.1
tasks.named("kobwebExport") {
    val site = layout.projectDirectory.dir(".kobweb/site").asFile
    doLast { site.resolve("index.html").copyTo(site.resolve("404.html"), overwrite = true) }
}
