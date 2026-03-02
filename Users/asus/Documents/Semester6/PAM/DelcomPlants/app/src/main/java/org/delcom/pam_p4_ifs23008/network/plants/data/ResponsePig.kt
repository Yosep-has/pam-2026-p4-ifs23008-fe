package org.delcom.pam_p4_ifs23008.network.plants.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponsePigs(
    val pigs: List<ResponsePigData>
)

@Serializable
data class ResponsePig(
    val pig: ResponsePigData
)

@Serializable
data class ResponsePigAdd(
    val pigId: String
)

@Serializable
data class ResponsePigData(
    val id: String,
    val nama: String,
    val asalPerkembangan: String,
    val ciriCiri: String,
    val keunggulan: String,
    val createdAt: String,
    val updatedAt: String
)

