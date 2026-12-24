package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.RoleUpdateRequest;
import com.example.lumiBackendApi.dto.UserRequest;
import com.example.lumiBackendApi.dto.UserResponse;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.security.Authorization;
import com.example.lumiBackendApi.service.UserDataService;
import com.example.lumiBackendApi.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * User management is admin-only. Regular users never reach these routes.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserDataService userDataService;

    public UserController(UserService userService, UserDataService userDataService) {
        this.userService = userService;
        this.userDataService = userDataService;
    }

    // CREATE USER
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            HttpServletRequest request,
            @Valid @RequestBody UserRequest body) {

        Authorization.requireAdmin(request);

        UserResponse response = userService.createUser(body);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL USERS
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(
            HttpServletRequest request) {

        Authorization.requireAdmin(request);

        return ResponseEntity.ok(userService.getAllUsers());
    }

    // GET USER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            HttpServletRequest request,
            @PathVariable Long id) {

        Authorization.requireAdmin(request);

        return ResponseEntity.ok(userService.getUserById(id));
    }

    // UPDATE USER
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody UserRequest body) {

        Authorization.requireAdmin(request);

        return ResponseEntity.ok(
                userService.updateUser(id, body)
        );
    }

    // CHANGE ROLE (USER / MODERATOR / ADMIN)
    @PatchMapping("/{id}/role")
    public ResponseEntity<UserResponse> updateRole(
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody RoleUpdateRequest body) {

        Authorization.requireAdmin(request);

        return ResponseEntity.ok(
                userService.updateRole(id, body.role())
        );
    }

    // DELETE USER
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            HttpServletRequest request,
            @PathVariable Long id) {

        Authorization.requireAdmin(request);

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me/data")
    public ResponseEntity<Void> clearMyData(HttpServletRequest request) {
        AuthUser user = Authorization.require(request);
        userDataService.clearUserData(user.id(), user.firebaseUid());
        return ResponseEntity.noContent().build();
    }
}
