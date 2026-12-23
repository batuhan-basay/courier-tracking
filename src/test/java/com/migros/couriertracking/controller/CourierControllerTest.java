package com.migros.couriertracking.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.data.redis.port=1")
@AutoConfigureMockMvc
class CourierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullFlow() throws Exception {
        sendLocation("courier-1", 40.9923307, 29.1244229, "2024-01-01T10:00:00Z");
        sendLocation("courier-1", 40.986106, 29.1161293, "2024-01-01T10:05:00Z");

        mockMvc.perform(get("/couriers/courier-1/total-distance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courierId").value("courier-1"))
                .andExpect(jsonPath("$.totalDistanceMeters").isNumber());

        mockMvc.perform(get("/couriers/courier-1/store-entrances"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void invalidRequestReturns400() throws Exception {
        mockMvc.perform(post("/couriers/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courierId\":\"x\",\"lat\":200,\"lng\":29.1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownCourierReturns404() throws Exception {
        mockMvc.perform(get("/couriers/unknown/total-distance"))
                .andExpect(status().isNotFound());
    }

    private void sendLocation(String courierId, double lat, double lng, String time) throws Exception {
        String body = """
                {"courierId":"%s","lat":%s,"lng":%s,"time":"%s"}
                """.formatted(courierId, lat, lng, time);

        mockMvc.perform(post("/couriers/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted());
    }
}
