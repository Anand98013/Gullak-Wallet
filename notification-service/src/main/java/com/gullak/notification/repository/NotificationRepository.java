package com.gullak.notification.repository;
import java.util.List;
import com.gullak.notification.entity.Notification;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class NotificationRepository implements PanacheRepository<Notification> {

    public List<Notification> findByRecipientUsername(String username) {
        return list(
                "recipientUsername = ?1 order by createdAt desc",
                username
        );
    }
}