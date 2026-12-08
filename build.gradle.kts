import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

// Runs once per Minecraft version (Stonecutter node), with that node's
// versions/<mc>/gradle.properties on top of the root gradle.properties.
plugins {
    id("net.fabricmc.fabric-loom")
    id("net.ltgt.errorprone")
    id("me.modmuss50.mod-publish-plugin")
}

fun prop(name: String): String = property(name).toString()

val modId = prop("mod.id")
val minecraft = prop("deps.minecraft")
val javaRelease = 25

version = "${prop("mod.version")}+$minecraft"
group = prop("mod.group")
base.archivesName = modId

repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
}

val mixinAgent =
    configurations.named("compileClasspath").map { classpath ->
        classpath.incoming
            .artifactView {
                componentFilter { it is ModuleComponentIdentifier && it.module == "sponge-mixin" }
            }.files
    }

loom {
    splitEnvironmentSourceSets()
    mods.register(modId) {
        sourceSet(sourceSets.main.get())
        sourceSet(sourceSets.getByName("client"))
    }
    runs.configureEach {
        runDirectory = rootProject.layout.projectDirectory.dir("run")
        // Enhanced hotswap: add/remove methods and fields while debugging.
        // Needs JetBrains Runtime, which the run tasks below are pinned to.
        jvmArguments.addAll("-XX:+AllowEnhancedClassRedefinition", "-Dmixin.debug.verify=true")
        // Mixin agent: edit mixin bodies and recompile without a restart.
        jvmArguments.add(mixinAgent.map { "-javaagent:${it.singleFile.absolutePath}" })
        task {
            javaLauncher =
                javaToolchains.launcherFor {
                    languageVersion = JavaLanguageVersion.of(javaRelease)
                    vendor = JvmVendorSpec.JETBRAINS
                }
        }
    }
}

// runGameTest (part of `check`) boots a dedicated server with the mod and its
// mixins, then exits: catches crashes and broken mixins on every version.
// runClientGameTest is the other half and never part of the build: it starts a
// real client and shoots the screenshots of src/gametest. That source set is
// the only one with Carpet on its classpath, so neither the jar nor `check`
// ever sees it.
fabricApi {
    configureTests {
        createSourceSet = false
        enableClientGameTests = false
        eula = true
    }
    configureTests {
        modId = "combatated-gametest"
        createSourceSet = true
        enableGameTests = false
        enableClientGameTests = true
    }
}

// `./gradlew screenshots` shoots the scenes of src/gametest: one client per scene group (the part of a scene's name
// before the first dash), with only that group's feature enabled, so every picture shows one feature. `-Pscenes=a,b`
// picks scenes or groups. The groups and feature ids are read from the sources, so adding a scene needs no change here.
val sceneGroups =
    Regex("""Scene\.of\(\s*"([a-z_]+)""")
        .findAll(rootProject.file("src/gametest/java/io/github/tblggamin/combatated/gametest/Scenes.java").readText())
        .map { it.groupValues[1] }
        .distinct()
        .toList()
val featureIds =
    Regex("""new FeatureInfo\(\s*"([a-z_]+)"""")
        .findAll(rootProject.file("src/main/java/io/github/tblggamin/combatated/feature/FeatureCatalog.java").readText())
        .map { it.groupValues[1] }
        .toList()
val wantedScenes = providers.gradleProperty("scenes").orElse("")
val shotGroups =
    sceneGroups.filter { group ->
        val wanted =
            wantedScenes
                .get()
                .split(',')
                .map(String::trim)
                .filter(String::isNotEmpty)
        wanted.isEmpty() || wanted.any { it == group || it.startsWith("$group-") }
    }
val screenshotDir =
    rootProject.layout.projectDirectory
        .dir("docs/media/screenshots")
        .asFile.absolutePath

loom {
    runs.named("clientGameTest") {
        // deleteGameTestRunDir empties this directory before every run: never share it with `run`.
        runDirectory = layout.projectDirectory.dir("build/run/clientGameTest")
        systemProperties.put("combatated.scenes", wantedScenes)
        systemProperties.put("combatated.screenshots", screenshotDir)
    }
    shotGroups.forEach { group ->
        runs.register("screenshots_$group") {
            inherit(runs.getByName("clientGameTest"))
            runDirectory = layout.projectDirectory.dir("build/run/screenshots/$group")
            systemProperties.put("combatated.group", group)
            systemProperties.put("combatated.scenes", wantedScenes)
            systemProperties.put("combatated.screenshots", screenshotDir)
        }
    }
}

shotGroups.forEachIndexed { index, group ->
    val configDir = layout.projectDirectory.dir("build/run/screenshots/$group/config/combatated").asFile
    val ids = featureIds
    tasks.matching { it.name == "runScreenshots_$group" }.configureEach {
        if (index > 0) mustRunAfter("runScreenshots_${shotGroups[index - 1]}")
        doFirst {
            configDir.deleteRecursively()
            configDir.mkdirs()
            // `menu` keeps every feature at its default; a feature group enables that feature only.
            if (group != "menu") {
                ids.forEach { id -> configDir.resolve("$id.json").writeText("{\"enabled\": ${id == group}}\n") }
            }
        }
    }
}

tasks.register("screenshots") {
    group = "combatated"
    description = "Shoots the README and Modrinth screenshots (opens a game window per scene group)."
    dependsOn(shotGroups.map { "runScreenshots_$it" })
}

tasks.check {
    // The screenshot harness is compiled with the mod so that it cannot rot; it is never run here.
    dependsOn(sourceSets["gametest"].classesTaskName)
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    implementation("net.fabricmc:fabric-loader:${prop("deps.fabric_loader")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric_api")}")
    // Mod Menu is optional: compiled against for the config screen's entrypoint, never bundled or required.
    compileOnly("maven.modrinth:modmenu:${prop("deps.modmenu")}")
    // Only loaded in dev runs, so the config screen can be opened from Mod Menu.
    localRuntime("maven.modrinth:modmenu:${prop("deps.modmenu")}")

    compileOnly(libs.jspecify)
    errorprone(libs.errorprone.core)
    errorprone(libs.nullaway)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(sourceSets["client"].output)

    // The screenshot run only: Carpet's /player command spawns the opponent bot, and the
    // config screen is opened through Mod Menu's API.
    "gametestRuntimeOnly"("maven.modrinth:carpet:${prop("deps.carpet")}")
    "gametestImplementation"("maven.modrinth:modmenu:${prop("deps.modmenu")}")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaRelease)
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaRelease
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing,-serial,-classfile", "-Werror"))
    options.errorprone {
        disableWarningsInGeneratedCode = true
        error("NullAway")
        option("NullAway:OnlyNullMarked", "true")
        option("NullAway:JSpecifyMode", "true")
        // Mixin fields are injected by @Shadow, never assigned in Java.
        option("NullAway:ExcludedFieldAnnotations", "org.spongepowered.asm.mixin.Shadow")
        check("UnusedVariable", CheckSeverity.ERROR)
        check("MissingOverride", CheckSeverity.ERROR)
        // Mixin handlers are private and only called from injected code.
        option(
            "UnusedMethod:ExemptingMethodAnnotations",
            "org.spongepowered.asm.mixin.injection.Inject,org.spongepowered.asm.mixin.injection.ModifyArg," +
                "com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation",
        )
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.processResources {
    val expansions =
        mapOf(
            "id" to modId,
            "name" to prop("mod.name"),
            "version" to version.toString(),
            "description" to prop("mod.description"),
            "source" to prop("mod.source"),
            "minecraft" to prop("mod.mc_dep"),
            "loader" to prop("deps.fabric_loader"),
            "java" to javaRelease.toString(),
        )
    inputs.properties(expansions)
    filesMatching("fabric.mod.json") { expand(expansions) }
}

tasks.jar {
    val licenseName = "LICENSE_$modId"
    from(rootProject.file("LICENSE")) { rename { licenseName } }
}

publishMods {
    val modrinthId = prop("publish.modrinth")
    val token = providers.environmentVariable("MODRINTH_TOKEN")
    file = tasks.jar.flatMap { it.archiveFile }
    additionalFiles.from(tasks.named<Jar>("sourcesJar").flatMap { it.archiveFile })
    displayName = "${prop("mod.name")} ${prop("mod.version")} for $minecraft"
    version = project.version.toString()
    changelog = providers.environmentVariable("CHANGELOG").orElse("")
    type = STABLE
    modLoaders.add("fabric")
    dryRun = modrinthId.isBlank() || !token.isPresent

    modrinth {
        accessToken = token
        projectId = modrinthId.ifBlank { "dry-run" }
        minecraftVersions.addAll(prop("mod.mc_targets").split(','))
        requires("fabric-api")
        // Keeps the project page in sync; the token needs the "Write projects" scope for this.
        projectDescription =
            providers.fileContents(rootProject.layout.projectDirectory.file("README.modrinth.md")).asText
    }
}
