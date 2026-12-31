package com.roots.app.data

import kotlinx.serialization.Serializable

@Serializable
data class NewDeathRequest(val deceasedName: String, val dateOfDeath: String, val amountToRaiseCents: Long)

@Serializable
data class NewDeathResponse(val ok: Boolean = false, val deathId: String? = null, val error: String? = null)

@Serializable
data class ValidateDeathResponse(val ok: Boolean = false, val deathId: String? = null, val activeMembers: Int? = null, val ibaCents: Long? = null, val error: String? = null)

@Serializable
data class MatriculeRequest(val rpngMatricule: String)

@Serializable
data class OkResponse(val ok: Boolean = false, val error: String? = null)