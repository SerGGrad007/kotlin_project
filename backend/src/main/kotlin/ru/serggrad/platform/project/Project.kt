package ru.serggrad.platform.project

import kotlinx.serialization.Serializable

@Serializable
data class Project(
    val id: String,
    val name: String,
    val createdAt: String,
)

@Serializable
data class CreateProjectRequest(val name: String)

@Serializable
data class ApiError(val code: String, val message: String)
