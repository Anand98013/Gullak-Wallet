package com.gullak.wallet.service;

import com.gullak.wallet.dto.AccountStatementResponse;
import com.gullak.wallet.entity.Account;
import com.gullak.wallet.entity.TransferAudit;
import com.gullak.wallet.repository.AccountRepository;
import com.gullak.wallet.repository.TransferAuditRepository;
import com.gullak.wallet.dto.AuthenticatedUser;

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
    TransferAuditRepository transferAuditRepository;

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

        List<TransferAudit> audits =
                transferAuditRepository.findAccountStatement(accountNumber);

        return audits.stream().map(audit -> {
                    AccountStatementResponse response =
                            new AccountStatementResponse();

                    response.setAuditId(audit.getId());
                    response.setTransferId(audit.getTransferId());
                    response.setFromAccountNumber(
                            audit.getFromAccountNumber());
                    response.setToAccountNumber(
                            audit.getToAccountNumber());
                    response.setAmountPaise(audit.getAmountPaise());
                    response.setStatus(audit.getStatus());
                    response.setFailureReason(
                            audit.getFailureReason());
                    response.setCreatedAt(audit.getCreatedAt());

                    return response;
                })
                .toList();
    }
}