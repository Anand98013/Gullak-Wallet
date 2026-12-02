package com.gullak.wallet.service;

import com.gullak.wallet.dto.TransferEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import jakarta.enterprise.event.Event;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;


@ApplicationScoped
public class TransferEventProducer {

    @Inject
    Event<TransferEvent> transferEventEvent;

    @Inject
    @Channel("transfer-out")
    Emitter<TransferEvent> emitter;

    public void publishAfterCommit(TransferEvent event){
        transferEventEvent.fire(event);
    }

    void setToKafka(
            @Observes(during = TransactionPhase.AFTER_SUCCESS)
            TransferEvent event){

        emitter.send(event);
    }
}
