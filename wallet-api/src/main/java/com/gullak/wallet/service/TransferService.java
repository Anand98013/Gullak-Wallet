package com.gullak.wallet.service;

import com.gullak.wallet.dto.*;
import com.gullak.wallet.entity.*;
import com.gullak.wallet.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.jboss.logging.Logger;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

@ApplicationScoped
public class TransferService {

    private static final Logger LOG = Logger.getLogger(TransferService.class);

    @Inject
    AccountRepository accountRepository;

    @Inject
    TransferAuditService transferAuditService;

    @Inject
    TransferRepository transferRepository;

    @Inject
    TransferEventProducer transferEventProducer;

    @Inject
    MeterRegistry meterRegistry;


    @Transactional
    public TransferResponse transfer(TransferRequest request, AuthenticatedUser user){

        Timer.Sample sample = Timer.start(meterRegistry);

        try {

        String fromAccountNumber = request.getFromAccountNumber();
        String toAccountNumber = request.getToAccountNumber();
        long amount = request.getAmountPaise();

        LOG.infof(
                "[TRANSFER INITIATED] User: %s | Role: %s | From: %s | To: %s | Amount: Rs.%s",
                user.getUsername(), user.getRole(),
                fromAccountNumber, toAccountNumber,
                BigDecimal.valueOf(amount, 2)
        );

        if (fromAccountNumber.equals(toAccountNumber)) {
            LOG.warnf("[TRANSFER REJECTED] User: %s | Reason: Same sender and receiver account | Account: %s",
                    user.getUsername(), fromAccountNumber);

            throw new WebApplicationException(
                    "Sender and receiver accounts cannot be the same", 400);
        }

        Account sender;
        Account receiver;

        if(fromAccountNumber.compareTo(toAccountNumber) < 0){
            sender = accountRepository.findByAccountNumberForUpdate(fromAccountNumber);
            receiver = accountRepository.findByAccountNumberForUpdate(toAccountNumber);
        }
        else {
            receiver = accountRepository.findByAccountNumberForUpdate(toAccountNumber);
            sender = accountRepository.findByAccountNumberForUpdate(fromAccountNumber);
        }

        if (sender == null) {
            LOG.warnf("[TRANSFER FAILED] User: %s | Sender account not found: %s",
                    user.getUsername(), fromAccountNumber);
            throw new WebApplicationException("Sender account not found", 404);
        }

        if (receiver == null) {
            LOG.warnf("[TRANSFER FAILED] User: %s | Receiver account not found: %s",
                    user.getUsername(), toAccountNumber);
            throw new WebApplicationException("Receiver account not found", 404);
        }

        if (user.getRole().equals("customer") && !sender.getOwnerUsername().equals(user.getUsername())) {
            LOG.warnf(
                    "[TRANSFER REJECTED] User: %s | Unauthorized sender account: %s | Account Owner: %s",
                    user.getUsername(), sender.getAccountNumber(),
                    sender.getOwnerUsername()
            );

            throw new WebApplicationException(
                    "You are not authorize to transfer from this account", 403);
        }

        LOG.infof(
                "[TRANSFER VALIDATED] User: %s | Sender: %s (%s) | Receiver: %s (%s)",
                user.getUsername(),
                sender.getAccountNumber(), sender.getOwnerUsername(),
                receiver.getAccountNumber(), receiver.getOwnerUsername()
        );

        if (sender.getBalancePaise() < amount) {
            LOG.warnf(
                    "[TRANSFER FAILED] User: %s | From: %s | To: %s | Amount: Rs.%s | Reason: Insufficient balance",
                    user.getUsername(), fromAccountNumber, toAccountNumber,
                    BigDecimal.valueOf(amount, 2)
            );

            throw new WebApplicationException("Insufficient balance", 400);
        }

        LOG.infof(
                "[BALANCE CHECK PASSED] Account: %s | Available Balance: Rs.%s | Transfer Amount: Rs.%s",
                sender.getAccountNumber(),
                BigDecimal.valueOf(sender.getBalancePaise(), 2),
                BigDecimal.valueOf(amount, 2)
        );

        long senderNewBalance = sender.getBalancePaise() - request.getAmountPaise();
        long receiverNewBalance = receiver.getBalancePaise() + request.getAmountPaise();

        sender.setBalancePaise(senderNewBalance);
        receiver.setBalancePaise(receiverNewBalance);

        LOG.infof(
                "[BALANCE UPDATED] Sender: %s | New Balance: Rs.%s | Receiver: %s | New Balance: Rs.%s",
                sender.getAccountNumber(),
                BigDecimal.valueOf(senderNewBalance, 2),
                receiver.getAccountNumber(),
                BigDecimal.valueOf(receiverNewBalance, 2)
        );

        Transfer transfer = new Transfer();

        transfer.setRequestId(UUID.randomUUID());
        transfer.setFromAccountNumber(sender.getAccountNumber());
        transfer.setToAccountNumber(receiver.getAccountNumber());
        transfer.setAmountPaise(request.getAmountPaise());
        transfer.setStatus("SUCCESS");
        OffsetDateTime now = OffsetDateTime.now();
        transfer.setCreatedAt(now);

        transferRepository.persist(transfer);
        transferAuditService.recordSuccess(
                transfer.getId(),
                request
        );

        LOG.infof(
                "[TRANSFER COMPLETED] Transfer ID: %d | User: %s | From: %s (%s) | To: %s (%s) | Amount: Rs.%s | Status: SUCCESS",
                transfer.getId(),
                user.getUsername(),
                sender.getAccountNumber(), sender.getOwnerUsername(),
                receiver.getAccountNumber(), receiver.getOwnerUsername(),
                BigDecimal.valueOf(amount, 2)
        );

        TransferEvent event = new TransferEvent();

        event.setTransferId(transfer.getId());
        event.setSenderUsername(sender.getOwnerUsername());
        event.setReceiverUsername(receiver.getOwnerUsername());
        event.setSenderName(sender.getName());
        event.setReceiverName(receiver.getName());
        event.setAmount(
                BigDecimal.valueOf(transfer.getAmountPaise(), 2)
        );

        transferEventProducer.publishAfterCommit(event);

        LOG.infof(
                "[TRANSFER EVENT REGISTERED] Transfer ID: %d | Sender: %s | Receiver: %s",
                transfer.getId(), sender.getOwnerUsername(),
                receiver.getOwnerUsername()
        );

        TransferResponse response = new TransferResponse();

        response.setTransferId(transfer.getId());
        response.setFromAccountNumber(sender.getAccountNumber());
        response.setToAccountNumber(receiver.getAccountNumber());
        response.setAmountPaise(transfer.getAmountPaise());
        response.setStatus(transfer.getStatus());
        response.setCreatedAt(transfer.getCreatedAt());

        meterRegistry.counter("gullak_transfers_success").increment();

        return response;

        } catch (RuntimeException e) {

            meterRegistry.counter("gullak_transfers_failed").increment();
            throw e;

        } finally {

            sample.stop(meterRegistry.timer("gullak_transfer_processing"));
        }

    }

}
