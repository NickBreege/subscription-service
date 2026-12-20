package org.example.subscriptionservice.model.dto;

import org.example.subscriptionservice.model.status.SubscriptionType;

import java.time.LocalDateTime;

public record SubscriptionDto(
        String login,
        SubscriptionType type,
        LocalDateTime expirationDate
) {
}
