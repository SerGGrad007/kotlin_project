package ru.serggrad.platform.project

interface ProjectRepository {
    suspend fun create(name: String): Project
    suspend fun findAll(): List<Project>
    suspend fun findById(id: String): Project?
}
