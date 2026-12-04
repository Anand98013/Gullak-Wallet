
package com.gullak.wallet.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class AccountStatementResponse {

    private Long transferId;

    private String fromAccountNumber;
    private String toAccountNumber;

    private Long amountPaise;
    private String status;

    private OffsetDateTime createdAt;
}
