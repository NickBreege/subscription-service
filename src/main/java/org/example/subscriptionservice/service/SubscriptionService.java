package org.example.subscriptionservice.service;

import lombok.RequiredArgsConstructor;
import org.example.subscriptionservice.dao.SubscriptionRepository;
import org.example.subscriptionservice.exception.SubscriptionNotFoundException;
import org.example.subscriptionservice.model.dto.SubscriptionDto;
import org.example.subscriptionservice.model.mapper.SubscriptionMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    public SubscriptionDto getByLogin(String login) {
        return subscriptionRepository.findById(login)
                .map(subscriptionMapper::toDto)
                .orElseThrow(() -> new SubscriptionNotFoundException("Подписка не найдена"));
    }
}
