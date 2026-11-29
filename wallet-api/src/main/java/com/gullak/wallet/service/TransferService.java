package com.gullak.wallet.service;

import com.gullak.wallet.dto.*;
import com.gullak.wallet.entity.*;
import com.gullak.wallet.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.time.OffsetDateTime;
import java.util.UUID;

@ApplicationScoped
public class TransferService {

    @Inject
    AccountRepository accountRepository;

    @Inject
    TransferAuditService transferAuditService;

    @Inject
    TransferRepository transferRepository;

    @Transactional
    public TransferResponse transfer(TransferRequest request, AuthenticatedUser user){
        String fromAccountNumber = request.getFromAccountNumber();
        String toAccountNumber = request.getToAccountNumber();

        if (fromAccountNumber.equals(toAccountNumber)) {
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

        if(sender == null){
            throw new WebApplicationException("Sender account not found", 404);
        }
        if(receiver == null){
            throw new WebApplicationException("Receiver account not found", 404);
        }

        if(user.getRole().equals("customer") && !sender.getOwnerUsername().equals(user.getUsername())){
            throw new WebApplicationException("You are not authorize to transfer from this account", 403);
        }

        if(sender.getBalancePaise() < request.getAmountPaise()){
            throw new WebApplicationException("Insufficient balance", 400);
        }
        long senderNewBalance = sender.getBalancePaise() - request.getAmountPaise();
        long receiverNewBalance = receiver.getBalancePaise() + request.getAmountPaise();

        sender.setBalancePaise(senderNewBalance);
        receiver.setBalancePaise(receiverNewBalance);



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

        TransferResponse response = new TransferResponse();

        response.setTransferId(transfer.getId());
        response.setFromAccountNumber(sender.getAccountNumber());
        response.setToAccountNumber(receiver.getAccountNumber());
        response.setAmountPaise(transfer.getAmountPaise());
        response.setStatus(transfer.getStatus());
        response.setCreatedAt(transfer.getCreatedAt());

        return response;

    }



}
