package com.group.relay.resumeservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {
    @GetMapping("/api/resumes/ping")
    public String ping() {
        return "resume-service is up";
    }
}
