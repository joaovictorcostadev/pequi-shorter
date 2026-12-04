package com.joaovictorcostadev.pequi_short.repository

import com.joaovictorcostadev.pequi_short.dto.url.UrlStatsResponseDto
import com.joaovictorcostadev.pequi_short.entity.Url
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface UrlRepository : JpaRepository<Url, Long> {

    fun findByName(name: String) : Url?

    fun findByUserId(id: Long) : List<Url>

    @Query(value = """
    select u.id as url_id, count(ua.id) as access_total
    from Url u
    join UrlAccess ua on ua.url.id = u.id
    where u.user.id = :userId
    group by u.id 
    """)
    fun getStatsByUserId(userId: Long) :List<UrlStatsResponseDto>?
}