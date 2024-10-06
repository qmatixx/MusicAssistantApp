package com.example.musicassistant.utils

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

object EnvConfig {

    lateinit var clientId: String
    lateinit var redirectUri: String

    // Initialize the config
    fun init(context: Context) {
        val envMap = loadEnvFile(context)

        // Assign the values from the map
        clientId = envMap["CLIENT_ID"] ?: error("CLIENT_ID not found in env file")
        redirectUri = envMap["REDIRECT_URI"] ?: error("REDIRECT_URI not found in env file")
    }

    // Load the env file and return a map of key-value pairs
    private fun loadEnvFile(context: Context): Map<String, String> {
        val envMap = mutableMapOf<String, String>()
        val assetManager = context.assets
        val inputStream = assetManager.open("env") // Read the 'env' file from assets

        BufferedReader(InputStreamReader(inputStream)).use { reader ->
            reader.lineSequence().forEach { line ->
                val parts = line.split("=")
                if (parts.size == 2) {
                    envMap[parts[0].trim()] = parts[1].trim()  // Add key-value pair to the map
                }
            }
        }
        return envMap
    }
}