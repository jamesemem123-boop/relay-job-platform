package com.group.relay.jobservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {
    @GetMapping("/api/jobs/ping")
    public String ping() {
        return "job-service is up";
    }
}
