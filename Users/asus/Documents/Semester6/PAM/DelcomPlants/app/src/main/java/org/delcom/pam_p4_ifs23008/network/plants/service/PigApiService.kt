package org.delcom.pam_p4_ifs23008.network.plants.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23008.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePig
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePigAdd
import org.delcom.pam_p4_ifs23008.network.plants.data.ResponsePigs
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface PigApiService {
    // Ambil semua data babi
    @GET("pigs")
    suspend fun getAllPigs(
        @Query("search") search: String? = null
    ): ResponseMessage<ResponsePigs?>

    // Tambah data babi
    @Multipart
    @POST("/pigs")
    suspend fun postPig(
        @Part("nama") nama: RequestBody,
        @Part("asalPerkembangan") asalPerkembangan: RequestBody,
        @Part("ciriCiri") ciriCiri: RequestBody,
        @Part("keunggulan") keunggulan: RequestBody,
        @Part file: MultipartBody.Part
    ): ResponseMessage<ResponsePigAdd?>

    // Ambil data babi berdasarkan ID
    @GET("pigs/{pigId}")
    suspend fun getPigById(
        @Path("pigId") pigId: String
    ): ResponseMessage<ResponsePig?>

    // Ubah data babi
    @Multipart
    @PUT("/pigs/{pigId}")
    suspend fun putPig(
        @Path("pigId") pigId: String,
        @Part("nama") nama: RequestBody,
        @Part("asalPerkembangan") asalPerkembangan: RequestBody,
        @Part("ciriCiri") ciriCiri: RequestBody,
        @Part("keunggulan") keunggulan: RequestBody,
        @Part file: MultipartBody.Part? = null
    ): ResponseMessage<String?>

    // Hapus data babi
    @DELETE("pigs/{pigId}")
    suspend fun deletePig(
        @Path("pigId") pigId: String
    ): ResponseMessage<String?>
}
