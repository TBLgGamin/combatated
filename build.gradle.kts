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
fabricApi {
    configureTests {
        createSourceSet = false
        enableClientGameTests = false
        eula = true
    }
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
    }
}
