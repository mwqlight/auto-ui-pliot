package com.uipilot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器 - 用于验证应用是否能正常启动
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/health")
    public String healthCheck() {
        return "{\"status\": \"UP\", \"message\": \"UI Pilot Backend is running\"}";
    }

    @GetMapping("/version")
    public String getVersion() {
        return "{\"version\": \"1.0.0\", \"name\": \"UI Pilot Backend\"}";
    }
}