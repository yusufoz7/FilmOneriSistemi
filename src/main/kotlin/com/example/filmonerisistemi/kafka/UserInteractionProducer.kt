package com.example.filmonerisistemi.kafka

import com.example.filmonerisistemi.event.UserInteractionEvent
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class UserInteractionProducer(
    private val kafkaTemplate: KafkaTemplate<String, UserInteractionEvent>
) {
    private val TOPIC = "user-interactions"

    fun sendInteractionEvent(event: UserInteractionEvent) {
        kafkaTemplate.send(TOPIC, event.userId.toString(), event)
        println(" [Kafka Producer] Olay fırlatıldı -> User: ${event.username}, Action: ${event.interactionType}, Movie: ${event.movieId}")
    }
}