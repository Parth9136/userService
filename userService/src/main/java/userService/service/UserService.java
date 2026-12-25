package userService.service;

import userService.dto.UserCreateRequest;
import userService.dto.UserEvent;
import userService.dto.UserResponse;
import userService.dto.UserUpdateRequest;

import java.util.List;

public interface UserService {

    UserResponse createUser(UserCreateRequest request);

    UserResponse getUserById(String userId);

    List<UserResponse> getAllUsers();

    UserResponse updateUser(String userId, UserUpdateRequest request);

    void deleteUser(String userId);

    /** Called only by the Kafka consumer; idempotent. */
    void handleUserCreatedEvent(UserEvent event);
}