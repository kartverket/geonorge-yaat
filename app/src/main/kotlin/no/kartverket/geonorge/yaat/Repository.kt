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
class Repository(
    private val db: Database,
) {
    fun policies(): List<Policy> = transaction(db) { Policies.selectAll().map { it.toPolicy() } }

    fun policy(id: Uuid): Policy? =
        transaction(db) {
            Policies
                .selectAll()
                .where { Policies.id eq id }
                .singleOrNull()
                ?.toPolicy()
        }

    fun data(): List<Data> =
        transaction(db) {
            val rows = DataEntries.selectAll().toList()
            val orgs = organisationsFor(rows.map { it[DataEntries.id] })
            rows.map { it.toData(orgs) }
        }

    fun data(id: Uuid): Data? =
        transaction(db) {
            DataEntries
                .selectAll()
                .where { DataEntries.id eq id }
                .singleOrNull()
                ?.toData(organisationsFor(listOf(id)))
        }

    fun metadata(): List<Metadata> = transaction(db) { MetadataEntries.selectAll().map { it.toMetadata() } }

    fun metadata(id: Uuid): Metadata? =
        transaction(db) {
            MetadataEntries
                .selectAll()
                .where { MetadataEntries.id eq id }
                .singleOrNull()
                ?.toMetadata()
        }

    fun protectionRules(): List<ProtectionRule> = transaction(db) { rulesFrom(rulesQuery().toList()) }

    fun protectionRule(id: Uuid): ProtectionRule? =
        transaction(db) { rulesFrom(rulesQuery().where { ProtectionRules.id eq id }.toList()).singleOrNull() }

    private fun rulesFrom(rows: List<ResultRow>): List<ProtectionRule> {
        val orgs = organisationsFor(rows.mapNotNull { it[ProtectionRules.dataId] })
        return rows.map { it.toRule(orgs) }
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

    private fun rulesQuery() =
        ProtectionRules
            .join(Policies, JoinType.INNER, ProtectionRules.policyId, Policies.id)
            .join(DataEntries, JoinType.LEFT, ProtectionRules.dataId, DataEntries.id)
            .join(MetadataEntries, JoinType.INNER, ProtectionRules.metadataId, MetadataEntries.id)
            .selectAll()

    private fun ResultRow.toPolicy() = Policy(this[Policies.id].toString(), this[Policies.name])

    private fun ResultRow.toData(orgs: Map<Uuid, List<String>>) =
        Data(this[DataEntries.id].toString(), this[DataEntries.name], orgs[this[DataEntries.id]].orEmpty())

    private fun ResultRow.toMetadata() = Metadata(this[MetadataEntries.id].toString())

    private fun ResultRow.toRule(orgs: Map<Uuid, List<String>>) =
        ProtectionRule(
            id = this[ProtectionRules.id].toString(),
            policy = toPolicy(),
            data = this[ProtectionRules.dataId]?.let { toData(orgs) },
            metadata = toMetadata(),
        )
}
