package org.example.subscriptionservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.subscriptionservice.model.dto.SubscriptionDto;
import org.example.subscriptionservice.service.SubscriptionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subscription")
@RequiredArgsConstructor
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    @GetMapping("/{login}")
    public SubscriptionDto getByLogin(@PathVariable String login) {
        return subscriptionService.getByLogin(login);
    }
}
