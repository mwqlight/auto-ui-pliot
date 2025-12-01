package com.uipilot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "UI Pilot Backend");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    @GetMapping("/version")
    public Map<String, Object> version() {
        Map<String, Object> result = new HashMap<>();
        result.put("version", "1.0.0");
        result.put("buildTime", "2025-12-01");
        return result;
    }
}