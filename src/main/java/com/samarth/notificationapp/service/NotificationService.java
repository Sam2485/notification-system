package com.samarth.notificationapp.service;


import com.samarth.notificationapp.dto.DeviceTokenRequest;
import com.samarth.notificationapp.dto.NotificationRequest;
import com.samarth.notificationapp.model.Notification;           // Your model
import com.samarth.notificationapp.model.UserDevice;
import com.samarth.notificationapp.repository.NotificationRepository;
import com.samarth.notificationapp.repository.UserDeviceRepository;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
// Use full path for Firebase Notification to avoid conflict
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserDeviceRepository userDeviceRepository;

    public Notification sendNotification(NotificationRequest request) {
        // Save to database
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());

        Notification savedNotification = notificationRepository.save(notification);

        // Send Push Notification via FCM
        sendPushNotification(request.getUserId(), request.getTitle(), request.getMessage());

        System.out.println("✅ Notification sent to user: " + request.getUserId());
        return savedNotification;
    }


    private void sendPushNotification(Long userId, String title, String message) {
        Optional<UserDevice> userDeviceOpt = userDeviceRepository.findByUserId(userId);

        if (userDeviceOpt.isEmpty()) {
            System.out.println("⚠️ No device token found for user: " + userId);
            return;
        }

        String token = userDeviceOpt.get().getDeviceToken();

        try {
            Message pushMessage = Message.builder()
                    .setToken(token)
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle(title)
                            .setBody(message)
                            .build())
                    .build();

            String response = FirebaseMessaging.getInstance().send(pushMessage);
            System.out.println("✅ Push notification sent successfully: " + response);

        } catch (Exception e) {
            System.err.println("❌ Failed to send push notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Notification> getNotificationsByUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Will be used in next step
    public Optional<UserDevice> getUserDevice(Long userId) {
        return userDeviceRepository.findByUserId(userId);
    }

    // Register / Update Device Token
    public UserDevice registerDeviceToken(DeviceTokenRequest request) {
        // Check if token already exists for this user
        Optional<UserDevice> existingDevice = userDeviceRepository.findByUserId(request.getUserId());

        UserDevice userDevice;

        if (existingDevice.isPresent()) {
            // Update existing token
            userDevice = existingDevice.get();
            userDevice.setDeviceToken(request.getDeviceToken());
        } else {
            // Create new entry
            userDevice = new UserDevice();
            userDevice.setUserId(request.getUserId());
            userDevice.setDeviceToken(request.getDeviceToken());
        }

        UserDevice savedDevice = userDeviceRepository.save(userDevice);
        System.out.println("✅ Device token registered for user: " + request.getUserId());

        return savedDevice;
    }
}