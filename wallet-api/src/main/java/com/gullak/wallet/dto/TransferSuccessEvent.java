package com.gullak.wallet.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Setter
@Getter
public class TransferSuccessEvent {

    private Long transferId;
    private String fromAccountNumber;
    private String toAccountNumber;
    private Long amountPaise;
    private OffsetDateTime createdAt;
}
