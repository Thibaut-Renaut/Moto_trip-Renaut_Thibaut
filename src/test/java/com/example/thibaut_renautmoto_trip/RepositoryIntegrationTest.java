package com.example.thibaut_renautmoto_trip;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class RepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    // persistance
    @Test
    void shouldSaveAndRetrieveUser() {
        User user = new User("Alice", true);
        User savedUser = userRepository.save(user);

        assertNotNull(savedUser);
        assertTrue(userRepository.findById(savedUser.getId()).isPresent());
    }

    // relations User/Trip
    @Test
    void shouldSaveTripWithParticipants() {
        User user = userRepository.save(new User("Bob", false));
        Trip trip = new Trip("Alps Trip", 10, false);
        trip.join(user);

        Trip savedTrip = tripRepository.save(trip);

        assertNotNull(savedTrip.getId());
        assertEquals(9, savedTrip.remainingPlaces());
    }
}