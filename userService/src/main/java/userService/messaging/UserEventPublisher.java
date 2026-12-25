package userService.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import userService.dto.EventType;
import userService.dto.UserEvent;

/**
 * Kafka gateway. Only the service layer calls this component;
 * it never touches a repository.
 */
@Component
public class UserEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    private final String topic;

    public UserEventPublisher(
            KafkaTemplate<String, UserEvent> kafkaTemplate,
            @Value("${app.kafka.topic.profile-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(UserEvent event, EventType eventType) {
        event.setEventType(eventType);
        Message<UserEvent> message = MessageBuilder.withPayload(event)
                .setHeader(KafkaHeaders.TOPIC, topic)
                .setHeader(KafkaHeaders.KEY, event.getUserId())
                .setHeader("eventType", eventType.name())
                .setHeader("eventVersion", "1")
                .build();

        kafkaTemplate.send(message).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish {} for {}", eventType, event.getUserId(), ex);
            } else {
                log.info("Published {} for {} to {} @{}", eventType, event.getUserId(),
                        result.getRecordMetadata().topic(), result.getRecordMetadata().offset());
            }
        });
    }
}