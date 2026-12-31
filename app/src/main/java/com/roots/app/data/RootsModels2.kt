package com.roots.app.data

import kotlinx.serialization.Serializable

@Serializable
data class MemberDto(
    val id: String = "",
    val user_id: String = "",
    val first_name: String = "",
    val last_name: String = "",
    val phone: String = "",
    val email: String? = null,
    val status: String = "",
    val role: String = "",
    val rpng_matricule: String? = null,
    val created_at: String? = null
)

@Serializable
data class MembersResponse(val ok: Boolean = false, val members: List<MemberDto> = emptyList(), val error: String? = null)

@Serializable
data class NewMemberRequest(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val birthDate: String,
    val country: String? = null,
    val city: String? = null,
    val address: String? = null,
    val cameroonLink: String? = null,
    val isVisitor: Boolean = false
)

@Serializable
data class NewMemberResponse(
    val ok: Boolean = false,
    val memberId: String? = null,
    val userId: String? = null,
    val pin: String? = null,
    val error: String? = null
)

@Serializable
data class ContributionRequest(
    val memberId: String,
    val amountCents: Long,
    val method: String,
    val receivedAt: String? = null,
    val reference: String? = null
)

@Serializable
data class ContributionResponse(val ok: Boolean = false, val contributionId: String? = null, val error: String? = null)