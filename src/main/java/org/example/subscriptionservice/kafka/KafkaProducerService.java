package org.example.subscriptionservice.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.subscriptionservice.event.SubscriptionChangedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {
    private final KafkaTemplate<String, SubscriptionChangedEvent> kafkaTemplate;
    @Value("${app.kafka.topics.changed}")
    private String changedTopic;

    public void sendSubscriptionChanged(SubscriptionChangedEvent event) {
        try {
            kafkaTemplate.send(changedTopic, event.login(), event).get();
            log.info("Событие об изменении подписки отправлено в Kafka. login={}", event.login());
        } catch (Exception e) {
            log.error("Ошибка отправки события об изменении подписки. login={}", event.login(), e);
            throw new RuntimeException("Ошибка отправки события в Kafka", e);
        }
    }
}
