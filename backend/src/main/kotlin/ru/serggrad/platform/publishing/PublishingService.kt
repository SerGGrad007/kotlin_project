package ru.serggrad.platform.publishing

import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.withContext
import ru.serggrad.platform.project.ProjectRepository

class PublishingService(
    private val projects: ProjectRepository,
    val deployments: DeploymentRepository,
    val storage: SiteStorage,
    private val siteBaseUrl: String,
) {
    private val uploads = Semaphore(2)

    suspend fun publish(projectId: String, content: ByteReadChannel): Publication {
        if (projects.findById(projectId) == null) {
            throw PublishingException(404, "PROJECT_NOT_FOUND", "Project not found")
        }
        if (!uploads.tryAcquire()) throw PublishingException(429, "UPLOAD_BUSY", "Try again after another upload finishes")
        try {
            val deployment = withContext(Dispatchers.IO) {
                content.toInputStream().use { storage.importZip(projectId, it) }
            }
            // Keep the final directory even if commit acknowledgement is lost. Removing it
            // could break a publication whose transaction actually committed on PostgreSQL.
            deployments.publish(deployment)
            return publication(deployment)
        } finally {
            uploads.release()
        }
    }

    suspend fun current(projectId: String): Publication? = deployments.active(projectId)?.let(::publication)

    private fun publication(deployment: Deployment) = Publication(
        deployment, "${siteBaseUrl.trimEnd('/')}/sites/${deployment.projectId}/",
    )
}
