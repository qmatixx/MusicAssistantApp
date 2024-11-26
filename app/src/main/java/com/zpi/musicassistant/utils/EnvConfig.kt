package com.zpi.musicassistant.utils

import io.github.cdimascio.dotenv.dotenv

object EnvConfig {
    private val dotenv = dotenv {
        directory = "/assets"
        filename = "env" // instead of '.env', use 'env'
    }
    val clientId: String by lazy { dotenv["CLIENT_ID"] ?: "" }
    val redirectUri: String by lazy { dotenv["REDIRECT_URI"] ?: "" }
    val salt: String by lazy { dotenv["SALT"] ?: "" }
}