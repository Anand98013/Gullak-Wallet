
package com.gullak.wallet.service;

import com.gullak.wallet.dto.AccountStatementResponse;
import com.gullak.wallet.dto.AuthenticatedUser;
import com.gullak.wallet.entity.Account;
import com.gullak.wallet.entity.Transfer;
import com.gullak.wallet.repository.AccountRepository;
import com.gullak.wallet.repository.TransferRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;

@ApplicationScoped
public class AccountStatementService {

    @Inject
    AccountRepository accountRepository;

    @Inject
    TransferRepository transferRepository;

    @Transactional
    public List<AccountStatementResponse> getAccountStatement(
            String accountNumber,
            AuthenticatedUser user) {

        Account account = accountRepository
                .find("accountNumber", accountNumber)
                .firstResult();

        if (account == null) {
            throw new WebApplicationException("Account not found", 404);
        }

        if (user.getRole().equals("customer")
                && !account.getOwnerUsername()
                .equals(user.getUsername())) {

            throw new WebApplicationException(
                    "You are not authorized to view this account statement",
                    403);
        }

        List<Transfer> transfers =
                transferRepository.findAccountStatement(accountNumber);

        return transfers.stream().map(transfer -> {
            AccountStatementResponse response =
                    new AccountStatementResponse();

            response.setTransferId(transfer.getId());
            response.setFromAccountNumber(
                    transfer.getFromAccountNumber());
            response.setToAccountNumber(
                    transfer.getToAccountNumber());
            response.setAmountPaise(transfer.getAmountPaise());
            response.setStatus(transfer.getStatus());
            response.setCreatedAt(transfer.getCreatedAt());

            return response;
        }).toList();
    }
}
