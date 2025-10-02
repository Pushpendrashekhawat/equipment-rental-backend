package com.bidforsure.tools.settings.services;

import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.settings.models.State;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface LocationService {
    City getCityByName(String name);

    void addNewCity(City city);

    Page<City> getAllCity(int start, int size);

    State getStateByName(String name);

    void addNewState(State state);

    Page<State> getAllState(int start, int size);

    Page<City> getAllCityByState(long stateId,int start, int size);
}
