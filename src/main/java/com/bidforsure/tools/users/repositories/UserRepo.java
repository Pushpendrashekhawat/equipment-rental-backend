package com.bidforsure.tools.users.repositories;

import com.bidforsure.tools.users.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User, Long> {
}
