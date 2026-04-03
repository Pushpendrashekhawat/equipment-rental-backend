package com.offleet.backend.common.users.repositories;

import com.offleet.backend.common.users.models.User;
import com.offleet.backend.common.users.models.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.Set;

public interface UserRepo extends JpaRepository<User, Long> {
    User findByEmail(String username);
    Optional<User> getUserByPhoneNumber(String phoneNumber);

    Page<User> findAllByRole(UserRole userRole, Pageable pageable);
}
