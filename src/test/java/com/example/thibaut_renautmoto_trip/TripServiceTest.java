package com.example.thibaut_renautmoto_trip;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock
    private TripRepository tripRepo;

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private TripService tripService;

    // createTrip / capacité invalide
    @Test
    void createTrip_shouldThrowException_whenCapacityIsInvalid() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                tripService.createTrip("Invalid Trip", 0, false)
        );
        assertEquals("Invalid capacity", exception.getMessage());
    }

    // erreurs (user/trip inexistants) / trip inexistant
    @Test
    void joinTrip_shouldThrowException_whenTripNotFound() {
        when(tripRepo.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () ->
                tripService.joinTrip(1L, 1L)
        );
        assertEquals("Trip not found", exception.getMessage());
    }

    // erreurs (user/trip inexistants) / user inexistant
    @Test
    void joinTrip_shouldThrowException_whenUserNotFound() {
        Trip trip = new Trip("Tour", 10, false);
        when(tripRepo.findById(1L)).thenReturn(Optional.of(trip));
        when(userRepo.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () ->
                tripService.joinTrip(1L, 1L)
        );
        assertEquals("User not found", exception.getMessage());
    }

    // joinTrip
    @Test
    void joinTrip_shouldSuccess() {
        Trip trip = new Trip("Tour", 10, false);
        User user = new User("Alice", false);

        when(tripRepo.findById(1L)).thenReturn(Optional.of(trip));
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(tripRepo.save(any(Trip.class))).thenReturn(trip);

        Trip savedTrip = tripService.joinTrip(1L, 1L);

        assertNotNull(savedTrip);
        verify(tripRepo).save(trip);
    }
}