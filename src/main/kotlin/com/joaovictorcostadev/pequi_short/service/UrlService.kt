package com.joaovictorcostadev.pequi_short.service

import com.joaovictorcostadev.pequi_short.component.UniqueCodeGenerator
import com.joaovictorcostadev.pequi_short.config.CacheConfig.Companion.URL_CACHE
import com.joaovictorcostadev.pequi_short.dto.geoip.GeoIpDto
import com.joaovictorcostadev.pequi_short.dto.url.UrlAccessDTO
import com.joaovictorcostadev.pequi_short.dto.url.UrlCacheDto
import com.joaovictorcostadev.pequi_short.dto.url.UrlDtoRequest
import com.joaovictorcostadev.pequi_short.dto.url.UrlDtoResponse
import com.joaovictorcostadev.pequi_short.dto.url.UrlStatsResponseDto
import com.joaovictorcostadev.pequi_short.entity.Url
import com.joaovictorcostadev.pequi_short.entity.User
import com.joaovictorcostadev.pequi_short.enum.GroupEnum
import com.joaovictorcostadev.pequi_short.event.UrlAccessEvent
import com.joaovictorcostadev.pequi_short.exception.BadRequestException
import com.joaovictorcostadev.pequi_short.exception.ForbiddenException
import com.joaovictorcostadev.pequi_short.exception.NotFoundException
import com.joaovictorcostadev.pequi_short.producer.UrlAccessProducer
import com.joaovictorcostadev.pequi_short.repository.UrlRepository
import com.joaovictorcostadev.pequi_short.repository.UserRepository
import com.joaovictorcostadev.pequi_short.security.UserAuthenticated
import org.springframework.beans.factory.annotation.Value
import org.springframework.cache.CacheManager
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import java.time.Instant
import kotlin.math.log

@Service
class UrlService(
    val repository: UrlRepository,
    val userRepository: UserRepository,
    val userAuthenticated: UserAuthenticated,
    val geoIpService: GeoIpService,
    val urlAccessProducer: UrlAccessProducer,
    val uniqueCodeGenerator: UniqueCodeGenerator,
    val cacheManager: CacheManager,

    @Value("\${host.name}")
    private val hostName: String
) {

    fun save(urlDtoRequest: UrlDtoRequest): UrlDtoResponse {
        // Login é opcional: se houver usuário autenticado, a URL fica vinculada a ele;
        // caso contrário, é criada como anônima (user = null).
        val user: User? = userAuthenticated.getUsernameLoggedOrNull()
            ?.let { userRepository.findByEmail(it) }

        urlDtoRequest.name = urlDtoRequest.name ?: uniqueCodeGenerator.getUniqueCode(8)

        val urlExist = repository.findByName(urlDtoRequest.name!!)

        if (urlExist != null) {
            throw BadRequestException("Url existed!")
        }

        if(urlDtoRequest.externalUrl.contains("https://pequi-shorten.duckdns.org")) {
            throw BadRequestException("URL shortening is not available for the pequi-shorten domain. Steps...")
        }

        val savedUrl = repository.save(Url(
            name = urlDtoRequest.name!!,
            externalUrl = urlDtoRequest.externalUrl,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
            user = user,
        ))

        urlCache()?.put(savedUrl.name, UrlCacheDto.from(savedUrl))

        return UrlDtoResponse(
            id = savedUrl.id!!,
            name = savedUrl.name,
            userId = user?.id,
            externalUrl = savedUrl.externalUrl,
            url = buildRedirectUrl(savedUrl.name)
        )
    }

    fun get(): List<UrlDtoResponse> {
        val loggedUser = userRepository.findByEmail(userAuthenticated.getUsernameLogged())
            ?: throw NotFoundException("User not found!")

        return repository.findByUserId(loggedUser.id!!)
            .map {
                UrlDtoResponse(
                    name = it.name,
                    externalUrl = it.externalUrl,
                    userId = it.user?.id,
                    id = it.id!!,
                    url = buildRedirectUrl(it.name)
                )
            }
    }

    private fun urlCache() = cacheManager.getCache(URL_CACHE)

    private fun buildRedirectUrl(name: String): String {
        val base = hostName.trimEnd('/')
        return "$base/api/r/$name"
    }


    fun redirect(name: String, ip: String, userAgent: String?, browser: String, os: String, deviceType: String): String {
        val cache = urlCache()

        // 1. Procura no cache
        var url = cache?.get(name, UrlCacheDto::class.java)

        // 2. Não achou no cache: busca no banco e, se existir, adiciona no cache
        if (url == null) {
            val urlDb = repository.findByName(name)
                ?: throw NotFoundException("Url not found!")

            url = UrlCacheDto.from(urlDb)
            cache?.put(name, url)
        }

        // 3. O registro de acesso roda sempre (com ou sem cache)
        val geoIp: GeoIpDto = geoIpService.getLocation(ip)

        urlAccessProducer.send(UrlAccessEvent(
            userId = url.userId,
            urlId = url.id,
            ip = ip,
            state = geoIp.stateName,
            city = geoIp.cityName,
            country = geoIp.countryName,
            userAgent = userAgent,
            browser = browser,
            operatingSystem = os,
            deviceType = deviceType,
            occurredAt = Instant.now(),
        ))

        return url.externalUrl
    }

    fun delete(id: Long): UrlDtoResponse {
        val url = repository.findByIdOrNull(id)
            ?: throw NotFoundException("Url not found!")

        val loggedUser = userRepository.findByEmail(userAuthenticated.getUsernameLogged())
            ?: throw NotFoundException("User not found!")

        // URLs anônimas (sem dono) só podem ser apagadas por admin
        if (loggedUser.id != url.user?.id && loggedUser.group.id != GroupEnum.ADMIN.id) {
            throw ForbiddenException()
        }

        repository.delete(url)
        urlCache()?.evict(url.name)

        return UrlDtoResponse(
            name = url.name,
            externalUrl = url.externalUrl,
            id = url.id!!,
            userId = url.user?.id,
            url = buildRedirectUrl(url.name)
        )
    }

    fun urlStats() : List<UrlStatsResponseDto> {

        val loggedUser = userRepository.findByEmail(userAuthenticated.getUsernameLogged())
            ?: throw NotFoundException("User not found!")

        val urlStats = repository.getStatsByUserId(loggedUser.id!!)
            ?: throw NotFoundException("Stats not found!")

        return urlStats

    }
}