package ru.serggrad.platform.database

import java.sql.Connection
import java.sql.DriverManager
import java.util.Properties

// A regular class intentionally avoids a generated toString() containing the password.
class DatabaseConfig(
    private val url: String,
    private val user: String,
    private val password: String,
) {
    fun openConnection(): Connection {
        val properties = Properties().apply {
            setProperty("user", user)
            setProperty("password", password)
            setProperty("connectTimeout", "5")
            setProperty("socketTimeout", "15")
        }
        return DriverManager.getConnection(url, properties)
    }

    companion object {
        fun fromEnvironment(): DatabaseConfig {
            val password = System.getenv("DATABASE_PASSWORD")
            require(!password.isNullOrBlank()) {
                "Set DATABASE_PASSWORD before starting the backend or databaseTest"
            }
            return DatabaseConfig(
                url = System.getenv("DATABASE_URL") ?: "jdbc:postgresql://localhost:5432/platform",
                user = System.getenv("DATABASE_USER") ?: "platform",
                password = password,
            )
        }
    }
}
