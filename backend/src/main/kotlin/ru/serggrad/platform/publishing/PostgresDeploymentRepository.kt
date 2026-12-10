package ru.serggrad.platform.publishing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.time.OffsetDateTime
import java.util.UUID

class PostgresDeploymentRepository(
    private val connectionFactory: () -> Connection,
) : DeploymentRepository {
    fun initialize() {
        val sql = checkNotNull(javaClass.getResource("/db/002-create-deployments.sql")).readText()
        connectionFactory().use { connection ->
            connection.autoCommit = false
            try {
                connection.createStatement().use { it.execute(sql) }
                connection.commit()
            } catch (failure: Exception) {
                connection.rollback()
                throw failure
            }
        }
    }

    override suspend fun publish(deployment: Deployment): Unit = withContext(Dispatchers.IO) {
        connectionFactory().use { connection ->
            connection.autoCommit = false
            try {
                // Serialize publications of the same project; different projects stay independent.
                connection.prepareStatement("SELECT id FROM projects WHERE id = ? FOR UPDATE").use {
                    it.setObject(1, UUID.fromString(deployment.projectId))
                    it.executeQuery().use { rows -> check(rows.next()) { "Project no longer exists" } }
                }
                connection.prepareStatement(
                    "INSERT INTO deployments (id, project_id, created_at, file_count, total_bytes) VALUES (?, ?, ?, ?, ?)"
                ).use {
                    it.setObject(1, UUID.fromString(deployment.id))
                    it.setObject(2, UUID.fromString(deployment.projectId))
                    it.setObject(3, OffsetDateTime.parse(deployment.createdAt))
                    it.setInt(4, deployment.fileCount)
                    it.setLong(5, deployment.totalBytes)
                    it.executeUpdate()
                }
                connection.prepareStatement(
                    "INSERT INTO project_publications (project_id, deployment_id) VALUES (?, ?) " +
                        "ON CONFLICT (project_id) DO UPDATE SET deployment_id = EXCLUDED.deployment_id"
                ).use {
                    it.setObject(1, UUID.fromString(deployment.projectId))
                    it.setObject(2, UUID.fromString(deployment.id))
                    it.executeUpdate()
                }
                connection.commit()
            } catch (failure: Exception) {
                connection.rollback()
                throw failure
            }
        }
    }

    override suspend fun active(projectId: String): Deployment? = withContext(Dispatchers.IO) {
        connectionFactory().use { connection ->
            connection.prepareStatement(
                "SELECT d.* FROM deployments d JOIN project_publications p " +
                    "ON p.project_id = d.project_id AND p.deployment_id = d.id WHERE p.project_id = ?"
            ).use {
                it.setObject(1, UUID.fromString(projectId))
                it.executeQuery().use { rows ->
                    if (!rows.next()) null else Deployment(
                        id = rows.getObject("id", UUID::class.java).toString(),
                        projectId = rows.getObject("project_id", UUID::class.java).toString(),
                        createdAt = rows.getObject("created_at", OffsetDateTime::class.java).toInstant().toString(),
                        fileCount = rows.getInt("file_count"),
                        totalBytes = rows.getLong("total_bytes"),
                    )
                }
            }
        }
    }
}
