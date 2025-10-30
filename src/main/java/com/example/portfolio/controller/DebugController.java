// src/main/java/com/example/portfolio/controller/DebugController.java
package com.example.portfolio.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class DebugController {
    
    @GetMapping("/api/debug")
    public Map<String, String> debug() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Debug endpoint is working!");
        response.put("java.version", System.getProperty("java.version"));
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return response;
    }
    
    @GetMapping("/api/simple")
    public Map<String, String> simple() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "This is a simple test");
        response.put("success", "true");
        return response;
    }
}