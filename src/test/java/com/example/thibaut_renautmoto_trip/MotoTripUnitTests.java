package com.example.thibaut_renautmoto_trip;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;

class MotoTripUnitTests {

    // User (points, premium)
    @Test
    void user_shouldGainPoints() {
        User user = new User("Alice", false);
        user.addPoints(10);

        int points = (int) ReflectionTestUtils.getField(user, "points");
        assertEquals(10, points);
    }

    // Trip (join, start, règles)
    @Test
    void trip_shouldAllowJoinAndAddPoints() {
        Trip trip = new Trip("Corse Tour", 5, false);
        User user = new User("Bob", false);

        trip.join(user);

        assertEquals(4, trip.remainingPlaces());
        int points = (int) ReflectionTestUtils.getField(user, "points");
        assertEquals(10, points);
    }

    // trip full
    @Test
    void trip_join_shouldThrowException_whenFull() {
        Trip trip = new Trip("Petit Tour", 1, false);
        User u1 = new User("Alice", false);
        User u2 = new User("Bob", false);

        trip.join(u1);

        Exception exception = assertThrows(RuntimeException.class, () -> trip.join(u2));
        assertEquals("Trip full", exception.getMessage());
    }

    // premium refusé
    @Test
    void trip_join_shouldThrowException_whenPremiumRequiredAndUserNotPremium() {
        Trip trip = new Trip("VIP Tour", 10, true);
        User user = new User("Charlie", false);

        Exception exception = assertThrows(RuntimeException.class, () -> trip.join(user));
        assertEquals("Premium required", exception.getMessage());
    }

    // Trip (join, start, règles)
    @Test
    void trip_start_shouldThrowException_whenNoParticipants() {
        Trip trip = new Trip("Empty Tour", 10, false);

        Exception exception = assertThrows(RuntimeException.class, trip::start);
        assertEquals("No participants", exception.getMessage());
    }

    // trip déjà démarré
    @Test
    void trip_join_shouldThrowException_whenAlreadyStarted() {
        Trip trip = new Trip("Started Tour", 10, false);
        User u1 = new User("Alice", false);
        User u2 = new User("Bob", false);

        trip.join(u1);
        trip.start();

        Exception exception = assertThrows(RuntimeException.class, () -> trip.join(u2));
        assertEquals("Trip already started", exception.getMessage());
    }
}