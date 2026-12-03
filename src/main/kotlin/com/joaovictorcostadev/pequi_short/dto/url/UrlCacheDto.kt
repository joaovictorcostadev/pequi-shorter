package com.joaovictorcostadev.pequi_short.dto.url

import com.joaovictorcostadev.pequi_short.entity.Url

/**
 * Snapshot imutável e leve de uma Url, usado no cache de redirecionamento.
 * Evita guardar a entidade JPA (lazy loading / estado gerenciado) no cache.
 */
data class UrlCacheDto(
    val id: Long,
    val userId: Long?,
    val externalUrl: String,
) {
    companion object {
        fun from(url: Url) = UrlCacheDto(
            id = url.id!!,
            userId = url.user?.id,
            externalUrl = url.externalUrl,
        )
    }
}
