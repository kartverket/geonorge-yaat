package no.kartverket.geonorge.yaat

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class ApiTest {
    private val policyId = "00000000-0000-0000-0000-000000000001"
    private val dataId = "00000000-0000-0000-0000-000000000002"
    private val metadataId = "00000000-0000-0000-0000-000000000003"
    private val ruleWithData = "00000000-0000-0000-0000-000000000004"
    private val ruleWithoutData = "00000000-0000-0000-0000-000000000005"

    private val policy = Policy(policyId, "p")
    private val metadata =
        Metadata(
            metadataId,
            listOf(
                ProtectionRule(ruleWithData, policy, dataId),
                ProtectionRule(ruleWithoutData, policy, null),
            ),
        )

    private val repository =
        object : Repository {
            override fun policies() = listOf(policy)

            override fun data() = listOf(Data(dataId, "d", listOf("111111111", "999999999")))

            override fun metadata(id: Uuid) = metadata.takeIf { it.id == id.toString() }
        }

    private fun api(block: suspend HttpClient.() -> Unit) =
        testApplication {
            application { configureRouting(repository) }
            client.block()
        }

    @Test
    fun listsPoliciesAndDataWithOrganisations() =
        api {
            assertTrue(get("/policies").bodyAsText().contains("\"name\":\"p\""))
            assertTrue(get("/data").bodyAsText().contains("\"organisations\":[\"111111111\",\"999999999\"]"))
        }

    @Test
    fun getsMetadataWithProtectionRules() =
        api {
            val body = get("/metadata/$metadataId").bodyAsText()
            assertTrue(body.contains("\"id\":\"$ruleWithData\""), body)
            assertTrue(body.contains("\"id\":\"$ruleWithoutData\""), body)
            assertTrue(body.contains("\"policy\":{\"id\":\"$policyId\",\"name\":\"p\"}"), body)
            assertTrue(body.contains("\"dataId\":\"$dataId\""), body)
            assertTrue(body.contains("\"dataId\":null"), body)
        }

    @Test
    fun metadataMissingIsNotFoundAndInvalidIsBadRequest() =
        api {
            assertEquals(HttpStatusCode.NotFound, get("/metadata/00000000-0000-0000-0000-0000000000ff").status)
            assertEquals(HttpStatusCode.BadRequest, get("/metadata/not-a-uuid").status)
        }

    @Test
    fun removedRoutesAreNotFound() =
        api {
            listOf(
                "/policies/$policyId",
                "/data/$dataId",
                "/metadata",
                "/protection-rules",
                "/protection-rules/$ruleWithData",
            ).forEach { assertEquals(HttpStatusCode.NotFound, get(it).status, it) }
        }

    @Test
    fun swaggerUiAndSpecAreServed() =
        api {
            assertEquals(HttpStatusCode.OK, get("/swagger").status)
            assertEquals(HttpStatusCode.OK, get("/swagger/index.html").status)
            val spec = get("/swagger/documentation.yaml").bodyAsText()
            listOf("\"/policies\"", "\"/data\"", "\"/metadata/{id}\"").forEach { assertTrue(spec.contains(it), spec) }
            assertFalse(spec.contains("protection-rules") || spec.contains("/swagger/"), spec)
        }
}
