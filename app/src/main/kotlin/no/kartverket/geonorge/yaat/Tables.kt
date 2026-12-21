package no.kartverket.geonorge.yaat

import org.jetbrains.exposed.v1.core.Table

object Policies : Table("policy") {
    val id = uuid("id")
    val name = text("name")
    override val primaryKey = PrimaryKey(id)
}

object DataEntries : Table("data") {
    val id = uuid("id")
    val name = text("name")
    override val primaryKey = PrimaryKey(id)
}

object MetadataEntries : Table("metadata") {
    val id = uuid("id")
    override val primaryKey = PrimaryKey(id)
}

object ProtectionRules : Table("protection_rule") {
    val id = uuid("id")
    val policyId = uuid("policy_id").references(Policies.id)
    val dataId = uuid("data_id").references(DataEntries.id).nullable()
    val metadataId = uuid("metadata_id").references(MetadataEntries.id)
    override val primaryKey = PrimaryKey(id)
}

object Organisations : Table("organisation") {
    val id = uuid("id")
    val orgnumber = text("orgnumber")
    override val primaryKey = PrimaryKey(id)
}

object DataOrganisations : Table("data_organisation") {
    val dataId = uuid("data_id").references(DataEntries.id)
    val organisationId = uuid("organisation_id").references(Organisations.id)
    override val primaryKey = PrimaryKey(dataId, organisationId)
}
