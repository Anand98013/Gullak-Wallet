package com.gullak.wallet.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class AccountStatementResponse {

    private Long auditId;
    private Long transferId;

    private String fromAccountNumber;
    private String toAccountNumber;

    private Long amountPaise;
    private String status;
    private String failureReason;

    private OffsetDateTime createdAt;
}