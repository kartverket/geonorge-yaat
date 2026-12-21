package no.kartverket.geonorge.yaat

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.testcontainers.postgresql.PostgreSQLContainer
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApiTest {
    private val policyId = "00000000-0000-0000-0000-000000000001"
    private val dataId = "00000000-0000-0000-0000-000000000002"
    private val metadataId = "00000000-0000-0000-0000-000000000003"
    private val ruleWithData = "00000000-0000-0000-0000-000000000004"
    private val ruleWithoutData = "00000000-0000-0000-0000-000000000005"

    companion object {
        private val postgres = PostgreSQLContainer("postgres:17-alpine").apply { start() }
        private val repository =
            Repository(connectDatabase(DatabaseConfig(postgres.jdbcUrl, postgres.username, postgres.password))).also {
                DriverManager.getConnection(postgres.jdbcUrl, postgres.username, postgres.password).use { c ->
                    c.createStatement().execute(
                        """
                        INSERT INTO policy VALUES ('00000000-0000-0000-0000-000000000001', 'p');
                        INSERT INTO data VALUES ('00000000-0000-0000-0000-000000000002', 'd');
                        INSERT INTO organisation (id, orgnumber) VALUES
                          ('00000000-0000-0000-0000-0000000000a1', '999999999'),
                          ('00000000-0000-0000-0000-0000000000a2', '111111111');
                        INSERT INTO organisation (orgnumber) VALUES ('222222222');
                        INSERT INTO data_organisation VALUES
                          ('00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-0000000000a1'),
                          ('00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-0000000000a2');
                        INSERT INTO metadata VALUES ('00000000-0000-0000-0000-000000000003');
                        INSERT INTO protection_rule VALUES
                          ('00000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000001',
                           '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000003'),
                          ('00000000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000001',
                           NULL, '00000000-0000-0000-0000-000000000003');
                        """.trimIndent(),
                    )
                }
            }
    }

    private fun api(block: suspend io.ktor.client.HttpClient.() -> Unit) =
        testApplication {
            application { configureRouting(repository) }
            client.block()
        }

    @Test
    fun listsAndGetsResources() =
        api {
            assertTrue(get("/policies").bodyAsText().contains("\"name\":\"p\""))
            assertTrue(get("/policies/$policyId").bodyAsText().contains(policyId))
            assertTrue(get("/data/$dataId").bodyAsText().contains("\"organisations\":[\"111111111\",\"999999999\"]"))
            assertTrue(get("/data").bodyAsText().contains("\"organisations\":[\"111111111\",\"999999999\"]"))
            assertTrue(get("/metadata").bodyAsText().contains(metadataId))
        }

    @Test
    fun protectionRuleEmbedsRelationsAndAllowsMissingData() =
        api {
            val withData = get("/protection-rules/$ruleWithData").bodyAsText()
            assertTrue(withData.contains("\"data\":{\"id\":\"$dataId\""), withData)
            assertTrue(withData.contains("\"organisations\":[\"111111111\",\"999999999\"]"), withData)
            val without = get("/protection-rules/$ruleWithoutData").bodyAsText()
            assertTrue(without.contains("\"data\":null"), without)
            assertTrue(get("/protection-rules").bodyAsText().contains(ruleWithoutData))
        }

    @Test
    fun missingIsNotFoundAndInvalidIsBadRequest() =
        api {
            assertEquals(HttpStatusCode.NotFound, get("/policies/00000000-0000-0000-0000-0000000000ff").status)
            assertEquals(HttpStatusCode.BadRequest, get("/policies/not-a-uuid").status)
        }

    @Test
    fun swaggerUiAndSpecAreServed() =
        api {
            assertEquals(HttpStatusCode.OK, get("/swagger").status)
            assertEquals(HttpStatusCode.OK, get("/swagger/index.html").status)
            val spec = get("/swagger/documentation.yaml").bodyAsText()
            assertTrue(spec.contains("/protection-rules/{id}"), spec)
        }
}
