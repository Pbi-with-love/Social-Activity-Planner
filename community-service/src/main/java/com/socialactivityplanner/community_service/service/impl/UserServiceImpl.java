package com.socialactivityplanner.community_service.service.impl;

import com.socialactivityplanner.community_service.dto.request.UserCreateRequest;
import com.socialactivityplanner.community_service.dto.request.UserUpdateRequest;
import com.socialactivityplanner.community_service.dto.response.UserResponse;
import com.socialactivityplanner.community_service.entity.User;
import com.socialactivityplanner.community_service.exception.DuplicateResourceException;
import com.socialactivityplanner.community_service.exception.ErrorCode;
import com.socialactivityplanner.community_service.mapper.UserMapper;
import com.socialactivityplanner.community_service.repository.UserRepository;
import com.socialactivityplanner.community_service.service.UserService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  // --- POST /api/v1/users ---
  @Override
  @Transactional
  public UserResponse createUser(UserCreateRequest request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new DuplicateResourceException(ErrorCode.EMAIL_TAKEN, "Email already in use");
    }
    if (userRepository.existsByUserName(request.userName())) {
      throw new DuplicateResourceException(ErrorCode.USERNAME_TAKEN, "Username already taken");
    }

    User user =
        new User(request.userName(), request.email(), passwordEncoder.encode(request.password()));

    return UserMapper.toResponse(userRepository.save(user));
  }

  // --- GET /api/v1/users/me ---

  @Override
  public UserResponse getCurrentUser(UUID userId) {
    User user = userRepository.getByIdOrThrow(userId);
    return UserMapper.toResponse(user);
  }

  // --- PATCH /api/v1/users/me ---

  @Override
  @Transactional
  public UserResponse updateUserByUserId(UUID userId, UserUpdateRequest request) {
    User user = userRepository.getByIdOrThrow(userId);

    if (request.email() != null
        && !user.getEmail().equals(request.email())
        && userRepository.existsByEmail(request.email())) {
      throw new DuplicateResourceException(ErrorCode.EMAIL_TAKEN, "Email already in use");
    }
    if (request.userName() != null
        && !user.getUserName().equals(request.userName())
        && userRepository.existsByUserName(request.userName())) {
      throw new DuplicateResourceException(ErrorCode.USERNAME_TAKEN, "Username already taken");
    }

    user.updateProfile(request.userName(), request.email());

    return UserMapper.toResponse(user);
  }
}
