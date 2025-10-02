package com.bidforsure.tools.settings.repositories;

import com.bidforsure.tools.settings.models.State;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StateRepository extends JpaRepository<State, Long> {
    State findByName(String name);
}
