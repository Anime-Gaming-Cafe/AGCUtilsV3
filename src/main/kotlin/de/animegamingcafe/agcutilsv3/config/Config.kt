package de.animegamingcafe.agcutilsv3.config

import com.google.gson.Gson
import de.animegamingcafe.agcutilsv3.utils.mergeJson
import io.github.freya022.botcommands.api.core.service.annotations.BService
import io.github.oshai.kotlinlogging.KotlinLogging
import java.nio.file.Path
import kotlin.io.path.*
import kotlin.system.exitProcess

data class DatabaseConfig(
    val serverName: String,
    val port: Int,
    val name: String,
    val user: String,
    val password: String,
) {
    val url: String
        get() = "jdbc:postgresql://$serverName:$port/$name"
}

data class Config(
    val token: String,
    val ownerIds: List<Long>,
    val prefixes: List<String>,
    val testGuildIds: List<Long>,
    val databaseConfig: DatabaseConfig,
) {
    companion object {
        private val logger = KotlinLogging.logger { }

        private val configFilePath: Path = Environment.folder.resolve("config.json") ?: run {
            logger.error { "Configuration folder not found at ${Environment.folder.absolutePathString()}" }
            exitProcess(1)
        }

        private fun provision() {
            if (configFilePath.exists()) {
                logger.info { "Configuration file already exists at ${configFilePath.absolutePathString()}. No need to provision." }
                return
            }

            logger.info { "Provisioning configuration file to ${configFilePath.absolutePathString()}" }

            Environment.folder.createDirectories()

            val configResource = Config::class.java.classLoader.getResourceAsStream("config.json")
            if (configResource == null) {
                logger.error { "Could not find config.json in resources! Make sure it exists in src/main/resources." }
                exitProcess(1)
            } else {
                configFilePath.writeBytes(configResource.readAllBytes())
                logger.warn { "Config file successfully provisioned to ${configFilePath.absolutePathString()}. Please fill out the configuration file." }
            }
        }


        private fun checkEquality() {
            val configResource = Config::class.java.classLoader.getResourceAsStream("config.json")
            if (configResource == null) {
                logger.error { "Could not find config.json in resources! Make sure it exists in src/main/resources." }
                exitProcess(1)
            }

            val configResourceText = configResource.readAllBytes().decodeToString()
            val configText = configFilePath.readText()

            if (configResourceText == configText) {
                logger.error { "Configuration file at ${configFilePath.absolutePathString()} is not filled out. Please fill out the configuration file." }
                exitProcess(1)
            }
        }

        private fun updateJson() {
            val configResource = Config::class.java.classLoader.getResourceAsStream("config.json")
            if (configResource == null) {
                logger.error { "Could not find config.json in resources! Make sure it exists in src/main/resources." }
                exitProcess(1)
            }

            val gson = Gson()

            val configResourceJson: MutableMap<String, Any> = gson.fromJson(
                configResource.readAllBytes().decodeToString(), MutableMap::class.java
            ) as MutableMap<String, Any>

            val configFileJson: MutableMap<String, Any> = if (configFilePath.exists()) {
                gson.fromJson(configFilePath.readText(), MutableMap::class.java) as MutableMap<String, Any>
            } else {
                mutableMapOf()
            }

            mergeJson(configFileJson, configResourceJson)

            configFilePath.writeText(gson.toJson(configFileJson))

            logger.info { "Configuration updated with missing fields." }
        }
        @get:BService
        val instance: Config by lazy {
            logger.info { "Loading configuration at ${configFilePath.absolutePathString()}" }
            if (configFilePath.notExists()) {
                logger.error { "Configuration file not found at ${configFilePath.absolutePathString()}" }
                provision()
                checkEquality()
                exitProcess(271)
            }
            checkEquality()
            updateJson()

            return@lazy Gson().fromJson(configFilePath.readText(), Config::class.java)
        }
    }
}