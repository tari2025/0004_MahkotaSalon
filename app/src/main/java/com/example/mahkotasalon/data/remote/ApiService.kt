package com.example.mahkotasalon.remote

import com.example.mahkotasalon.data.user.*
import com.example.mahkotasalon.data.layanan.Layanan
import com.example.mahkotasalon.data.jadwal.Jadwal
import com.example.mahkotasalon.data.keranjang.*
import com.example.mahkotasalon.data.pemesanan.*

import retrofit2.Response
import retrofit2.http.*

data class MessageResponse(
    val message: String = ""
)

interface ApiService {

    // =========================
    // AUTH
    // =========================

    @POST("api/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("api/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("api/refresh")
    suspend fun refresh(
        @Body request: RefreshRequest
    ): Response<AuthResponse>

    @POST("api/logout")
    suspend fun logout(
        @Body request: RefreshRequest
    ): Response<MessageResponse>


    // =========================
    // LAYANAN
    // =========================

    @GET("api/layanan")
    suspend fun getLayanan(
        @Query("search") search: String? = null
    ): Response<List<Layanan>>

    @GET("api/layanan/{id}")
    suspend fun getDetailLayanan(
        @Path("id") id: String
    ): Response<Layanan>


    // =========================
    // JADWAL
    // =========================

    @GET("api/jadwal")
    suspend fun getJadwal(
        @Query("tanggal") tanggal: String? = null
    ): Response<List<Jadwal>>

    @GET("api/jadwal/{id}")
    suspend fun getDetailJadwal(
        @Path("id") id: String
    ): Response<Jadwal>


    // =========================
    // KERANJANG
    // =========================

    @GET("api/keranjang")
    suspend fun getKeranjang():
            Response<KeranjangResponse>

    @POST("api/keranjang")
    suspend fun tambahKeranjang(
        @Body request: TambahKeranjangRequest
    ): Response<MessageResponse>

    @DELETE("api/keranjang/{id}")
    suspend fun hapusKeranjang(
        @Path("id") id: String
    ): Response<MessageResponse>

    @DELETE("api/keranjang")
    suspend fun kosongkanKeranjang():
            Response<MessageResponse>


    // =========================
    // PEMESANAN
    // =========================

    @POST("api/pemesanan")
    suspend fun buatPemesanan(
        @Body request: PemesananRequest
    ): Response<PemesananResponse>

    @GET("api/pemesanan/kode/{kode}")
    suspend fun getDetailPemesanan(
        @Path("kode") kode: String
    ): Response<Pemesanan>

    // EDIT PEMESANAN
    @PUT("api/pemesanan/{id}")
    suspend fun editPemesanan(
        @Path("id") id: String,
        @Body request: EditPemesananRequest
    ): Response<MessageResponse>

    // BATAL PEMESANAN
    @PATCH("api/pemesanan/{id}/batal")
    suspend fun batalkanPemesanan(
        @Path("id") id: String
    ): Response<MessageResponse>


    // =========================
    // STATUS PEMESANAN
    // =========================

    @GET("api/status/{kode}")
    suspend fun getStatusPesanan(
        @Path("kode") kode: String
    ): Response<Pemesanan>


    // =========================
    // RIWAYAT PEMESANAN
    // =========================

    @GET("api/riwayat")
    suspend fun getRiwayat():
            Response<List<Pemesanan>>
}