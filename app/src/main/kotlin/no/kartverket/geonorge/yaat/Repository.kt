package no.kartverket.geonorge.yaat

import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface Repository {
    fun policies(): List<Policy>

    fun data(): List<Data>

    fun metadata(id: Uuid): Metadata?
}

@OptIn(ExperimentalUuidApi::class)
class ExposedRepository(
    private val db: Database,
) : Repository {
    override fun policies(): List<Policy> = transaction(db) { Policies.selectAll().map { it.toPolicy() } }

    override fun data(): List<Data> =
        transaction(db) {
            val rows = DataEntries.selectAll().toList()
            val orgs = organisationsFor(rows.map { it[DataEntries.id] })
            rows.map { it.toData(orgs) }
        }

    override fun metadata(id: Uuid): Metadata? =
        transaction(db) {
            MetadataEntries
                .selectAll()
                .where { MetadataEntries.id eq id }
                .singleOrNull()
                ?.let { Metadata(it[MetadataEntries.id].toString(), protectionRulesFor(id)) }
        }

    private fun protectionRulesFor(metadataId: Uuid): List<ProtectionRule> =
        ProtectionRules
            .join(Policies, JoinType.INNER, ProtectionRules.policyId, Policies.id)
            .selectAll()
            .where { ProtectionRules.metadataId eq metadataId }
            .map {
                ProtectionRule(
                    id = it[ProtectionRules.id].toString(),
                    policy = it.toPolicy(),
                    dataId = it[ProtectionRules.dataId]?.toString(),
                )
            }

    private fun organisationsFor(dataIds: List<Uuid>): Map<Uuid, List<String>> =
        if (dataIds.isEmpty()) {
            emptyMap()
        } else {
            DataOrganisations
                .join(Organisations, JoinType.INNER, DataOrganisations.organisationId, Organisations.id)
                .selectAll()
                .where { DataOrganisations.dataId inList dataIds }
                .orderBy(Organisations.orgnumber)
                .groupBy({ it[DataOrganisations.dataId] }, { it[Organisations.orgnumber] })
        }

    private fun ResultRow.toPolicy() = Policy(this[Policies.id].toString(), this[Policies.name])

    private fun ResultRow.toData(orgs: Map<Uuid, List<String>>) =
        Data(this[DataEntries.id].toString(), this[DataEntries.name], orgs[this[DataEntries.id]].orEmpty())
}
