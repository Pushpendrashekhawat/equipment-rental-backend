package com.bidforsure.tools.settings.services;

import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.settings.models.State;
import com.bidforsure.tools.settings.repositories.CityRepository;
import com.bidforsure.tools.settings.repositories.StateRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class LocationServiceImpl implements LocationService {
    private CityRepository cityRepository;
    private StateRepository stateRepository;

    @Override
    public City getCityByName(String name) {
        return this.cityRepository.findByName(name);
    }

    @Override
    public void addNewCity(City city) {
        this.cityRepository.save(city);
    }

    @Override
    public List<City> getAllCity() {
        return this.cityRepository.findAll();
    }

    @Override
    public State getStateByName(String name) {
        return this.stateRepository.findByName(name);
    }

    @Override
    public void addNewState(State state) {
        this.stateRepository.save(state);
    }

    @Override
    public List<State> getAllState() {
        return this.stateRepository.findAll();
    }

    @Override
    public List<City> getAllCityByState(long stateId) {
        return this.cityRepository.findAllByState(new State(stateId));
    }
}
