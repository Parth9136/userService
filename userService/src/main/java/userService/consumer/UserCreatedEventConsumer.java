package userService.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import userService.dto.UserEvent;
import userService.service.UserService;

/**
 * Kafka consumer delegates to UserService only; never touches UserRepository.
 * Offsets are committed by Spring Kafka after successful processing;
 * poison messages go to <topic>.dlt via DefaultErrorHandler.
 */
@Component
public class UserCreatedEventConsumer {

    private final UserService userService;

    public UserCreatedEventConsumer(UserService userService) {
        this.userService = userService;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.user-created}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void onUserCreated(UserEvent event) {
        userService.handleUserCreatedEvent(event);
    }
}