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

@Serializable
data class DeploymentVersion(
    val id: String,
    val projectId: String,
    val createdAt: String,
    val fileCount: Int,
    val totalBytes: Long,
    val isActive: Boolean,
)

@Serializable
data class ActivatePublicationRequest(val deploymentId: String)

internal fun Deployment.version(isActive: Boolean) =
    DeploymentVersion(id, projectId, createdAt, fileCount, totalBytes, isActive)

interface DeploymentRepository {
    suspend fun publish(deployment: Deployment)
    suspend fun active(projectId: String): Deployment?
    suspend fun history(projectId: String): List<DeploymentVersion>
    suspend fun findById(projectId: String, deploymentId: String): Deployment?
    suspend fun activate(projectId: String, deploymentId: String): Deployment?
}
