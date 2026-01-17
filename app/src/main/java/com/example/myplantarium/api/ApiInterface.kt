package com.example.myplantarium.api

import android.os.Parcelable
import com.example.myplantarium.model.Tanaman
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiInterface {
    @GET("get_tanaman.php")
    suspend fun getTanaman(): List<Tanaman>

    @GET("search_tanaman.php")
    suspend fun searchTanaman(@Query("nama") query: String): List<Tanaman>

    @POST("login.php")
    suspend fun login(@Body loginRequest: LoginRequest): LoginResponse

    @POST("add_tanaman.php")
    suspend fun addTanaman(@Body tanaman: Tanaman): GenericResponse

    @POST("delete_tanaman.php")
    suspend fun deleteTanaman(@Body deleteRequest: DeleteRequest): GenericResponse

    @GET("get_history.php")
    suspend fun getHistory(@Query("user_id") userId: Int): List<TransactionHistory>

    @POST("checkout.php")
    suspend fun checkout(@Body checkoutRequest: CheckoutRequest): GenericResponse
}

// Data class untuk request dan response API
data class LoginRequest(val username: String, val pass: String)
data class LoginResponse(val status: String, val message: String, val role: String, @SerializedName("user_id") val userId: Int)
data class GenericResponse(val status: String, val message: String)
data class DeleteRequest(@SerializedName("id_tanaman") val idTanaman: Int)

// Data class untuk Riwayat Transaksi
data class TransactionHistory(
    @SerializedName("transaction_code") val transactionCode: String,
    val date: String,
    @SerializedName("total_price") val totalPrice: Double
)

// Data class untuk Checkout
data class CheckoutRequest(
    @SerializedName("user_id") val userId: Int,
    val items: List<CartItem>,
    @SerializedName("recipient_name") val recipientName: String,
    @SerializedName("shipping_address") val shippingAddress: String
)

@Parcelize
data class CartItem(@SerializedName("id_tanaman") val idTanaman: Int, val quantity: Int) : Parcelable
