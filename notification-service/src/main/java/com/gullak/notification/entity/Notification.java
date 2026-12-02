package com.gullak.notification.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Notification {

    private Long id;
    private Long transferId;
    private String recipientUsername;
    private String message;
    private LocalDateTime createdAt;
}