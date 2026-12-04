package com.joaovictorcostadev.pequi_short.dto.url

import com.fasterxml.jackson.annotation.JsonProperty


data class UrlStatsResponseDto(
    @JsonProperty("url_id")
    val urlId: Long,

    @JsonProperty("access_total")
    val accessTotal: Long
)
