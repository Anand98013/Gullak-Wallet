
package com.gullak.notification.kafka;

import com.gullak.notification.dto.TransferEvent;
import com.gullak.notification.entity.Notification;
import com.gullak.notification.repository.NotificationRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import io.micrometer.core.instrument.MeterRegistry;

@Slf4j
@ApplicationScoped
public class TransferEventConsumer {

    @Inject
    NotificationRepository notificationRepository;

    @Inject
    MeterRegistry meterRegistry;

    @Incoming("transfers-in")
    @Transactional
    public void consume(TransferEvent event) {

        String amount = event.getAmount()
                .stripTrailingZeros()
                .toPlainString();

        saveNotification(
                event.getTransferId(),
                event.getSenderUsername(),
                "You sent ₹" + amount + " to " + event.getReceiverName()
        );

        saveNotification(
                event.getTransferId(),
                event.getReceiverUsername(),
                "You received ₹" + amount + " from " + event.getSenderName()
        );

        log.info("Notifications created for transfer ID: "
                + event.getTransferId());
    }

    private void saveNotification(
            Long transferId,
            String recipientUsername,
            String message) {

        long count = notificationRepository.count(
                "transferId = ?1 and recipientUsername = ?2",
                transferId,
                recipientUsername
        );

        if (count == 0) {
            try {
                Notification notification = new Notification();

                notification.setTransferId(transferId);
                notification.setRecipientUsername(recipientUsername);
                notification.setMessage(message);

                notificationRepository.persist(notification);

                meterRegistry.counter(
                        "gullak_notifications_created"
                ).increment();

                log.info("Notification created for transfer ID: "
                        + transferId + ", recipient: " + recipientUsername);
            }
            catch (RuntimeException e) {

                meterRegistry.counter(
                        "gullak_notifications_failed"
                ).increment();

                throw e;
            }
        }
        else {
            log.info("Duplicate notification skipped for transfer ID: "
                    + transferId + ", recipient: " + recipientUsername);
        }
    }
}
