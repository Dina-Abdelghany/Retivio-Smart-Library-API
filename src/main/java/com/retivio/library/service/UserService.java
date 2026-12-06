package com.retivio.library.service;

import com.retivio.library.dto.request.CreateUserRequest;
import com.retivio.library.exception.ResourceNotFoundException;
import com.retivio.library.model.User;
import com.retivio.library.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User createUser(CreateUserRequest request) {
        User user = new User();
        user.setId("user-" + UUID.randomUUID());
        user.setName(request.name());
        user.setEmail(request.email());
        user.setAvatarUrl(request.avatarUrl() == null || request.avatarUrl().isBlank()
                ? "https://ui-avatars.com/api/?name=" + request.name().replace(" ", "+") + "&background=random"
                : request.avatarUrl());
        return userRepository.save(user);
    }
}
