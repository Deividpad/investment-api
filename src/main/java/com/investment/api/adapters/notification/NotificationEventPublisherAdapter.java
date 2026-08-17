package com.investment.api.adapters.notification;

import com.investment.api.application.ports.out.NotificationEventPublisher;
import com.investment.api.application.result.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventPublisherAdapter implements NotificationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventPublisherAdapter.class);

    @Override
    public void publish(NotificationEvent event) {
        log.info("[QUEUE] Notification event published: {}", event);
    }
}