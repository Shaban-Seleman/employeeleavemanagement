package com.example.employeeleavemanagement.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for application information endpoints.
 */
@RestController
@RequestMapping("/api")
public class InfoController {
    
    @Value("${spring.application.name:employee-leave-management}")
    private String applicationName;
    
    @Value("${server.port:8080}")
    private String serverPort;
    
    /**
     * Returns basic application information including name, version, and uptime.
     * 
     * @return ResponseEntity containing application info map
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", applicationName);
        info.put("version", "1.0.0");
        info.put("timestamp", LocalDateTime.now());
        info.put("status", "UP");
        
        Map<String, Object> server = new HashMap<>();
        server.put("port", serverPort);
        info.put("server", server);
        
        return ResponseEntity.ok(info);
    }
}
