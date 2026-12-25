package userService.mapper;

import org.springframework.stereotype.Component;
import userService.dto.UserCreateRequest;
import userService.dto.UserEvent;
import userService.dto.UserResponse;
import userService.dto.UserUpdateRequest;
import userService.entity.UserProfile;

@Component
public class UserMapper {

    public UserResponse toResponse(UserProfile entity) {
        return UserResponse.builder()
                .userId(entity.getUserId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .phoneNumber(entity.getPhoneNumber())
                .profilePic(entity.getProfilePic())
                .build();
    }

    public UserProfile toEntity(UserCreateRequest request, String userId) {
        return UserProfile.builder()
                .userId(userId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .profilePic(request.getProfilePic())
                .build();
    }

    public void applyUpdate(UserProfile entity, UserUpdateRequest request) {
        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setEmail(request.getEmail());
        entity.setPhoneNumber(request.getPhoneNumber());
        entity.setProfilePic(request.getProfilePic());
    }

    public UserProfile fromCreatedEvent(UserEvent event) {
        return UserProfile.builder()
                .userId(event.getUserId())
                .firstName(event.getFirstName())
                .lastName(event.getLastName())
                .email(event.getEmail())
                .phoneNumber(event.getPhoneNumber())
                .profilePic(event.getProfilePic())
                .build();
    }
}