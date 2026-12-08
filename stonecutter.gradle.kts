// Stonecutter controller: runs once. build.gradle.kts runs once per Minecraft version.
plugins {
    id("dev.kikugie.stonecutter")
    alias(libs.plugins.loom) apply false
    alias(libs.plugins.errorprone) apply false
    alias(libs.plugins.mod.publish) apply false
    alias(libs.plugins.spotless)
}

// The version whose code is uncommented in src/. Switch with the IntelliJ
// Stonecutter plugin or `./gradlew "Set active project to 26.2"`.
stonecutter active "26.3"

repositories {
    mavenCentral()
}

// Sources are shared by every version, so formatting runs once here.
spotless {
    java {
        target("src/**/*.java")
        palantirJavaFormat(
            libs.versions.palantir.java.format
                .get(),
        ).formatJavadoc(true)
        // palantir writes `//?` as `// ?`, which Stonecutter no longer reads as a condition.
        replaceRegex("Stonecutter conditions", "(?m)^(\\s*)// \\?", "$1//?")
        removeUnusedImports()
        forbidWildcardImports()
        endWithNewline()
    }
    kotlinGradle {
        target("*.gradle.kts")
        ktlint()
    }
    json {
        target("src/**/*.json")
        gson().indentWithSpaces(2)
    }
    format("misc") {
        target("*.md", ".github/**/*.yml", ".github/**/*.md", "gradle/*.toml", "versions/*/gradle.properties", ".gitignore")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

// README.modrinth.md is README.md for the Modrinth project page, which can't load files from this repository: every
// image and link points at GitHub, the logo is a PNG, and the mermaid diagram (which Modrinth can't draw) is left out.
// Regenerate it after changing the README.
tasks.register("modrinthReadme") {
    group = "combatated"
    description = "Writes README.modrinth.md from README.md with absolute GitHub URLs."
    val source = layout.projectDirectory.file("README.md").asFile
    val target = layout.projectDirectory.file("README.modrinth.md").asFile
    inputs.file(source)
    outputs.file(target)
    doLast {
        val repo = "https://github.com/TBLgGamin/combatated"
        val raw = "https://raw.githubusercontent.com/TBLgGamin/combatated/main"
        val text =
            source
                .readText()
                .replace(
                    Regex("<picture>.*?</picture>", RegexOption.DOT_MATCHES_ALL),
                    "<img src=\"$raw/docs/media/combatated-logo-dark.png\" alt=\"Combatated\" width=\"480\">",
                ).replace(Regex("```mermaid.*?```\\n\\n", RegexOption.DOT_MATCHES_ALL), "")
                .replace(Regex("""(src|srcset)="(?!https?:|#)([^"]+)"""")) { "${it.groupValues[1]}=\"$raw/${it.groupValues[2]}\"" }
                .replace(Regex("""href="(?!https?:|#)([^"]+)"""")) { "href=\"$repo/blob/main/${it.groupValues[1]}\"" }
                .replace(Regex("""\]\((?!https?:|#)([^)]+)\)""")) { "]($repo/blob/main/${it.groupValues[1]})" }
        target.writeText(text)
    }
}
