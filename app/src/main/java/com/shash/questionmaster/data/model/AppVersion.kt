package com.shash.questionmaster.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppVersion(
    @SerialName("latest_version_code") val latestVersionCode: Int,
    @SerialName("force_update") val forceUpdate: Boolean,
    @SerialName("update_url") val updateUrl: String? = null
)
