package ru.serggrad.platform.publishing

import kotlinx.serialization.Serializable

@Serializable
data class Deployment(
    val id: String,
    val projectId: String,
    val createdAt: String,
    val fileCount: Int,
    val totalBytes: Long,
)

@Serializable
data class Publication(val deployment: Deployment, val url: String)

interface DeploymentRepository {
    suspend fun publish(deployment: Deployment)
    suspend fun active(projectId: String): Deployment?
}
