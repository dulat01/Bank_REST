package com.example.bankcards.service;

import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(String search, Boolean enabled, Pageable pageable) {
        log.info("Getting all users with search: {}, enabled: {}", search, enabled);
        
        Specification<User> spec = Specification.where(null);
        
        if (search != null && !search.trim().isEmpty()) {
            spec = spec.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.or(
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("username")), 
                                               "%" + search.toLowerCase() + "%"),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), 
                                               "%" + search.toLowerCase() + "%"),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), 
                                               "%" + search.toLowerCase() + "%"),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), 
                                               "%" + search.toLowerCase() + "%")
                    )
            );
        }
        
        if (enabled != null) {
            spec = spec.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("enabled"), enabled));
        }
        
        Page<User> users = userRepository.findAll(spec, pageable);
        
        return PageResponse.<UserResponse>builder()
                .content(users.getContent().stream()
                        .map(this::convertToUserResponse)
                        .toList())
                .pageNumber(users.getNumber())
                .pageSize(users.getSize())
                .totalElements(users.getTotalElements())
                .totalPages(users.getTotalPages())
                .first(users.isFirst())
                .last(users.isLast())
                .hasNext(users.hasNext())
                .hasPrevious(users.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        log.info("Getting user by ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь", userId));
        
        return convertToUserResponse(user);
    }

    public UserResponse updateUserStatus(Long userId, boolean enabled) {
        log.info("Updating user {} status to: {}", userId, enabled);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь", userId));
        
        user.setEnabled(enabled);
        user.setUpdatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);
        
        log.info("User {} status updated successfully", userId);
        
        return convertToUserResponse(savedUser);
    }

    public void deleteUser(Long userId) {
        log.info("Deleting user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь", userId));
        
        // Проверяем, что у пользователя нет активных карт
        if (!user.getCards().isEmpty()) {
            throw new IllegalStateException("Невозможно удалить пользователя с активными картами");
        }
        
        userRepository.delete(user);
        
        log.info("User {} deleted successfully", userId);
    }

    private UserResponse convertToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
