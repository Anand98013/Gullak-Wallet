package com.gullak.wallet.repository;

import com.gullak.wallet.entity.Account;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;

@ApplicationScoped
public class AccountRepository implements PanacheRepository<Account> {

    public Account findByAccountNumberForUpdate(String accountNumber) {
        return find("accountNumber", accountNumber)
                .withLock(LockModeType.PESSIMISTIC_WRITE)
                .firstResult();
    }

    public boolean accountNumberExists(String accountNumber){
        return count("accountNumber", accountNumber) > 0;
    }

    public boolean ownerUsernameExists(String username){
        return count("ownerUsername", username) > 0;
    }
}
