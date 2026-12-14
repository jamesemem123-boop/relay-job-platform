package com.group.relay.applicationservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {
    @GetMapping("/api/applications/ping")
    public String ping() {
        return "application-service is up";
    }
}
