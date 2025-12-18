import com.luxoft.flights.FlightsApplication;
import com.luxoft.flights.model.Airport;
import com.luxoft.flights.model.Flight;
import com.luxoft.flights.model.State;
import com.luxoft.flights.repositories.AirportRepository;
import com.luxoft.flights.repositories.FlightRepository;
import com.luxoft.flights.repositories.StateRepository;
import com.luxoft.flights.services.FlightService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.transaction.TestTransaction;

import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(classes = FlightsApplication.class)  // Add this to specify the main application class
public class FlightServiceTest {

    @Autowired
    private FlightService flightService;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private AirportRepository airportRepository;

    @Autowired
    private StateRepository stateRepository;

    @BeforeEach
    public void setUp() {
        // Create test states
        State newYork = new State("New York");
        stateRepository.save(newYork);
        State california = new State("California");
        stateRepository.save(california);

        // Create test airports
        Airport jfk = new Airport(1, "JFK", newYork);
        airportRepository.save(jfk);
        Airport lax = new Airport(2, "LAX", california);
        airportRepository.save(lax);

        // Create sample flights
        Flight flight1 = new Flight("AA123", new Date(), jfk, lax, null, 0, 0, 0);
        Flight flight2 = new Flight("AA456", new Date(), lax, jfk, null, 0, 0, 0);

        // Save flights in the repository
        flightRepository.save(flight1);
        flightRepository.save(flight2);
    }

    @Test
    public void testRedirectFlights() {
        // Redirect flights from JFK to LAX
        flightService.redirectFlights("JFK", "LAX");

        // Retrieve all flights and verify redirection
        List<Flight> flights = flightRepository.findAll();
        for (Flight flight : flights) {
            assertNotEquals("JFK", flight.getOrigin().getAirportCode());
            assertNotEquals("JFK", flight.getDestination().getAirportCode());

            // Optionally check if all redirected to LAX
            if ("LAX".equals(flight.getOrigin().getAirportCode()) || "LAX".equals(flight.getDestination().getAirportCode())) {
                assertEquals("LAX", flight.getOrigin().getAirportCode());
                assertEquals("LAX", flight.getDestination().getAirportCode());
            }
        }

    }

    @Test
    public void testRedirectFlightsRollbackOnException() {
        // Verify initial state
        List<Flight> initialFlights = flightRepository.findAll();
        assertEquals(2, initialFlights.size());

        // Uncomment throwing RuntimeException in redirectFlights for testing purposes

        // Attempt to redirect flights, but trigger an exception by providing an invalid airport code
        Exception exception = assertThrows(RuntimeException.class, () ->
                flightService.redirectFlights("JFK", "LAX")
        );

        // Verify exception and that transaction was rolled back (no changes in database)
        // Verify that no changes were committed
        List<Flight> flightsAfterRollback = flightRepository.findAll();
        assertEquals(initialFlights.size(), flightsAfterRollback.size());
        assertEquals("JFK", flightsAfterRollback.get(0).getOrigin().getAirportCode());
        assertEquals("LAX", flightsAfterRollback.get(0).getDestination().getAirportCode());
    }

}