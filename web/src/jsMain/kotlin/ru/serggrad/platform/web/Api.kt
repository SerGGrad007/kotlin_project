package ru.serggrad.platform.web

import org.w3c.files.File
import org.w3c.xhr.XMLHttpRequest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlin.js.JSON
import kotlin.js.json

class Api {
    suspend fun projects(): List<Project> {
        val data = parse(request("GET", "/api/projects"))
        return (0 until (data.length as Int)).map { project(data[it]) }
    }

    suspend fun create(name: String): Project = project(parse(request(
        "POST", "/api/projects", JSON.stringify(json("name" to name)), "application/json",
    )))

    suspend fun history(projectId: String): List<Version> {
        val data = parse(request("GET", "/api/projects/$projectId/deployments"))
        return (0 until (data.length as Int)).map { index ->
            val value = data[index]
            Version(value.id as String, value.createdAt as String, value.fileCount as Int,
                value.totalBytes as Double, value.isActive as Boolean)
        }
    }

    suspend fun publication(projectId: String): Publication? = try {
        decodePublication(parse(request("GET", "/api/projects/$projectId/publication")))
    } catch (error: ApiException) {
        if (error.status == 404 && error.code == "NOT_PUBLISHED") null else throw error
    }

    suspend fun upload(projectId: String, file: File, progress: (Int) -> Unit): Publication =
        decodePublication(parse(request("POST", "/api/projects/$projectId/deployments", file,
            "application/zip", progress)))

    suspend fun activate(projectId: String, deploymentId: String): Publication = decodePublication(parse(request(
        "PUT", "/api/projects/$projectId/publication",
        JSON.stringify(json("deploymentId" to deploymentId)), "application/json",
    )))

    private fun project(data: dynamic) = Project(data.id as String, data.name as String, data.createdAt as String)

    private fun decodePublication(data: dynamic) : Publication = Publication(data.deployment.id as String, data.url as String)

    private fun parse(text: String): dynamic = try {
        JSON.parse<dynamic>(text)
    } catch (_: Throwable) {
        throw ApiException(0, "INVALID_RESPONSE")
    }

    private suspend fun request(
        method: String,
        path: String,
        body: dynamic = null,
        contentType: String? = null,
        progress: ((Int) -> Unit)? = null,
    ): String = suspendCoroutine { continuation ->
        val xhr = XMLHttpRequest()
        xhr.open(method, path)
        xhr.timeout = 120_000
        xhr.setRequestHeader("Accept", "application/json")
        if (contentType != null) xhr.setRequestHeader("Content-Type", contentType)
        xhr.onload = {
            if (xhr.status.toInt() in 200..299) {
                continuation.resume(xhr.responseText)
            } else {
                val code = try {
                    parse(xhr.responseText).code as? String ?: "HTTP_ERROR"
                } catch (_: Throwable) { "HTTP_ERROR" }
                continuation.resumeWithException(ApiException(xhr.status.toInt(), code))
            }
        }
        xhr.onerror = { continuation.resumeWithException(ApiException(0, "NETWORK_ERROR")) }
        xhr.ontimeout = { continuation.resumeWithException(ApiException(0, "TIMEOUT")) }
        xhr.upload.onprogress = { event ->
            val loaded = event.loaded.toDouble()
            val total = event.total.toDouble()

            if (event.lengthComputable && total > 0.0) {
                progress?.invoke(
                    (loaded * 100.0 / total).toInt().coerceIn(0, 100)
                )
            }
        }
        xhr.send(body)
    }
}
