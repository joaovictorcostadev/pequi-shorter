package com.joaovictorcostadev.pequi_short.event

import java.time.Instant

data class UrlAccessEvent(
    val userId: Long?,
    val urlId: Long,
    val ip: String,
    val country: String,
    val state: String,
    val city: String,
    val deviceType: String?,
    val operatingSystem: String?,
    val browser: String?,
    val userAgent: String?,
    val occurredAt: Instant
)
