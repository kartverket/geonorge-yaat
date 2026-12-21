package no.kartverket.geonorge.yaat

import kotlinx.serialization.Serializable

@Serializable
data class Policy(
    val id: String,
    val name: String,
)

@Serializable
data class Data(
    val id: String,
    val name: String,
    val organisations: List<String>,
)

@Serializable
data class Metadata(
    val id: String,
)

@Serializable
data class ProtectionRule(
    val id: String,
    val policy: Policy,
    val data: Data?,
    val metadata: Metadata,
)
