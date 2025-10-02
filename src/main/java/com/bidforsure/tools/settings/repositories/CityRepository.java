package com.bidforsure.tools.settings.repositories;

import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.settings.models.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByStateId(Long stateId);

    City findByName(String name);

    Page<City> findAllByState(State state, Pageable pageable);
}
