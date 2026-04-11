package com.samarth.notificationapp.service;


import com.samarth.notificationapp.dto.DeviceTokenRequest;
import com.samarth.notificationapp.dto.NotificationRequest;
import com.samarth.notificationapp.dto.TopicNotificationRequest;
import com.samarth.notificationapp.dto.TopicSubscriptionRequest;
import com.samarth.notificationapp.model.Notification;           // Your model
import com.samarth.notificationapp.model.UserDevice;
import com.samarth.notificationapp.repository.NotificationRepository;
import com.samarth.notificationapp.repository.UserDeviceRepository;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
// Use full path for Firebase Notification to avoid conflict
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserDeviceRepository userDeviceRepository;

    private final SimpMessagingTemplate messagingTemplate;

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
        Optional<UserDevice> existingDevice = userDeviceRepository.findByUserId(request.getUserId());

        UserDevice userDevice;

        if (existingDevice.isPresent()) {
            userDevice = existingDevice.get();
            userDevice.setDeviceToken(request.getDeviceToken());
        } else {
            userDevice = new UserDevice();
            userDevice.setUserId(request.getUserId());
            userDevice.setDeviceToken(request.getDeviceToken());
        }

        UserDevice savedDevice = userDeviceRepository.save(userDevice);

        // Auto subscribe to global "all" topic
        autoSubscribeToGlobalTopic(request.getDeviceToken());

        System.out.println("✅ Device token registered + subscribed to 'all' topic for user: " + request.getUserId());
        return savedDevice;
    }

    private void autoSubscribeToGlobalTopic(String token) {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(List.of(token), "all");
            System.out.println("✅ Auto subscribed to global topic 'all'");
        } catch (Exception e) {
            System.err.println("⚠️ Failed to auto-subscribe to 'all' topic: " + e.getMessage());
        }
    }

    // Subscribe user to a topic
    public String subscribeToTopic(TopicSubscriptionRequest request) {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(
                    List.of(getDeviceTokenByUserId(request.getUserId())),
                    request.getTopic()
            );
            System.out.println("✅ User " + request.getUserId() + " subscribed to topic: " + request.getTopic());
            return "Subscribed successfully to " + request.getTopic();
        } catch (Exception e) {
            System.err.println("❌ Subscription failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Unsubscribe user from a topic
    public String unsubscribeFromTopic(TopicSubscriptionRequest request) {
        try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(
                    List.of(getDeviceTokenByUserId(request.getUserId())),
                    request.getTopic()
            );
            System.out.println("✅ User " + request.getUserId() + " unsubscribed from topic: " + request.getTopic());
            return "Unsubscribed successfully from " + request.getTopic();
        } catch (Exception e) {
            System.err.println("❌ Unsubscription failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Send notification to all users in a topic
    public String sendToTopic(TopicNotificationRequest request) {
        try {
            Message message = Message.builder()
                    .setTopic(request.getTopic())
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle(request.getTitle())
                            .setBody(request.getMessage())
                            .build())
                    .build();

            String response = FirebaseMessaging.getInstance().send(message);
            System.out.println("✅ Notification sent to topic '" + request.getTopic() + "' : " + response);
            return "Notification sent to topic successfully";
        } catch (Exception e) {
            System.err.println("❌ Failed to send to topic: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Helper method
    private String getDeviceTokenByUserId(Long userId) {
        return userDeviceRepository.findByUserId(userId)
                .map(UserDevice::getDeviceToken)
                .orElseThrow(() -> new RuntimeException("Device token not found for user: " + userId));
    }

    // Send notification to ALL users
    public String sendToAllUsers(TopicNotificationRequest request) {
        try {
            // We use the global topic "all"
            Message message = Message.builder()
                    .setTopic("all")
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle(request.getTitle())
                            .setBody(request.getMessage())
                            .build())
                    .build();

            String response = FirebaseMessaging.getInstance().send(message);
            System.out.println("✅ Global notification sent to ALL users: " + response);
            return "Notification sent to all users successfully";
        } catch (Exception e) {
            System.err.println("❌ Failed to send global notification: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Send real-time notification via WebSocket
    public void sendRealTimeNotification(Long userId, String title, String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);

        // Save to DB
        notificationRepository.save(notification);

        // Send via WebSocket to specific user
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/notifications",
                notification
        );

        System.out.println("✅ Real-time WebSocket notification sent to user: " + userId);
    }

    // Get unread notifications count
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }

    // Mark single notification as read
    @Transactional
    public void markNotificationAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    // Mark all as read
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    // Get only unread notifications
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(userId, false);
    }
}