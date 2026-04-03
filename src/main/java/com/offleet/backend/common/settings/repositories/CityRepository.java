package com.offleet.backend.common.settings.repositories;

import com.offleet.backend.common.settings.models.City;
import com.offleet.backend.common.settings.models.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByStateId(Long stateId);

    City findByName(String name);

    Page<City> findAllByState(State state, Pageable pageable);
}
