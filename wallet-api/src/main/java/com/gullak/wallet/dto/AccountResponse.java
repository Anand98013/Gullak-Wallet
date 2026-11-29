package com.gullak.wallet.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountResponse {

    private Long accountId;
    private String accountNumber;
    private String name;
    private Long balancePaise;
    private String ownerUsername;
}