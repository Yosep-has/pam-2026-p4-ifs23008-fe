package org.delcom.pam_p4_ifs23008.network.plants.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23008.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePig
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePigAdd
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePigs

interface IPigRepository {
    // Ambil semua data babi
    suspend fun getAllPigs(
        search: String? = null
    ): ResponseMessage<ResponsePigs?>

    // Tambah data babi
    suspend fun postPig(
        nama: RequestBody,
        asalPerkembangan: RequestBody,
        ciriCiri: RequestBody,
        keunggulan: RequestBody,
        file: MultipartBody.Part
    ): ResponseMessage<ResponsePigAdd?>

    // Ambil data babi berdasarkan ID
    suspend fun getPigById(
        pigId: String
    ): ResponseMessage<ResponsePig?>

    // Ubah data babi
    suspend fun putPig(
        pigId: String,
        nama: RequestBody,
        asalPerkembangan: RequestBody,
        ciriCiri: RequestBody,
        keunggulan: RequestBody,
        file: MultipartBody.Part? = null
    ): ResponseMessage<String?>

    // Hapus data babi
    suspend fun deletePig(
        pigId: String
    ): ResponseMessage<String?>
}
