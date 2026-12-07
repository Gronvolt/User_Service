package org.example.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserEventProducer {

    private final KafkaTemplate<String, UserEvent> template;

    public UserEventProducer(KafkaTemplate<String, UserEvent> template) {
        this.template = template;
    }

    public void send(UserEvent event) {
        template.send("user-events", event);
    }
}