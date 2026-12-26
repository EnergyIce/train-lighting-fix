plugins {
    id("java")
    id("net.neoforged.moddev.legacyforge") version "2.0.141"
}

group = "io.github.energyice"
version = property("mod_version") as String
base.archivesName = "train-lighting-fix-${property("minecraft_version")}-forge"

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
    //Bundled inside Create's jar at runtime, its classes refer to them
    exclusiveContent {
        forRepository { maven("https://maven.createmod.net") { name = "Create" } }
        filter {
            includeGroup("net.createmod.ponder")
            includeGroup("dev.engine-room.flywheel")
        }
    }
}

legacyForge {
    version = "${property("minecraft_version")}-${property("forge_version")}"
    mods {
        register("trainlightingfix") {
            sourceSet(sourceSets["main"])
        }
    }
}

mixin {
    add(sourceSets["main"], "trainlightingfix.refmap.json")
    config("trainlightingfix.mixins.json")
}

dependencies {
    modCompileOnly("maven.modrinth:create:${property("create_version")}")
    modCompileOnly("net.createmod.ponder:Ponder-Forge-${property("minecraft_version")}:${property("ponder_version")}") { isTransitive = false }
    modCompileOnly("dev.engine-room.flywheel:flywheel-forge-${property("minecraft_version")}:${property("flywheel_version")}") { isTransitive = false }
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

tasks.jar {
    manifest.attributes("Implementation-Version" to project.version, "MixinConfigs" to "trainlightingfix.mixins.json")
}

//The light rules on a made up carriage, plain Java
val lightCheck by tasks.registering(JavaExec::class) {
    classpath = sourceSets["test"].output + sourceSets["main"].output
    mainClass = "LightMapCheck"
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}
tasks.check { dependsOn(lightCheck) }
//No JUnit, lightCheck is the test
tasks.test { enabled = false }
