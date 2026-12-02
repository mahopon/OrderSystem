package com.tcyao.OrderingSystem.identity.messaging.handler;

import com.tcyao.OrderingSystem.identity.messaging.event.UserRegisteredEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Receives the user-registered domain event after the creating transaction commits.
 *
 * <p>TODO: forward the event to RabbitMQ once the messaging configuration lands.
 */
@Component
@Slf4j
public class UserRegisteredHandler {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(UserRegisteredEvent event) {
        log.debug("User registered: {}", event.userId());
    }
}
