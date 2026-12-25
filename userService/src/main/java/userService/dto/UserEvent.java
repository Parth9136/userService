package userService.dto;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Event envelope shared (by contract, not by library) with auth-service.
 * Always serialized in snake_case; password is never part of this contract.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UserEvent {

    private String eventId;
    private EventType eventType;
    private Instant occurredAt;
    private String userId;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private Long phoneNumber;
    private String profilePic;
}