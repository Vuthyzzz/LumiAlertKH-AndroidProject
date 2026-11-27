package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.UserRequest;
import com.example.lumiBackendApi.dto.UserResponse;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Create User
    public UserResponse createUser(UserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User(
                request.name(),
                request.email(),
                request.age()
        );

        User savedUser = userRepository.save(user);

        return convertToResponse(savedUser);
    }

    // Get All Users
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get User By ID
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        return convertToResponse(user);
    }

    // Update User
    public UserResponse updateUser(Long id, UserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        if (!user.getEmail().equalsIgnoreCase(request.email())
                && userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setName(request.name());
        user.setEmail(request.email());
        user.setAge(request.age());

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // Delete User
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        userRepository.delete(user);
    }

    // Change a user's role (admin only, enforced in the controller)
    public UserResponse updateRole(Long id, com.example.lumiBackendApi.entity.UserRole role) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        user.setRole(role);

        return convertToResponse(userRepository.save(user));
    }

    // Convert Entity to Response DTO
    private UserResponse convertToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getRole().name(),
                user.getPhotoUrl()
        );
    }
}
