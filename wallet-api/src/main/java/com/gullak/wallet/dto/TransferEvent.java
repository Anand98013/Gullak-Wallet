package com.gullak.wallet.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferEvent {

    private Long transferId;
    private String senderUsername;
    private String receiverUsername;
    private String senderName;
    private String receiverName;
    private BigDecimal amount;
}
