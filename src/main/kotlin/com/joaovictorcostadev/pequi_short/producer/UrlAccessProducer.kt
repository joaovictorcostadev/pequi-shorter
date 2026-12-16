package com.joaovictorcostadev.pequi_short.producer

import com.joaovictorcostadev.pequi_short.config.KafkaTopicConfig
import com.joaovictorcostadev.pequi_short.event.UrlAccessEvent
import org.apache.kafka.clients.producer.RecordMetadata
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class UrlAccessProducer(private val kafkaTemplate: KafkaTemplate<String, UrlAccessEvent>) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun send(event: UrlAccessEvent) {
        kafkaTemplate.send(KafkaTopicConfig.URL_ACCESS, event.urlId.toString(), event)
            .whenComplete {
                result, throwable ->
                if(throwable != null) {
                    log.error("Error sending url access event", event.urlId.toString(), throwable)
                } else{
                    val metadata: RecordMetadata = result.recordMetadata
                    log.info("UrlAccessEvente published: topic{${metadata.topic()}}, partition{${metadata.partition()}}, offset{${metadata.offset()}}", event)
                }
            }
    }
}