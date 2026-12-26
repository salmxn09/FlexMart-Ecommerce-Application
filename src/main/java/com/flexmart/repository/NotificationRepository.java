package com.flexmart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByUserIdAndReadStatusFalse(Long userId);
}