package com.banking.transaction.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;

import org.springframework.stereotype.Component;

import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class TransactionEventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionEventPublisher.class);

    private static final String TOPIC = "transaction.created";

    private final KafkaTemplate<String, TransactionCreatedEvent>
            kafkaTemplate;

    public TransactionEventPublisher(
            KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void publishTransactionCreated(
            TransactionCreatedEvent event) {

        kafkaTemplate.send(
                TOPIC,
                event.accountId(),
                event
        ).whenComplete((result, exception) -> {

            if (exception != null) {

                log.error(
                        "Failed to publish transaction event: {}",
                        event.transactionId(),
                        exception
                );

            } else {

                log.info(
                        "Transaction event published successfully. TransactionId: {}, Topic: {}, Partition: {}",
                        event.transactionId(),
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition()
                );
            }
        });
    }
}
