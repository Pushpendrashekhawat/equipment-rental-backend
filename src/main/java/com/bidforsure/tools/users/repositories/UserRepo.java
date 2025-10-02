package com.bidforsure.tools.users.repositories;

import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

public interface UserRepo extends JpaRepository<User, Long> {
    User findByEmail(String username);

    Page<User> findAllByRole(UserRole userRole, Pageable pageable);
}
