package org.example.subscriptionservice;

import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "10m")
public class SubscriptionserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SubscriptionserviceApplication.class, args);
    }

}
