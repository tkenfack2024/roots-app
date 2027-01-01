package com.roots.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.POST

@Serializable
data class AuthRequest(val userId: String, val pin: String)

@Serializable
data class AuthResponse(
    val ok: Boolean = false,
    val token: String? = null,
    val memberId: String? = null,
    val userId: String? = null,
    val displayName: String? = null,
    val role: String? = null,
    val status: String? = null,
    val error: String? = null
)

@Serializable
data class BalanceDto(
    val contributed_cents: Long = 0,
    val debited_cents: Long = 0,
    val balance_cents: Long = 0
)

@Serializable
data class ConformityItem(
    val code: String = "",
    val label: String = "",
    val ok: Boolean = false,
    val value: JsonElement? = null
)

@Serializable
data class ConformityDto(
    val conforme: Boolean = false,
    val items: List<ConformityItem> = emptyList()
)

@Serializable
data class MeResponse(
    val ok: Boolean = false,
    val userId: String? = null,
    val displayName: String? = null,
    val role: String? = null,
    val status: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val birthDate: String? = null,
    val country: String? = null,
    val city: String? = null,
    val address: String? = null,
    val cameroonLink: String? = null,
    val isVisitor: Boolean? = null,
    val idDocPath: String? = null,
    val agreementSignedAt: String? = null,
    val rpngMatricule: String? = null,
    val createdAt: String? = null,
    val balance: BalanceDto? = null,
    val conformity: ConformityDto? = null,
    val association: AssociationDto? = null,
    val error: String? = null
)

interface RootsApi {
    @GET("v1/roots/deaths/{id}/notice")
    suspend fun deathNotice(@Header("Authorization") bearer: String, @Path("id") id: String): DeathNoticeResponse

    @POST("v1/roots/deaths/{id}/notice")
    suspend fun uploadDeathNotice(@Header("Authorization") bearer: String, @Path("id") id: String, @Body body: DeathNoticeUpload): OkResponse

    @GET("v1/roots/version")
    suspend fun appVersion(): AppVersionResponse

    @POST("v1/roots/auth")
    suspend fun auth(@Body body: AuthRequest): AuthResponse

    @GET("v1/roots/me")
    suspend fun me(@Header("Authorization") bearer: String): MeResponse

    @GET("v1/roots/deaths")
    suspend fun deaths(@Header("Authorization") bearer: String): DeathsResponse

    @GET("v1/roots/me/ledger")
    suspend fun ledger(@Header("Authorization") bearer: String): LedgerResponse

    @GET("v1/roots/members")
    suspend fun members(@Header("Authorization") bearer: String): MembersResponse

    @POST("v1/roots/members")
    suspend fun createMember(@Header("Authorization") bearer: String, @Body body: NewMemberRequest): NewMemberResponse

    @POST("v1/roots/contributions")
    suspend fun addContribution(@Header("Authorization") bearer: String, @Body body: ContributionRequest): ContributionResponse

    @POST("v1/roots/deaths")
    suspend fun createDeath(@Header("Authorization") bearer: String, @Body body: NewDeathRequest): NewDeathResponse

    @POST("v1/roots/deaths/{id}/validate")
    suspend fun validateDeath(@Header("Authorization") bearer: String, @Path("id") id: String): ValidateDeathResponse

    @POST("v1/roots/members/{id}/matricule")
    suspend fun setMatricule(@Header("Authorization") bearer: String, @Path("id") id: String, @Body body: MatriculeRequest): OkResponse

    @POST("v1/roots/me")
    suspend fun updateMe(@Header("Authorization") bearer: String, @Body body: UpdateMeRequest): OkResponse

    @POST("v1/roots/me/pin")
    suspend fun changePin(@Header("Authorization") bearer: String, @Body body: ChangePinRequest): OkResponse

    @GET("v1/roots/summary")
    suspend fun summary(@Header("Authorization") bearer: String, @Query("month") month: String): SummaryResponse

    @POST("v1/roots/settings")
    suspend fun setSettings(@Header("Authorization") bearer: String, @Body body: SettingsRequest): OkResponse

    @GET("v1/roots/members/{id}/ledger")
    suspend fun memberLedger(@Header("Authorization") bearer: String, @Path("id") id: String): LedgerResponse
}

@Serializable
data class AssociationDto(val nom: String = "", val identifiant: String = "", val matricule: String = "", val statut: String = "", val role: String? = null)

@Serializable
data class AppVersionResponse(
    val ok: Boolean = false,
    val versionCode: Int = 0,
    val versionName: String = "",
    val apkUrl: String = "",
    val error: String? = null
)

@Serializable
data class DeathNoticeResponse(val ok: Boolean = false, val fileName: String = "", val mime: String = "", val dataBase64: String = "", val error: String? = null)

@Serializable
data class DeathNoticeUpload(val fileName: String, val mime: String, val dataBase64: String)
