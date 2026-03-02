package org.delcom.pam_p4_ifs23008.network.plants.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23008.helper.SuspendHelper
import org.delcom.pam_p4_ifs23008.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePig
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePigAdd
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePigs

class PigRepository(private val pigApiService: PigApiService) : IPigRepository {

    override suspend fun getAllPigs(search: String?): ResponseMessage<ResponsePigs?> {
        return SuspendHelper.safeApiCall {
            pigApiService.getAllPigs(search)
        }
    }

    override suspend fun postPig(
        nama: RequestBody,
        asalPerkembangan: RequestBody,
        ciriCiri: RequestBody,
        keunggulan: RequestBody,
        file: MultipartBody.Part
    ): ResponseMessage<ResponsePigAdd?> {
        return SuspendHelper.safeApiCall {
            pigApiService.postPig(
                nama = nama,
                asalPerkembangan = asalPerkembangan,
                ciriCiri = ciriCiri,
                keunggulan = keunggulan,
                file = file
            )
        }
    }

    override suspend fun getPigById(pigId: String): ResponseMessage<ResponsePig?> {
        return SuspendHelper.safeApiCall {
            pigApiService.getPigById(pigId)
        }
    }

    override suspend fun putPig(
        pigId: String,
        nama: RequestBody,
        asalPerkembangan: RequestBody,
        ciriCiri: RequestBody,
        keunggulan: RequestBody,
        file: MultipartBody.Part?
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            pigApiService.putPig(
                pigId = pigId,
                nama = nama,
                asalPerkembangan = asalPerkembangan,
                ciriCiri = ciriCiri,
                keunggulan = keunggulan,
                file = file
            )
        }
    }

    override suspend fun deletePig(pigId: String): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            pigApiService.deletePig(pigId)
        }
    }
}
