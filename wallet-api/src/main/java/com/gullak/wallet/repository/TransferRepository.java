package com.gullak.wallet.repository;

import com.gullak.wallet.entity.Transfer;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;


@ApplicationScoped
public class TransferRepository implements PanacheRepository<Transfer> {


    public List<Transfer> findAccountStatement(String accountNumber) {
        return find(
                "fromAccountNumber = ?1 OR toAccountNumber = ?1 ORDER BY createdAt DESC",
                accountNumber
        ).list();
    }
}

