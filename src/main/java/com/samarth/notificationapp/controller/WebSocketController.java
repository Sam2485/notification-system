package com.samarth.notificationapp.controller;

import com.samarth.notificationapp.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ws")
@RequiredArgsConstructor
public class WebSocketController {

    private final NotificationService notificationService;

    // Test endpoint to send real-time notification
    @PostMapping("/send/{userId}")
    public String sendRealTime(@PathVariable Long userId,
                               @RequestParam String title,
                               @RequestParam String message) {

        notificationService.sendRealTimeNotification(userId, title, message);
        return "Real-time notification sent via WebSocket to user " + userId;
    }
}