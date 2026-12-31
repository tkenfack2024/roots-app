package com.roots.app.data

import kotlinx.serialization.Serializable

@Serializable
data class SummaryMember(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val status: String = "",
    val contributedMonthCents: Long = 0,
    val debitedMonthCents: Long = 0,
    val sollCents: Long = 0,
    val deltaCents: Long = 0,
    val contributedAllCents: Long = 0,
    val debitedAllCents: Long = 0,
    val balanceCents: Long = 0
)

@Serializable
data class SummaryMonthTotals(val contributionsCents: Long = 0, val debitsCents: Long = 0, val netCents: Long = 0)

@Serializable
data class SummaryGeneral(val contributedCents: Long = 0, val debitedCents: Long = 0, val balanceCents: Long = 0)

@Serializable
data class SummarySoll(val activeCount: Int = 0, val sollCents: Long = 0, val istCents: Long = 0, val deltaCents: Long = 0)

@Serializable
data class SummaryResponse(
    val ok: Boolean = false,
    val month: String? = null,
    val contributionKeyCents: Long = 0,
    val monthTotals: SummaryMonthTotals? = null,
    val general: SummaryGeneral? = null,
    val soll: SummarySoll? = null,
    val members: List<SummaryMember> = emptyList(),
    val error: String? = null
)

@Serializable
data class SettingsRequest(val contributionKeyCents: Long)