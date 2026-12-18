package com.example.filmonerisistemi.kafka

import com.example.filmonerisistemi.event.UserInteractionEvent
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class UserInteractionConsumer {

    @KafkaListener(
        topics = ["user-interactions"],
        groupId = "film-oneri-group-v2",
        containerFactory = "kafkaListenerContainerFactory"
    )
    fun consumeInteractionEvent(event: UserInteractionEvent) {
        println(
            "[Kafka Consumer] Etkileşim İşlendi -> " +
                    "Kullanıcı: ${event.username} | " +
                    "İşlem: ${event.interactionType} | " +
                    "Film: ${event.movieTitle} (${event.movieId}) | " +
                    "Türler: ${event.genres.joinToString(", ")} | " +
                    "Puan: ${event.ratingValue ?: "-"}"
        )
    }
}