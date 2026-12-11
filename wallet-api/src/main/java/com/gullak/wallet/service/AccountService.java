package com.gullak.wallet.service;

import com.gullak.wallet.dto.AccountResponse;
import com.gullak.wallet.dto.CreateAccountRequest;
import com.gullak.wallet.entity.Account;
import com.gullak.wallet.repository.AccountRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import org.jboss.logging.Logger;

import java.security.SecureRandom;
@ApplicationScoped
public class AccountService {

    private static final Logger LOG = Logger.getLogger(AccountService.class);

    @Inject
    AccountRepository accountRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    private AccountResponse mapToResponse(Account account) {

        AccountResponse response = new AccountResponse();
        response.setAccountId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setName(account.getName());
        response.setBalancePaise(account.getBalancePaise());
        response.setOwnerUsername(account.getOwnerUsername());

        return response;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request, String username) {

        LOG.infof("[ACCOUNT CREATE INITIATED] User: %s | Name: %s | Starting Balance: %s paise",
                username, request.getName(), request.getStartingBalance());

        if (accountRepository.ownerUsernameExists(username)) {

            LOG.warnf("[ACCOUNT CREATE REJECTED] User: %s | Reason: Account already exists",
                    username);

            throw new WebApplicationException("An account already exists for this user", 409);
        }

        String accountNumber = generateUniqueAccountNumber();

        LOG.debugf("[ACCOUNT NUMBER GENERATED] User: %s | Account: %s",
                username, accountNumber);

        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setName(request.getName());
        account.setBalancePaise(request.getStartingBalance());
        account.setOwnerUsername(username);

        accountRepository.persist(account);

        LOG.infof("[ACCOUNT CREATED] User: %s | Account Number: %s | Balance: %s paise",
                username, accountNumber, account.getBalancePaise());

        return mapToResponse(account);
    }


    public AccountResponse getAccountById(Long accountId, String requesterUsername, boolean isAdmin) {

        LOG.infof("[ACCOUNT FETCH INITIATED] User: %s | Account ID: %s | Admin: %s",
                requesterUsername, accountId, isAdmin);

        Account account = accountRepository.findById(accountId);

        if (account == null) {

            LOG.warnf("[ACCOUNT FETCH FAILED] User: %s | Account ID: %s | Reason: Account not found",
                    requesterUsername, accountId);

            throw new NotFoundException("Account not found");
        }
        if (!isAdmin && !account.getOwnerUsername().equals(requesterUsername)) {

            LOG.warnf("[ACCOUNT ACCESS DENIED] Requester: %s | Account ID: %s | Owner: %s",
                    requesterUsername, accountId, account.getOwnerUsername());

            throw new ForbiddenException("You are not allowed to access this account");
        }

        LOG.infof("[ACCOUNT FETCH SUCCESS] Requester: %s | Account ID: %s | Owner: %s",
                requesterUsername, accountId, account.getOwnerUsername());

        return mapToResponse(account);
    }

    private String generateUniqueAccountNumber(){
        for (int attemp = 0; attemp < 5; attemp++){
            String accountNumber = generateAccountNumber();

            if(!accountRepository.accountNumberExists(accountNumber)){
                return accountNumber;
            }
        }

        LOG.error("Failed to generate a unique account number after 5 attempts");

        throw new WebApplicationException("Unable to generate a unique account number. Please try again.", 500);
    }

    private String generateAccountNumber(){
        StringBuilder accountNumber = new StringBuilder(16);
        accountNumber.append(secureRandom.nextInt(9)+1);

        for(int i = 1; i<16; i++){
            accountNumber.append(secureRandom.nextInt(10));
        }
        return accountNumber.toString();

    }
}