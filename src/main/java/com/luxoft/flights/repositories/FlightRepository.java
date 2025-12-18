package com.luxoft.flights.repositories;

import com.luxoft.flights.model.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {
    Optional<Flight> findByTailNumAndFlightDate(String tailNum, Date flightDate);

    Page<Flight> findByOriginAirportCode(String airportCode, Pageable pageable);

    List<Flight> findByOriginAirportCode(String airportCode);

    List<Flight> findByDestinationAirportCode(String airportCode);

    List<Flight> findByCarrierCode(String carrierCode);

    List<Flight> findByOriginStateNameOrDestinationStateName(String originStateName, String destStateName);

}
