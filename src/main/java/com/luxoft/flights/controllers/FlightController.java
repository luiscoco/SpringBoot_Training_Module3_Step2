package com.luxoft.flights.controllers;

import com.luxoft.flights.model.Flight;
import com.luxoft.flights.services.DataService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final DataService dataService;

    public FlightController(DataService dataService) {
        this.dataService = dataService;
    }

    @GetMapping
    public List<Flight> getAllFlights() {
        return dataService.getFlights();
    }

    @GetMapping("/origin/{airportCode}")
    public Page<Flight> getFlightsByOrigin(@PathVariable String airportCode, Pageable pageable) {
        return dataService.getFlightsByOrigin(airportCode, pageable);
    }

    @GetMapping("/origin")
    public Page<Flight> getFlightsByOriginQuery(@RequestParam String airportCode, Pageable pageable) {
        return dataService.getFlightsByOrigin(airportCode, pageable);
    }

    @GetMapping("/carrier/{carrierCode}")
    public List<Flight> getFlightsByCarrier(@PathVariable String carrierCode) {
        return dataService.getFlightsByCarrier(carrierCode);
    }

    @GetMapping("/state/{stateName}")
    public List<Flight> getFlightsByState(@PathVariable String stateName) {
        return dataService.getFlightsByState(stateName);
    }
}
