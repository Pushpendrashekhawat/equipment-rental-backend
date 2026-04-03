package com.offleet.backend.common.settings.repositories;

import com.offleet.backend.common.settings.models.State;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StateRepository extends JpaRepository<State, Long> {
    State findByName(String name);
}
