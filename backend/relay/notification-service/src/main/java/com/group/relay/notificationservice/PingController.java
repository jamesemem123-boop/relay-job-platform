package com.group.relay.notificationservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {
    @GetMapping("/api/notifications/ping")
    public String ping() {
        return "notification-service is up";
    }
}
