package org.example.subscriptionservice.model.mapper;

import org.example.subscriptionservice.model.dto.SubscriptionDto;
import org.example.subscriptionservice.model.entity.Subscription;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {
    SubscriptionDto toDto(Subscription subscription);
}
