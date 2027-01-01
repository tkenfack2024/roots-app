package com.roots.app.data

import kotlinx.serialization.Serializable

@Serializable
data class UpdateMeRequest(
    val email: String? = null,
    val country: String? = null,
    val city: String? = null,
    val address: String? = null,
    val cameroonLink: String? = null,
    val isVisitor: Boolean? = null,
    val idDocPath: String? = null,
    val phone: String? = null,
    val birthDate: String? = null,
    val acceptAgreement: Boolean? = null
)