package com.example.thibaut_renautmoto_trip;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TripController.class)
class TripControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TripService tripService;

    // POST /users
    @Test
    void testCreateUser() throws Exception {
        // Mocking du service
        when(tripService.createUser(anyString(), anyBoolean())).thenReturn(new User("Alice", true));

        // Envoi d'un JSON brut sous forme de String pour éviter les soucis d'ObjectMapper
        String userJson = "{\"name\":\"Alice\", \"premium\":true}";

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isOk());
    }

    // POST /trips
    @Test
    void testCreateTrip() throws Exception {
        when(tripService.createTrip(anyString(), anyInt(), anyBoolean())).thenReturn(new Trip("Road66", 10, false));

        String tripJson = "{\"name\":\"Road66\", \"maxParticipants\":10, \"premiumOnly\":false}";

        mockMvc.perform(post("/api/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tripJson))
                .andExpect(status().isOk());
    }

    // POST /join
    @Test
    void testJoinTrip() throws Exception {
        when(tripService.joinTrip(anyLong(), anyLong())).thenReturn(new Trip());

        // Test de l'endpoint avec @RequestParam pour le userId
        mockMvc.perform(post("/api/trips/1/join")
                        .param("userId", "2"))
                .andExpect(status().isOk());
    }

    // POST /start
    @Test
    void testStartTrip() throws Exception {
        when(tripService.startTrip(anyLong())).thenReturn(new Trip());

        mockMvc.perform(post("/api/trips/1/start"))
                .andExpect(status().isOk());
    }

    // GET /trips
    @Test
    void testGetAllTrips() throws Exception {
        when(tripService.allTrips()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/trips"))
                .andExpect(status().isOk());
    }
}