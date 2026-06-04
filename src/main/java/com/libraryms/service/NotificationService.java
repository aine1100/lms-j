package com.libraryms.service;

import com.libraryms.enums.NotificationType;
import com.libraryms.exceptions.NotFoundException;
import com.libraryms.models.LibraryUser;
import com.libraryms.models.Notification;
import com.libraryms.repository.NotificationRepository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification create(LibraryUser user, String title, String message, NotificationType type) {
        return notificationRepository.save(new Notification(user, title, message, type));
    }

    @Transactional(readOnly = true)
    public Page<Notification> forUser(LibraryUser user, Pageable pageable) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    public Notification markRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + id));
        notification.markRead();
        return notificationRepository.save(notification);
    }

    public Notification markReadForUser(Long id, LibraryUser user) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + id));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("You cannot modify another user's notifications");
        }
        notification.markRead();
        return notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public Optional<Notification> findById(Long id) {
        return notificationRepository.findById(id);
    }
}
