package com.samarth.notificationapp.controller;

import com.samarth.notificationapp.dto.DeviceTokenRequest;
import com.samarth.notificationapp.model.UserDevice;
import com.samarth.notificationapp.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final NotificationService notificationService;

    @PostMapping("/register")
    public ResponseEntity<UserDevice> registerDevice(@RequestBody DeviceTokenRequest request) {
        UserDevice device = notificationService.registerDeviceToken(request);
        return ResponseEntity.ok(device);
    }
}