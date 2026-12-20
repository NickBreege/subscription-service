package org.example.subscriptionservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.example.subscriptionservice.dao.OutboxRepository;
import org.example.subscriptionservice.event.SubscriptionChangedEvent;
import org.example.subscriptionservice.kafka.KafkaProducerService;
import org.example.subscriptionservice.model.entity.Outbox;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.example.subscriptionservice.model.status.OutboxStatus.NEW;
import static org.example.subscriptionservice.model.status.OutboxStatus.PUBLISHED;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxService {
    private final OutboxRepository outboxRepository;
    private final KafkaProducerService kafkaProducerService;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelay = 5000)
    @SchedulerLock(name = "subscription-outbox-publisher", lockAtMostFor = "10m", lockAtLeastFor = "1s")
    public void publishNewEvents() {
        List<Outbox> newEvents = outboxRepository.findTop100ByStatusOrderByCreatedAtAsc(NEW);

        for (Outbox outbox : newEvents) {
            publishEvent(outbox);
        }
    }

    private void publishEvent(Outbox outbox) {
        try {
            SubscriptionChangedEvent event = objectMapper.readValue(
                    outbox.getPayload(), SubscriptionChangedEvent.class);

            kafkaProducerService.sendSubscriptionChanged(event);

            outbox.setStatus(PUBLISHED);
            outbox.setPublishedAt(LocalDateTime.now(ZoneOffset.UTC));

            outboxRepository.save(outbox);

            log.info("Событие {} опубликовано в Kafka", outbox.getEventId());
        } catch (Exception e) {
            log.error("Ошибка публикации события {} в Kafka. Событие останется в Outbox для повторной попытки",
                    outbox.getEventId(), e);
        }
    }
}
