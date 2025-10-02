package com.bidforsure.tools.settings.services;

import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.settings.models.State;
import com.bidforsure.tools.settings.repositories.CityRepository;
import com.bidforsure.tools.settings.repositories.StateRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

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
    public Page<City> getAllCity(int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        return this.cityRepository.findAll(pageable);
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
    public Page<State> getAllState(int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        return this.stateRepository.findAll(pageable);
    }

    @Override
    public Page<City> getAllCityByState(long stateId,int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        return this.cityRepository.findAllByState(new State(stateId),pageable);
    }
}
