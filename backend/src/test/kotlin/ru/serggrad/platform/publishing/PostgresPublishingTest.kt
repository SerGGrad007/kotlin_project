package ru.serggrad.platform.publishing

import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.io.TempDir
import ru.serggrad.platform.database.DatabaseConfig
import ru.serggrad.platform.project.PostgresProjectRepository
import java.nio.file.Files
import java.nio.file.Path
import java.sql.SQLException
import java.util.UUID
import kotlin.test.*

@Tag("database")
class PostgresPublishingTest {
    @TempDir lateinit var root: Path

    @Test
    fun `publication survives reopening and failed transaction preserves active version`() = runBlocking {
        val config = DatabaseConfig.fromEnvironment()
        val schemaName = "test_publish_" + UUID.randomUUID().toString().replace("-", "")
        config.openConnection().use { connection ->
            connection.createStatement().use { it.executeUpdate("CREATE SCHEMA $schemaName") }
        }
        try {
            val connect = { config.openConnection().apply { schema = schemaName } }
            val projects = PostgresProjectRepository(connect).also { it.initialize() }
            val repository = PostgresDeploymentRepository(connect).also { it.initialize() }
            val storage = SiteStorage(root)
            val service = PublishingService(projects, repository, storage, "http://localhost:8081")
            val project = projects.create("Persistent site")
            val first = service.publish(project.id, ByteReadChannel(zipBytes("index.html" to "first")))
            val second = service.publish(project.id, ByteReadChannel(zipBytes("index.html" to "second")))
            assertNotEquals(first.deployment.id, second.deployment.id)
            val reopened = PostgresDeploymentRepository(connect).also { it.initialize() }
            assertEquals(second.deployment.id, reopened.active(project.id)?.id)
            assertEquals(second.deployment, reopened.active(project.id))
            assertEquals("second", Files.readString(SiteStorage(root).file(second.deployment.id, "")!!))

            assertFailsWith<SQLException> { reopened.publish(first.deployment) }
            assertEquals(second.deployment.id, reopened.active(project.id)?.id)
            assertFailsWith<PublishingException> {
                service.publish(project.id, ByteReadChannel(zipBytes("index.html" to "bad", "../escape" to "bad")))
            }
            assertEquals(second.deployment.id, reopened.active(project.id)?.id)
            assertEquals("first", Files.readString(storage.file(first.deployment.id, "")!!))
        } finally {
            config.openConnection().use { connection ->
                connection.createStatement().use { it.executeUpdate("DROP SCHEMA $schemaName CASCADE") }
            }
        }
    }
}
