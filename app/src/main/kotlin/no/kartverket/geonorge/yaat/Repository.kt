package no.kartverket.geonorge.yaat

import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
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

    fun data(): List<Data> = transaction(db) { DataEntries.selectAll().map { it.toData() } }

    fun data(id: Uuid): Data? =
        transaction(db) {
            DataEntries
                .selectAll()
                .where { DataEntries.id eq id }
                .singleOrNull()
                ?.toData()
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

    fun protectionRules(): List<ProtectionRule> = transaction(db) { rulesQuery().map { it.toRule() } }

    fun protectionRule(id: Uuid): ProtectionRule? =
        transaction(db) { rulesQuery().where { ProtectionRules.id eq id }.singleOrNull()?.toRule() }

    private fun rulesQuery() =
        ProtectionRules
            .join(Policies, JoinType.INNER, ProtectionRules.policyId, Policies.id)
            .join(DataEntries, JoinType.LEFT, ProtectionRules.dataId, DataEntries.id)
            .join(MetadataEntries, JoinType.INNER, ProtectionRules.metadataId, MetadataEntries.id)
            .selectAll()

    private fun ResultRow.toPolicy() = Policy(this[Policies.id].toString(), this[Policies.name])

    private fun ResultRow.toData() = Data(this[DataEntries.id].toString(), this[DataEntries.name])

    private fun ResultRow.toMetadata() = Metadata(this[MetadataEntries.id].toString())

    private fun ResultRow.toRule() =
        ProtectionRule(
            id = this[ProtectionRules.id].toString(),
            policy = toPolicy(),
            data = this[ProtectionRules.dataId]?.let { toData() },
            metadata = toMetadata(),
        )
}
