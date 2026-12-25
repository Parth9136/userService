package userService.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import userService.dto.EventType;
import userService.dto.UserCreateRequest;
import userService.dto.UserEvent;
import userService.dto.UserResponse;
import userService.dto.UserUpdateRequest;
import userService.entity.UserProfile;
import userService.exception.EmailAlreadyExistsException;
import userService.exception.ResourceNotFoundException;
import userService.mapper.UserMapper;
import userService.messaging.UserEventPublisher;
import userService.repository.UserRepository;
import userService.service.UserService;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * The ONLY class in UserService that talks to UserRepository.
 * Controllers and the Kafka consumer both go through this service.
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserEventPublisher userEventPublisher;

    public UserServiceImpl(
            UserRepository userRepository,
            UserMapper userMapper,
            UserEventPublisher userEventPublisher) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.userEventPublisher = userEventPublisher;
    }

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        ensureEmailAvailable(request.getEmail(), null);

        String userId = UUID.randomUUID().toString();
        UserProfile saved = userRepository.save(userMapper.toEntity(request, userId));

        publishAfterCommit(buildEvent(saved, EventType.USER_CREATED, null), EventType.USER_CREATED);
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(String userId) {
        return userMapper.toResponse(findOrThrow(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse updateUser(String userId, UserUpdateRequest request) {
        UserProfile existing = findOrThrow(userId);
        ensureEmailAvailable(request.getEmail(), userId);

        userMapper.applyUpdate(existing, request);
        UserProfile saved = userRepository.save(existing);

        publishAfterCommit(buildEvent(saved, EventType.USER_UPDATED, null), EventType.USER_UPDATED);
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteUser(String userId) {
        UserProfile existing = findOrThrow(userId);
        userRepository.delete(existing);

        publishAfterCommit(buildEvent(existing, EventType.USER_DELETED, null), EventType.USER_DELETED);
    }

    @Override
    @Transactional
    public void handleUserCreatedEvent(UserEvent event) {
        if (event == null || event.getUserId() == null) {
            throw new IllegalArgumentException("User created event missing user_id");
        }
        // Idempotency: redelivery (at-least-once Kafka semantics) must not create duplicates.
        if (userRepository.existsById(event.getUserId())) {
            log.info("Ignoring duplicate USER_CREATED for {}", event.getUserId());
            return;
        }
        // If another user already owns this email, do not silently overwrite; send to DLT.
        if (event.getEmail() != null && userRepository.existsByEmail(event.getEmail())) {
            throw new EmailAlreadyExistsException("Email already in use: " + event.getEmail());
        }
        userRepository.save(userMapper.fromCreatedEvent(event));
        log.info("Created user profile from USER_CREATED event: {}", event.getUserId());
    }

    private UserProfile findOrThrow(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    private void ensureEmailAvailable(String email, String currentUserId) {
        userRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getUserId().equals(currentUserId)) {
                throw new EmailAlreadyExistsException("Email already in use: " + email);
            }
        });
    }

    private UserEvent buildEvent(UserProfile profile, EventType type, String username) {
        return UserEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(type)
                .occurredAt(Instant.now())
                .userId(profile.getUserId())
                .username(username)
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .email(profile.getEmail())
                .phoneNumber(profile.getPhoneNumber())
                .profilePic(profile.getProfilePic())
                .build();
    }

    /** Publish only after the DB transaction commits (no phantom events on rollback). */
    private void publishAfterCommit(UserEvent event, EventType type) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                userEventPublisher.publish(event, type);
            }
        });
    }
}