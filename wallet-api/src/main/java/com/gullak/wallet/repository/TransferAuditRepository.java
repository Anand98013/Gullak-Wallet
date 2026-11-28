package com.gullak.wallet.repository;

import com.gullak.wallet.entity.TransferAudit;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TransferAuditRepository implements PanacheRepository<TransferAudit> {
}
