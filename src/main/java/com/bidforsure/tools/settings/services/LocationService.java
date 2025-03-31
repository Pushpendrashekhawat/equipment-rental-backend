package com.bidforsure.tools.settings.services;

import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.settings.models.State;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface LocationService {
    City getCityByName(String name);

    void addNewCity(City city);

    List<City> getAllCity();

    State getStateByName(String name);

    void addNewState(State state);

    List<State> getAllState();

    List<City> getAllCityByState(long stateId);
}
