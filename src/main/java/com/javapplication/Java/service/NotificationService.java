package com.javapplication.Java.service;

import com.javapplication.Java.entity.Bill;
import com.javapplication.Java.entity.Customer;
import com.javapplication.Java.entity.Notification;
import com.javapplication.Java.repository.NotificationRepository;
import com.javapplication.Java.repository.UserRepository;
import com.javapplication.Java.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Customer notifications stored in DB and delivered by email.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public List<Notification> getMyNotifications() {
        String email = SecurityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .filter(u -> u.getCustomer() != null)
                .map(u -> notificationRepository.findByCustomerIdOrderByCreatedAtDesc(u.getCustomer().getId()))
                .orElse(List.of());
    }

    public List<Notification> getNotificationsByCustomer(Long customerId) {
        return notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    /** Creates notification record and sends email immediately. */
    @Transactional
    public Notification createAndEmailNotification(Customer customer, Bill bill, String message) {
        Notification notification = Notification.builder()
                .customer(customer)
                .bill(bill)
                .message(message)
                .createdAt(LocalDateTime.now())
                .emailSent(false)
                .build();
        notification = notificationRepository.save(notification);
        sendEmailForNotification(notification);
        return notification;
    }

    /** Sends email for a notification (also used by scheduler for DB-triggered rows). */
    @Transactional
    public void sendEmailForNotification(Notification notification) {
        if (notification.getEmailSent() != null && notification.getEmailSent()) {
            return;
        }
        if (notification.getCustomer() != null && notification.getCustomer().getEmail() != null) {
            emailService.sendNotification(
                    notification.getCustomer().getEmail(),
                    "WASAC/REG Utility Billing Notification",
                    notification.getMessage());
            notification.setEmailSent(true);
            notificationRepository.save(notification);
        }
    }

    /** Processes pending notifications created by database triggers. */
    @Transactional
    public void dispatchPendingEmails() {
        List<Notification> pending = notificationRepository.findByEmailSentFalse();
        for (Notification notification : pending) {
            sendEmailForNotification(notification);
        }
    }
}
