package com.luxoft.flights.services;

import com.luxoft.flights.model.Airport;
import com.luxoft.flights.model.Carrier;
import com.luxoft.flights.model.Flight;
import com.luxoft.flights.model.State;
import org.springframework.stereotype.Service;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Comparator;
import java.util.stream.Collectors;

@Service
public class InMemoryDataService implements DataService {
    private final List<Flight> flights = new ArrayList<>();
    private final Set<Airport> airports = new HashSet<>();
    private final Set<Carrier> carriers = new HashSet<>();
    private final Set<State> states = new HashSet<>();

    @Override
    public Flight saveFlight(Flight flight) {
        flights.add(flight);
        return flight;
    }

    @Override
    public Airport saveAirport(Airport airport) {
        airports.add(airport);
        return airport;
    }

    @Override
    public Carrier saveCarrier(Carrier carrier) {
        carriers.add(carrier);
        return carrier;
    }

    @Override
    public State saveState(State state) {
        states.add(state);
        return state;
    }

    @Override
    public List<Flight> getFlights() {
        return flights;
    }

    @Override
    public Set<Airport> getAirports() {
        return airports;
    }

    @Override
    public Set<Carrier> getCarriers() {
        return carriers;
    }

    @Override
    public Set<State> getStates() {
        return states;
    }

    @Override
    public Page<Flight> getFlightsByOrigin(String airportCode, Pageable pageable) {
        List<Flight> filtered = flights.stream()
                .filter(flight -> flight.getOrigin().getAirportCode().equals(airportCode))
                .collect(Collectors.toList());

        if (pageable.getSort().isSorted()) {
            Comparator<Flight> comparator = null;
            for (Sort.Order order : pageable.getSort()) {
                Comparator<Flight> orderComparator = Comparator.comparing(flight -> {
                    BeanWrapper wrapper = new BeanWrapperImpl(flight);
                    Object value = wrapper.getPropertyValue(order.getProperty());
                    return (Comparable<Object>) value;
                }, Comparator.nullsLast(Comparator.naturalOrder()));
                if (order.getDirection() == Sort.Direction.DESC) {
                    orderComparator = orderComparator.reversed();
                }
                comparator = comparator == null ? orderComparator : comparator.thenComparing(orderComparator);
            }
            if (comparator != null) {
                filtered = filtered.stream().sorted(comparator).collect(Collectors.toList());
            }
        }

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<Flight> content = start >= filtered.size() ? List.of() : filtered.subList(start, end);
        return new PageImpl<>(content, pageable, filtered.size());
    }

    @Override
    public List<Flight> getFlightsByOrigin(String airportCode) {
        return getFlightsByOrigin(airportCode, Pageable.unpaged()).getContent();
    }

    @Override
    public List<Flight> getFlightsByCarrier(String carrierCode) {
        return flights.stream()
                .filter(flight -> flight.getCarrier().getCode().equals(carrierCode))
                .collect(Collectors.toList());
    }

    @Override
    public List<Flight> getFlightsByState(String stateName) {
        return flights.stream()
                .filter(flight -> flight.getOrigin().getState().getName().equals(stateName) ||
                        flight.getDestination().getState().getName().equals(stateName))
                .collect(Collectors.toList());
    }
}
