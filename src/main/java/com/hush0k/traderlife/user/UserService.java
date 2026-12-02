package com.hush0k.traderlife.user;

import com.hush0k.traderlife.shared.exception.BadRequestException;
import com.hush0k.traderlife.shared.exception.ConflictException;
import com.hush0k.traderlife.shared.exception.NotFoundException;
import com.hush0k.traderlife.user.dto.request.UserCreateDto;
import com.hush0k.traderlife.user.dto.request.UserEmailUpdateDto;
import com.hush0k.traderlife.user.dto.request.UserPasswordUpdateDto;
import com.hush0k.traderlife.user.dto.request.UserUpdateDto;
import com.hush0k.traderlife.user.dto.response.UserResponseDto;
import com.hush0k.traderlife.user.enums.TraderRank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toUserResponseDto);
    }

    public UserResponseDto getUserById(UUID id) {
        return userMapper.toUserResponseDto(findUserOrThrow(id));
    }

    @Transactional
    public UserResponseDto createUser(UserCreateDto dto) {
        if (userRepository.existsByUsername(dto.username())) {
            throw new ConflictException("Username is already taken");
        }
        if (userRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new ConflictException("Email is already registered");
        }

        User user = userMapper.toUser(dto);
        user.setHashedPassword(passwordEncoder.encode(dto.password()));
        user.setExperience(0);
        user.setTraderRank(TraderRank.BEGINNER);

        return userMapper.toUserResponseDto(userRepository.save(user));
    }

    @Transactional
    public UserResponseDto updateUser(UUID id, UserUpdateDto dto) {
        User user = findUserOrThrow(id);

        if (!user.getUsername().equals(dto.username()) && userRepository.existsByUsername(dto.username())) {
            throw new ConflictException("Username is already taken");
        }

        userMapper.updateUserFromDto(dto, user);
        return userMapper.toUserResponseDto(userRepository.save(user));
    }

    @Transactional
    public UserResponseDto changeEmail(UUID id, UserEmailUpdateDto dto) {
        User user = findUserOrThrow(id);

        if (!user.getEmail().equalsIgnoreCase(dto.email()) && userRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new ConflictException("Email is already registered");
        }

        user.setEmail(dto.email());
        return userMapper.toUserResponseDto(userRepository.save(user));
    }

    @Transactional
    public void changePassword(UUID id, UserPasswordUpdateDto dto) {
        User user = findUserOrThrow(id);

        if (!passwordEncoder.matches(dto.oldPassword(), user.getHashedPassword())) {
            throw new BadRequestException("Old password is incorrect");
        }

        user.setHashedPassword(passwordEncoder.encode(dto.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void deleteUser(UUID id) {
        userRepository.delete(findUserOrThrow(id));
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User", id));
    }

}
