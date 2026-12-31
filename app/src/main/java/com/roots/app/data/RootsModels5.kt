package com.roots.app.data

import kotlinx.serialization.Serializable

@Serializable
data class ChangePinRequest(val oldPin: String, val newPin: String)