package consumer

import com.joaovictorcostadev.pequi_short.config.KafkaTopicConfig
import com.joaovictorcostadev.pequi_short.dto.url.UrlAccessDTO
import com.joaovictorcostadev.pequi_short.event.UrlAccessEvent
import com.joaovictorcostadev.pequi_short.service.UrlAccessService
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.BackOff
import org.springframework.kafka.annotation.DltHandler
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.annotation.RetryableTopic
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy

class UrlAccessConsumer (private val urlAccessService: UrlAccessService){
    private val log = LoggerFactory.getLogger(UrlAccessConsumer::class.java)

    @RetryableTopic(
        attempts = "3",
        backOff = BackOff(delay = 1000, multiplier = 2.0),
        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
    )
    @KafkaListener(topics = [KafkaTopicConfig.URL_ACCESS], groupId = "pequi-short-group")
    fun consume(event: UrlAccessEvent) {
        log.info("Consuming url access event: ${event.urlId}")
        urlAccessService.save(UrlAccessDTO(
            userId = event.userId,
            urlId = event.urlId,
            ip = event.ip,
            country = event.country,
            state = event.state,
            city = event.city,
            deviceType = event.deviceType,
            operatingSystem = event.operatingSystem,
            browser = event.browser,
            userAgent = event.userAgent,
            updatedAt = event.occurredAt
            )
        )
    }

    @DltHandler
    fun handleDlt(event: UrlAccessEvent) {
        log.error("Message sent to DLT for urlId={}. Event: {}", event.urlId, event)
    }
}