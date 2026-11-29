package com.gullak.wallet.service;

import com.gullak.wallet.dto.TransferRequest;
import com.gullak.wallet.entity.TransferAudit;
import com.gullak.wallet.repository.TransferAuditRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;

@ApplicationScoped
public class TransferAuditService {

    @Inject
    TransferAuditRepository transferAuditRepository;

    public void recordSuccess(Long transferId, TransferRequest request) {

        TransferAudit audit = new TransferAudit();

        audit.setTransferId(transferId);
        audit.setStatus("SUCCESS");
        audit.setFromAccountNumber(request.getFromAccountNumber());
        audit.setToAccountNumber(request.getToAccountNumber());
        audit.setAmountPaise(request.getAmountPaise());
        audit.setFailureReason(null);
        audit.setCreatedAt(OffsetDateTime.now());

        transferAuditRepository.persist(audit);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void recordFailure(TransferRequest request, String reason) {

        TransferAudit audit = new TransferAudit();

        audit.setTransferId(null);
        audit.setStatus("FAILED");
        audit.setFromAccountNumber(request.getFromAccountNumber());
        audit.setToAccountNumber(request.getToAccountNumber());
        audit.setAmountPaise(request.getAmountPaise());
        audit.setFailureReason(reason);
        audit.setCreatedAt(OffsetDateTime.now());

        transferAuditRepository.persist(audit);
    }
}