package com.samarth.notificationapp.controller;

import com.samarth.notificationapp.dto.TopicNotificationRequest;
import com.samarth.notificationapp.dto.TopicSubscriptionRequest;
import com.samarth.notificationapp.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
public class TopicController {

    private final NotificationService notificationService;

    @PostMapping("/subscribe")
    public ResponseEntity<String> subscribe(@RequestBody TopicSubscriptionRequest request) {
        String result = notificationService.subscribeToTopic(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendToTopic(@RequestBody TopicNotificationRequest request) {
        String result = notificationService.sendToTopic(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<String> unsubscribe(@RequestBody TopicSubscriptionRequest request) {
        String result = notificationService.unsubscribeFromTopic(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/send-all")
    public ResponseEntity<String> sendToAll(@RequestBody TopicNotificationRequest request) {
        String result = notificationService.sendToAllUsers(request);
        return ResponseEntity.ok(result);
    }
}