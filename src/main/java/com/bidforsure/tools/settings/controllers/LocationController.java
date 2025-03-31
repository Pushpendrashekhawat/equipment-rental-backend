package com.bidforsure.tools.settings.controllers;

import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.settings.models.State;
import com.bidforsure.tools.settings.services.LocationService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("location")
@AllArgsConstructor
public class LocationController {
    private LocationService locationService;

    @PostMapping("city")
    ResponseEntity<?> addNewCity(@Valid @RequestBody Map<String, String> city) {
        try {
            if (!city.containsKey("stateId"))
                return ResponseModel.error("State should not be empty");
            if (!city.containsKey("name"))
                return ResponseModel.error("City Name should not be empty");

            City existingCity = this.locationService.getCityByName(city.get("name"));
            if (existingCity != null) return ResponseModel.error("City Name already existed");
            City newCity = new City();
            newCity.setName(city.get("name"));
            newCity.setState(new State(Long.valueOf(city.get("stateId"))));
            this.locationService.addNewCity(newCity);
            return ResponseModel.success("City added successfully");
        } catch (Exception e) {
            return ResponseModel.error("City not added! try again");
        }
    }

    @GetMapping("cityList")
    ResponseEntity<?> getAllCity() {
        List<City> allCity = this.locationService.getAllCity();
        return ResponseModel.success("All cities", allCity);
    }

    @GetMapping("cityList/{stateId}")
    ResponseEntity<?> getAllCityByState(@PathVariable long stateId) {
        List<City> allCity = this.locationService.getAllCityByState(stateId);
        return ResponseModel.success("All cities", allCity);
    }

    @PostMapping("state")
    ResponseEntity<?> addNewCity(@Valid @RequestBody State state) {
        try {
            State existingState = this.locationService.getStateByName(state.getName());
            if (existingState != null) return ResponseModel.error("State Name already existed");
            this.locationService.addNewState(state);
            return ResponseModel.success("State added successfully");
        } catch (Exception e) {
            return ResponseModel.error("State not added! try again");
        }
    }

    @GetMapping("stateList")
    ResponseEntity<?> getAllState() {
        List<State> stateList = this.locationService.getAllState();
        return ResponseModel.success("All state", stateList);
    }
}
