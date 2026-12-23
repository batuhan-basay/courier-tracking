package com.migros.couriertracking.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CourierStateTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void survivesJsonRoundTrip() throws Exception {
        Instant time = Instant.parse("2024-01-01T10:00:00Z");
        CourierState state = new CourierState();
        state.setLastLocation(new CourierLocation("c1", 40.9923307, 29.1244229, time));
        state.addDistance(987.9);
        state.getLastSeenInStore().put("Ataşehir MMM Migros", time);
        state.getInsideStores().add("Ataşehir MMM Migros");

        CourierState copy = objectMapper.readValue(objectMapper.writeValueAsString(state), CourierState.class);

        assertThat(copy).usingRecursiveComparison().isEqualTo(state);
    }
}
