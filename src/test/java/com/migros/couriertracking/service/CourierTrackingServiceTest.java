package com.migros.couriertracking.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.migros.couriertracking.TrackingProperties;
import com.migros.couriertracking.distance.HaversineDistanceCalculator;
import com.migros.couriertracking.event.StoreEntranceEvent;
import com.migros.couriertracking.exception.CourierNotFoundException;
import com.migros.couriertracking.model.CourierLocation;
import com.migros.couriertracking.repository.InMemoryTrackingRepository;
import com.migros.couriertracking.repository.StoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class CourierTrackingServiceTest {

    private static final double STORE_LAT = 40.9923307;
    private static final double STORE_LNG = 29.1244229;

    private static final Instant T0 = Instant.parse("2024-01-01T10:00:00Z");

    private final List<StoreEntranceEvent> events = new ArrayList<>();
    private CourierTrackingService service;

    @BeforeEach
    void setUp() {
        TrackingProperties props = new TrackingProperties(
                new ClassPathResource("stores.json"), 100, Duration.ofMinutes(1));
        StoreRepository stores = new StoreRepository(props, new ObjectMapper());
        service = new CourierTrackingService(stores, new InMemoryTrackingRepository(), new HaversineDistanceCalculator(),
                e -> events.add((StoreEntranceEvent) e), props);
    }

    @Test
    void entersStoreWhenInsideRadius() {
        service.track(new CourierLocation("c1", STORE_LAT + 0.0003, STORE_LNG, T0));

        assertThat(events).hasSize(1);
        assertThat(events.get(0).entrance().storeName()).isEqualTo("Ataşehir MMM Migros");
    }

    @Test
    void noEntranceWhenOutsideRadius() {
        service.track(new CourierLocation("c1", STORE_LAT + 0.002, STORE_LNG, T0));

        assertThat(events).isEmpty();
    }

    @Test
    void reentryWithinOneMinuteIsNotCounted() {
        service.track(new CourierLocation("c1", STORE_LAT, STORE_LNG, T0));
        service.track(new CourierLocation("c1", STORE_LAT + 0.002, STORE_LNG, T0.plusSeconds(20)));
        service.track(new CourierLocation("c1", STORE_LAT, STORE_LNG, T0.plusSeconds(50)));

        assertThat(events).hasSize(1);
    }

    @Test
    void reentryAfterOneMinuteIsCounted() {
        service.track(new CourierLocation("c1", STORE_LAT, STORE_LNG, T0));
        service.track(new CourierLocation("c1", STORE_LAT + 0.002, STORE_LNG, T0.plusSeconds(30)));
        service.track(new CourierLocation("c1", STORE_LAT, STORE_LNG, T0.plusSeconds(120)));

        assertThat(events).hasSize(2);
    }

    @Test
    void waitingInsideStoreIsSingleEntrance() {
        for (int i = 0; i < 10; i++) {
            service.track(new CourierLocation("c1", STORE_LAT, STORE_LNG, T0.plusSeconds(i * 30L)));
        }

        assertThat(events).hasSize(1);
    }

    @Test
    void sparseLocationsWhileStayingInsideAreSingleEntrance() {
        service.track(new CourierLocation("c1", STORE_LAT, STORE_LNG, T0));
        service.track(new CourierLocation("c1", STORE_LAT + 0.0002, STORE_LNG, T0.plusSeconds(120)));
        service.track(new CourierLocation("c1", STORE_LAT, STORE_LNG, T0.plusSeconds(240)));

        assertThat(events).hasSize(1);
    }

    @Test
    void sumsTravelledDistance() {
        service.track(new CourierLocation("c1", 40.9923307, 29.1244229, T0));
        service.track(new CourierLocation("c1", 40.986106, 29.1161293, T0.plusSeconds(60)));
        service.track(new CourierLocation("c1", 40.9923307, 29.1244229, T0.plusSeconds(120)));

        assertThat(service.getTotalTravelDistance("c1")).isCloseTo(1960, within(40.0));
    }

    @Test
    void ignoresOutOfOrderLocations() {
        service.track(new CourierLocation("c1", 40.9923307, 29.1244229, T0));
        service.track(new CourierLocation("c1", 41.0, 29.0, T0.minusSeconds(10)));

        assertThat(service.getTotalTravelDistance("c1")).isZero();
    }

    @Test
    void unknownCourierThrows() {
        assertThatThrownBy(() -> service.getTotalTravelDistance("nope"))
                .isInstanceOf(CourierNotFoundException.class);
    }
}
