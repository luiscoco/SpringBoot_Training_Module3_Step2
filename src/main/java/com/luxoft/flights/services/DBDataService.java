package com.luxoft.flights.services;

import com.luxoft.flights.model.Airport;
import com.luxoft.flights.model.Carrier;
import com.luxoft.flights.model.Flight;
import com.luxoft.flights.model.State;
import com.luxoft.flights.repositories.AirportRepository;
import com.luxoft.flights.repositories.CarrierRepository;
import com.luxoft.flights.repositories.FlightRepository;
import com.luxoft.flights.repositories.StateRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Primary
public class DBDataService implements DataService {

    private final AirportRepository airportRepository;
    private final CarrierRepository carrierRepository;
    private final FlightRepository flightRepository;
    private final StateRepository stateRepository;

    public DBDataService(AirportRepository airportRepository,
                            CarrierRepository carrierRepository,
                            FlightRepository flightRepository,
                            StateRepository stateRepository
    ) {
        this.airportRepository = airportRepository;
        this.carrierRepository = carrierRepository;
        this.flightRepository = flightRepository;
        this.stateRepository = stateRepository;
    }

    @Override
    public Flight saveFlight(Flight flight) {
        Optional<Flight> existingFlight = flightRepository.findByTailNumAndFlightDate(
                flight.getTailNum(), flight.getFlightDate());
        return existingFlight.orElseGet(() -> flightRepository.save(flight));
    }

    @Override
    public Airport saveAirport(Airport airport) {
        Optional<Airport> existingAirport = airportRepository.findByAirportCode(airport.getAirportCode());
        return existingAirport.orElseGet(() -> airportRepository.save(airport));
    }

    @Override
    public Carrier saveCarrier(Carrier carrier) {
        Optional<Carrier> existingCarrier = carrierRepository.findById(carrier.getCode());
        return existingCarrier.orElseGet(() -> carrierRepository.save(carrier));
    }

    @Override
    public State saveState(State state) {
        Optional<State> existingState = stateRepository.findById(state.getName());
        return existingState.orElseGet(() -> stateRepository.save(state));
    }

    @Override
    public List<Flight> getFlights() {
        return flightRepository.findAll();
    }

    @Override
    public Set<Airport> getAirports() {
        List<Airport> airportList = airportRepository.findAll();
        return Set.copyOf(airportList);
    }

    @Override
    public Set<Carrier> getCarriers() {
        List<Carrier> carrierList = carrierRepository.findAll();
        return Set.copyOf(carrierList);
    }

    @Override
    public Set<State> getStates() {
        List<State> stateList = stateRepository.findAll();
        return Set.copyOf(stateList);
    }

    @Override
    public Page<Flight> getFlightsByOrigin(String airportCode, Pageable pageable) {
        return flightRepository.findByOriginAirportCode(airportCode, pageable);
    }

    @Override
    public List<Flight> getFlightsByOrigin(String airportCode) {
        return flightRepository.findByOriginAirportCode(airportCode);
    }

    @Override
    public List<Flight> getFlightsByCarrier(String carrierCode) {
        return flightRepository.findByCarrierCode(carrierCode);
    }

    @Override
    public List<Flight> getFlightsByState(String stateName) {
        return flightRepository.findByOriginStateNameOrDestinationStateName(stateName, stateName);
    }
}
