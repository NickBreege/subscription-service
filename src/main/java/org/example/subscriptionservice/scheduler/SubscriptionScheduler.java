
package org.example.subscriptionservice.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.example.subscriptionservice.dao.OutboxRepository;
import org.example.subscriptionservice.dao.SubscriptionRepository;
import org.example.subscriptionservice.event.SubscriptionChangedEvent;
import org.example.subscriptionservice.model.entity.Outbox;
import org.example.subscriptionservice.model.entity.Subscription;
import org.example.subscriptionservice.model.status.OutboxStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.example.subscriptionservice.model.status.SubscriptionType.FREE;
import static org.example.subscriptionservice.model.status.SubscriptionType.PAID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionScheduler {

    private final SubscriptionRepository subscriptionRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(fixedRate = 60000)
    @SchedulerLock(name = "checkExpiredSubscriptions")
    public void checkExpiredSubscriptions() {

        List<Subscription> candidates = subscriptionRepository.findByTypeAndExpirationDateBefore(
                PAID, LocalDateTime.now(ZoneOffset.UTC));

        if (candidates.isEmpty()) {
            return;
        }

        for (Subscription candidate : candidates) {
            String login = candidate.getLogin();

            try {
                transactionTemplate.executeWithoutResult(status ->
                {
                    Subscription fresh = subscriptionRepository.findByLoginForUpdate(login).orElse(null);

                    if (fresh == null) {
                        log.warn("Подписка не найдена. login={}", login);
                        return;
                    }

                    if (fresh.getType() != PAID
                            || fresh.getExpirationDate() == null
                            || fresh.getExpirationDate().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
                        log.info("Подписка уже не требует изменений, пропускаем. login={}", login);
                        return;
                    }

                    fresh.setType(FREE);
                    saveToOutbox(login);
                    log.info("Подписка переведена в FREE. login={}", login);
                });
            } catch (Exception e) {
                log.error("Ошибка обработки подписки. login={}", login, e);
            }
        }
    }

    private void saveToOutbox(String login) {
        UUID eventId = UUID.randomUUID();
        SubscriptionChangedEvent event = new SubscriptionChangedEvent(eventId, login);

        Outbox outbox = new Outbox();
        outbox.setEventId(eventId);
        outbox.setEventType("SUBSCRIPTION_CHANGED");

        try {
            outbox.setPayload(objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось сериализовать событие Outbox", e);
        }

        outbox.setStatus(OutboxStatus.NEW);
        outbox.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));

        outboxRepository.save(outbox);
    }
}
