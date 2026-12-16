package com.joaovictorcostadev.pequi_short.config

import org.apache.kafka.clients.admin.NewTopic
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.TopicBuilder

@Configuration
class KafkaTopicConfig {

    companion object {
        const val URL_ACCESS: String = "url-access-events"
        const val URL_ACCESS_DLT: String = "url-access-events.DLT"
    }

    fun urlAccessTopic() : NewTopic {
        return TopicBuilder
            .name(URL_ACCESS)
            .partitions(3)
            .replicas(1)
            .build()
    }

    fun urlAccessDlt() : NewTopic {
        return TopicBuilder
            .name(URL_ACCESS_DLT)
            .partitions(1)
            .replicas(1)
            .build()
    }
}