package org.example.subscriptionservice.dao;

import org.example.subscriptionservice.model.entity.Outbox;
import org.example.subscriptionservice.model.status.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<Outbox, Long> {
    List<Outbox> findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
