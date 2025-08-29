plugins {
    id("dev.isxander.modstitch.base") version "0.7.0-unstable"
    id("me.modmuss50.mod-publish-plugin") version "0.8.4"
}

// Source: https://github.com/Octol1ttle/FlightAssistant/blob/dev/build.gradle.kts#L8-L10, LGPL-3.0
fun prop(name: String) : String {
    return findProperty(name)?.toString() ?: throw IllegalArgumentException("Missing property: $name")
}

// Source: https://github.com/Octol1ttle/FlightAssistant/blob/dev/build.gradle.kts#L12-L15, LGPL-3.0
fun optProp(name: String, consumer: (prop: String) -> Unit) {
    (findProperty(name) as? String?)
        ?.let(consumer)
}

val mainBranch = "main"
val gitBranchName = "git rev-parse --abbrev-ref HEAD"
    .run { Runtime.getRuntime().exec(this).inputStream.bufferedReader().readText().trim() }
val minecraft = property("deps.minecraft") as String
val loader: String = name.split("-")[1]
val loaderInitials: String = when (loader) {
    "fabric" -> "FBR"
    "neoforge" -> "NFG"
    "forge" -> "FG"
    "vanilla" -> "VNL"
    else -> throw IllegalArgumentException("Unknown loader: $loader")
}

modstitch {
    minecraftVersion = minecraft

    val j21: Boolean = stonecutter.eval(minecraft, ">=1.20.6")
    javaVersion = if (j21) 21 else 17

    parchment {
        optProp("deps.parchment") { mappingsVersion = it }
    }

    var versionName = "${property("mod.version")}-${loaderInitials}-${minecraft}"
    if (!gitBranchName.equals(mainBranch)) {
        versionName += "-$gitBranchName"
    }
    metadata {
        modId = prop("mod.id")
        modName = prop("mod.name")
        modVersion = versionName
        modGroup = "com.danrus.${prop("mod.id")}"
        modAuthor = "Danrus110_"
        modDescription = "cul description"
        modLicense = "MIT"

        fun MapProperty<String, String>.populate(block: MapProperty<String, String>.() -> Unit) {
            block()
        }

        replacementProperties.populate {
            put("mod_issue_tracker", "https://discord.com/invite/sBpHZUBebQ")
            put("minecraft_versions", property("version.minecraft") as String)
        }
    }

    loom {
        fabricLoaderVersion = "0.17.2"

        configureLoom {
            // Here is common Loom configuration
            runConfigs.all {
                ideConfigGenerated(environment == "client")
                runDir("../../run")
            }
        }
    }

    moddevgradle {
        neoForgeVersion = prop("deps.neoforge")

        defaultRuns(server = false)

        // Here is common MDG configuration
        configureNeoForge {
            runs.all {
                gameDirectory = layout.projectDirectory.dir("../../run")
            }
        }
    }

    mixin {
        addMixinsToModManifest = true

        configs.register(prop("mod.id")) {side = CLIENT}


        // For optional mixins
        //if (stonecutter.eval(minecraft, ">=1.21.4")) configs.register("modid.othermod") {side = CLIENT}
    }
}

// https://stonecutter.kikugie.dev/wiki/config/params
var constraint: String = name.split("-")[1]
stonecutter {
    consts(
        "fabric" to constraint.equals("fabric"),
        "neoforge" to constraint.equals("neoforge"),
        "vanilla" to constraint.equals("vanilla")
    )
}
dependencies {
    modstitch.loom {
        modstitchModApi("com.terraformersmc:modmenu:${property("deps.modmenu")}")
    }
    // modstitchModApi("dev.architectury:architectury-${property("deps.arch")}")
    modstitchModImplementation("dev.isxander:yet-another-config-lib:${property("deps.yacl")}")
}

publishMods {
    val modrinthToken = findProperty("modrinth-token")
    val curseforgeToken = findProperty("curseforge-token")
    val discordWebhookDR = findProperty("discord-webhook")
    val discordWebhookDry = findProperty("discord-webhook-dry")

    dryRun = gitBranchName != mainBranch

    modstitch.onEnable {
        file = modstitch.finalJarTask.flatMap { it.archiveFile }
    }

    changelog = rootProject.file("CHANGELOG.md").readText()
    type = BETA

    val loaders = prop("pub.target.platforms").split(' ')
    loaders.forEach(modLoaders::add)
    displayName = "${prop("mod.name")} ${prop("mod.version")} for ${loader} ${minecraft}"
    version = "${prop("mod.version")}-${loaderInitials}-${minecraft}"

    val targets = prop("pub.target.versions").split(' ')
    val requiresLibs = prop("pub.libs.required").split(' ')
    modrinth {
        projectId = prop("publish.modrinth")
        accessToken = modrinthToken.toString()
        targets.forEach(minecraftVersions::add)
        requiresLibs.forEach{requires(it)}
        optProp("pub.libs.optional") {
            it.split(' ').forEach{optional(it)}
        }
    }

    curseforge {
        projectId = prop("publish.curseforge")
        accessToken = curseforgeToken.toString()
        projectSlug = prop("pub.slug")
        targets.forEach(minecraftVersions::add)
        requiresLibs.forEach{requires(it)}
        optProp("pub.libs.optional") {
            it.split(' ').forEach{optional(it)}
        }
    }

    if (targets.contains("1.21.4") && loaders.contains("fabric")) {
        discord ("DR freak mods anonuncement") {
            webhookUrl = discordWebhookDR.toString()
            dryRunWebhookUrl = discordWebhookDry.toString()

            username  = prop("mod.name")
            avatarUrl = "link to avatar"

            content = changelog.map{ "# " + prop("mod.version") + " version here! \n\n" + rootProject.file("CHANGELOG.md").readText() +"\n\n<@&role id here>" }
        }
    }
}