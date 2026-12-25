package com.kavin.chatApplication.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/api/health")
    public String health() {
        return "Chat Server is Running";
    }
    @GetMapping("/api/checking")
    public String check(){
        return "JWT is Working";
    }
}
