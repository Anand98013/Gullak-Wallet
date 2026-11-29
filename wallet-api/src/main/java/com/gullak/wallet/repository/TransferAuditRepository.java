package com.gullak.wallet.repository;

import com.gullak.wallet.entity.TransferAudit;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class TransferAuditRepository implements PanacheRepository<TransferAudit> {

    public List<TransferAudit> findAccountStatement(String accountNumber) {
        return find(
                "fromAccountNumber = ?1 OR toAccountNumber = ?1 ORDER BY createdAt DESC",
                accountNumber
        ).list();
    }
}

