package com.hush0k.traderlife.user.internal;

import com.hush0k.traderlife.shared.exception.AccountDeletedException;
import com.hush0k.traderlife.shared.exception.BadRequestException;
import com.hush0k.traderlife.shared.exception.ConflictException;
import com.hush0k.traderlife.shared.exception.NotFoundException;
import com.hush0k.traderlife.shared.exception.UserAlreadyDeletedException;
import com.hush0k.traderlife.shared.exception.UserNotDeletedException;
import com.hush0k.traderlife.user.UserApi;
import com.hush0k.traderlife.user.UserAuthDto;
import com.hush0k.traderlife.user.UserCreateDto;
import com.hush0k.traderlife.user.UserCreatedEvent;
import com.hush0k.traderlife.user.UserDeletedEvent;
import com.hush0k.traderlife.user.UserRestoredEvent;
import com.hush0k.traderlife.user.UserShortResponseDto;
import com.hush0k.traderlife.user.internal.dto.request.UserEmailUpdateDto;
import com.hush0k.traderlife.user.internal.dto.request.UserPasswordUpdateDto;
import com.hush0k.traderlife.user.internal.dto.request.UserUpdateDto;
import com.hush0k.traderlife.user.internal.dto.response.DeletedUserResponseDto;
import com.hush0k.traderlife.user.internal.dto.response.UserResponseDto;
import com.hush0k.traderlife.user.internal.enums.TraderRank;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService implements UserApi {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    private String dummyHash;

    @PostConstruct
    void initDummyHash() {
        dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        return userRepository.findByDeletedFalse(pageable).map(userMapper::toUserResponseDto);
    }

    @Override
    public UserResponseDto getUserById(UUID id) {
        return userMapper.toUserResponseDto(findActiveUserOrThrow(id));
    }

    public Page<DeletedUserResponseDto> getDeletedUsers(Pageable pageable) {
        return userRepository.findByDeletedTrue(pageable).map(userMapper::toDeletedUserResponseDto);
    }

    @Override
    @Transactional
    public UserShortResponseDto createUser(UserCreateDto dto) {
        if (userRepository.existsByUsernameIgnoreCase(dto.username())) {
            if (userRepository.userDeletedByUsername(dto.username())) {
                throw new AccountDeletedException(AccountDeletedException.USERNAME_DELETED,
                        "An account with this username was deleted. You can restore it");
            }
            throw new ConflictException("Username is already taken");
        }
        checkUsernameNotForeignEmail(dto.username(), null);
        if (userRepository.existsByEmailIgnoreCase(dto.email())) {
            if (userRepository.userDeletedByEmail(dto.email())) {
                throw new AccountDeletedException(AccountDeletedException.EMAIL_DELETED,
                        "An account with this email was deleted. You can restore it");
            }
            throw new ConflictException("Email is already registered");
        }

        User user = userMapper.toUser(dto);
        user.setHashedPassword(passwordEncoder.encode(dto.password()));
        user.setExperience(0);
        user.setTraderRank(TraderRank.BEGINNER);

        User saved = userRepository.save(user);

        eventPublisher.publishEvent(new UserCreatedEvent(saved.getId()));

        return userMapper.toUserShortResponseDto(saved);
    }

    @Override
    public Optional<UserAuthDto> authenticate(String login, String rawPassword) {
        Optional<User> found = userRepository.findByEmailIgnoreCase(login)
                .or(() -> userRepository.findByUsernameIgnoreCase(login));

        if (found.isEmpty()) {
            passwordEncoder.matches(rawPassword, dummyHash);
            return Optional.empty();
        }

        User user = found.get();
        if (user.getHashedPassword() == null) {
            passwordEncoder.matches(rawPassword, dummyHash);
            return Optional.empty();
        }
        if (!passwordEncoder.matches(rawPassword, user.getHashedPassword())) {
            return Optional.empty();
        }
        if (user.isDeleted()) {
            throw new AccountDeletedException(AccountDeletedException.ACCOUNT_DELETED,
                    "This account was deleted. You can restore it");
        }
        return Optional.of(new UserAuthDto(user.getId(), user.getUsername(), user.getEmail()));
    }

    @Override
    @Transactional
    public UserAuthDto findOrCreateGoogleUser(String googleSub, String email, String firstName, String lastName) {
        User user = userRepository.findByGoogleSub(googleSub).orElseGet(() -> {
            if (userRepository.existsByEmailIgnoreCase(email)) {
                throw new ConflictException("Email is already registered; log in with your password");
            }
            User newUser = userRepository.save(User.builder()
                    .username(generateUsername(email))
                    .email(email)
                    .googleSub(googleSub)
                    .firstName(firstName)
                    .lastName(lastName)
                    .experience(0)
                    .traderRank(TraderRank.BEGINNER)
                    .build());
            eventPublisher.publishEvent(new UserCreatedEvent(newUser.getId()));
            return newUser;
        });


        if (user.isDeleted()) {
            throw new AccountDeletedException(AccountDeletedException.ACCOUNT_DELETED,
                    "This account was deleted. You can restore it");
        }

        return new UserAuthDto(user.getId(), user.getUsername(), user.getEmail());
    }

    private String generateUsername(String email) {
        String base = email.substring(0, email.indexOf('@')).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "");
        if (base.length() < 3) {
            base = "user" + base;
        }
        base = base.substring(0, Math.min(base.length(), 40));
        String candidate = base;
        while (userRepository.existsByUsernameIgnoreCase(candidate)) {
            candidate = base + ThreadLocalRandom.current().nextInt(1000, 10000);
        }
        return candidate;
    }

    private void checkUsernameNotForeignEmail(String username, UUID selfId) {
        boolean clash = userRepository.findByEmailIgnoreCase(username)
                .filter(other -> !other.getId().equals(selfId))
                .isPresent();
        if (clash) {
            throw new ConflictException("Username is already taken");
        }
    }

    @Transactional
    public UserResponseDto updateUser(UUID id, UserUpdateDto dto) {
        User user = findActiveUserOrThrow(id);

        if (!user.getUsername().equalsIgnoreCase(dto.username())) {
            if (userRepository.existsByUsernameIgnoreCase(dto.username())) {
                throw new ConflictException("Username is already taken");
            }
            checkUsernameNotForeignEmail(dto.username(), id);
        }

        userMapper.updateUserFromDto(dto, user);
        return userMapper.toUserResponseDto(userRepository.save(user));
    }

    @Transactional
    public UserResponseDto changeEmail(UUID id, UserEmailUpdateDto dto) {
        User user = findActiveUserOrThrow(id);

        if (!user.getEmail().equalsIgnoreCase(dto.email()) && userRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new ConflictException("Email is already registered");
        }

        if (!user.getEmail().equalsIgnoreCase(dto.email())
                && userRepository.findByUsernameIgnoreCase(dto.email())
                        .filter(other -> !other.getId().equals(id)).isPresent()) {
            throw new ConflictException("Email is already registered");
        }

        user.setEmail(dto.email());
        return userMapper.toUserResponseDto(userRepository.save(user));
    }

    @Transactional
    public void changePassword(UUID id, UserPasswordUpdateDto dto) {
        User user = findActiveUserOrThrow(id);

        if (!passwordEncoder.matches(dto.oldPassword(), user.getHashedPassword())) {
            throw new BadRequestException("Old password is incorrect");
        }

        user.setHashedPassword(passwordEncoder.encode(dto.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public UserResponseDto restoreUser(UUID id) {
        User user = findUserOrThrow(id);

        if (!user.isDeleted()) {
            throw new UserNotDeletedException("User is not deleted");
        }

        user.setDeleted(false);
        user.setDeletedAt(null);

        eventPublisher.publishEvent(new UserRestoredEvent(user.getId()));
        return userMapper.toUserResponseDto(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(UUID id) {
        User user = findUserOrThrow(id);

        if (user.isDeleted()) {
            throw new UserAlreadyDeletedException("User is already deleted");
        }

        user.setDeleted(true);
        user.setDeletedAt(Instant.now());
        userRepository.save(user);
        eventPublisher.publishEvent(new UserDeletedEvent(id));
    }

    private User findActiveUserOrThrow(UUID id) {
        User user = findUserOrThrow(id);
        if (user.isDeleted()) {
            throw new NotFoundException("User", id);
        }
        return user;
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User", id));
    }

}
