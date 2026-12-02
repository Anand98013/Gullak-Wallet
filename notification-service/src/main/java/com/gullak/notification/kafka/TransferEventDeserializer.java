package com.gullak.notification.kafka;

import com.gullak.notification.dto.TransferEvent;
import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;

public class TransferEventDeserializer extends ObjectMapperDeserializer<TransferEvent> {

    public TransferEventDeserializer(){
        super(TransferEvent.class);
    }
}
