package org.example.subscriptionservice.dao;

import jakarta.persistence.LockModeType;
import org.example.subscriptionservice.model.entity.Subscription;
import org.example.subscriptionservice.model.status.SubscriptionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {
    List<Subscription> findByTypeAndExpirationDateBefore(SubscriptionType type, LocalDateTime expirationDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Subscription s WHERE s.login = :login")
    Optional<Subscription> findByLoginForUpdate(@Param("login") String login);
}
