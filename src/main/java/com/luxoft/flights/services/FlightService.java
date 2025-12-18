package com.luxoft.flights.services;

import com.luxoft.flights.model.Airport;
import com.luxoft.flights.model.Flight;
import com.luxoft.flights.repositories.AirportRepository;
import com.luxoft.flights.repositories.FlightRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final AirportRepository airportRepository;

    public FlightService(FlightRepository flightRepository,
                         AirportRepository airportRepository) {
        this.flightRepository = flightRepository;
        this.airportRepository = airportRepository;
    }

    @Transactional
    public void redirectFlights(String oldAirportCode, String newAirportCode) {
        Airport newAirport = airportRepository.findByAirportCode(newAirportCode).orElseThrow();

        // Redirect flights originating from the old airport
        List<Flight> flightsFromOldOrigin = flightRepository.findByOriginAirportCode(oldAirportCode);
        for (Flight flight : flightsFromOldOrigin) {
            flight.setOrigin(newAirport);
        }
        flightRepository.saveAll(flightsFromOldOrigin);

        if (true) throw new RuntimeException("Test exception");

        // Redirect flights destined for the old airport
        List<Flight> flightsToOldDestination = flightRepository.findByDestinationAirportCode(oldAirportCode);
        for (Flight flight : flightsToOldDestination) {
            flight.setDestination(newAirport);
        }
        flightRepository.saveAll(flightsToOldDestination);
    }
}
