package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByPhoneNumber(String phoneNumber);

    Optional<User> findByFirebaseUid(String firebaseUid);

    boolean existsByEmail(String email);

    long countByRole(UserRole role);

    List<User> findByRoleIn(Collection<UserRole> roles);
}
