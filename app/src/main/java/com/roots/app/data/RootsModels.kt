package com.roots.app.data

import kotlinx.serialization.Serializable

@Serializable
data class DeathDto(
    val id: String = "",
    val deceased_name: String = "",
    val date_of_death: String = "",
    val announced_at: String = "",
    val amount_to_raise_cents: Long = 0,
    val active_members_count: Int? = null,
    val iba_cents: Long? = null,
    val status: String = "ANNOUNCED",
    val has_notice: Boolean = false,
    val validated_at: String? = null,
    val my_debit_cents: Long? = null
)

@Serializable
data class DeathsResponse(val ok: Boolean = false, val deaths: List<DeathDto> = emptyList(), val error: String? = null)

@Serializable
data class LedgerEntry(
    val type: String = "",
    val date: String = "",
    val label: String = "",
    val amountCents: Long = 0,
    val balanceAfterCents: Long = 0,
    val reference: String? = null
)

@Serializable
data class LedgerResponse(val ok: Boolean = false, val entries: List<LedgerEntry> = emptyList(), val error: String? = null)