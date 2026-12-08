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
