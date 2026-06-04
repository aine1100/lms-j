package com.libraryms.repository;

import com.libraryms.models.LibraryUser;
import com.libraryms.models.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserOrderByCreatedAtDesc(LibraryUser user, Pageable pageable);
}
