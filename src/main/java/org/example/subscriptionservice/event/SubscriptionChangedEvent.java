package org.example.subscriptionservice.event;

import java.util.UUID;

public record SubscriptionChangedEvent(
        UUID eventId,
        String login
) {
}
