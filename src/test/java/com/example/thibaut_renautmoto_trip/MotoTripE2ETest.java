package com.example.thibaut_renautmoto_trip;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.HashMap;
import java.util.Map;
import com.jayway.jsonpath.JsonPath;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MotoTripE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // E2E scénario : create user -> create trip -> join -> start -> vérifier état
    @Test
    void e2e_ScenarioComplet() throws Exception {
        // 1. Create User
        Map<String, Object> userBody = new HashMap<>();
        userBody.put("name", "Alice");
        userBody.put("premium", false);

        MvcResult userResult = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userBody)))
                .andExpect(status().isOk())
                .andReturn();

        Integer userId = JsonPath.read(userResult.getResponse().getContentAsString(), "$.id");

        // 2. Create Trip
        Map<String, Object> tripBody = new HashMap<>();
        tripBody.put("name", "E2E Trip");
        tripBody.put("maxParticipants", 5);
        tripBody.put("premiumOnly", false);

        MvcResult tripResult = mockMvc.perform(post("/api/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tripBody)))
                .andExpect(status().isOk())
                .andReturn();

        Integer tripId = JsonPath.read(tripResult.getResponse().getContentAsString(), "$.id");

        // 3. Join Trip
        mockMvc.perform(post("/api/trips/" + tripId + "/join")
                        .param("userId", userId.toString()))
                .andExpect(status().isOk());

        // 4. Start Trip
        mockMvc.perform(post("/api/trips/" + tripId + "/start"))
                .andExpect(status().isOk());

        // 5. Vérifier que la tentative de rejoindre un trajet démarré échoue
        Exception exception = assertThrows(Exception.class, () -> {
            mockMvc.perform(post("/api/trips/" + tripId + "/join")
                    .param("userId", userId.toString()));
        });
        assertTrue(exception.getCause() instanceof RuntimeException);
        assertEquals("Trip already started", exception.getCause().getMessage());
    }
}