package com.migros.couriertracking.repository;

import com.migros.couriertracking.model.CourierState;
import com.migros.couriertracking.model.StoreEntrance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisConnectionFailureException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class FallbackTrackingRepositoryTest {

    private static final StoreEntrance ENTRANCE =
            new StoreEntrance("c1", "Ataşehir MMM Migros", Instant.parse("2024-01-01T10:00:00Z"));

    private RedisTrackingRepository redis;
    private FallbackTrackingRepository repository;

    @BeforeEach
    void setUp() {
        redis = mock(RedisTrackingRepository.class);
        repository = new FallbackTrackingRepository(redis, new InMemoryTrackingRepository());
    }

    @Test
    void redisDownFromTheStartUsesMemory() {
        when(redis.findState(anyString())).thenThrow(new RedisConnectionFailureException("down"));

        assertThat(repository.findState("c1")).isEmpty();

        repository.saveState("c1", stateWithDistance(120));
        repository.saveEntrance(ENTRANCE);

        assertThat(repository.findState("c1")).get().extracting(CourierState::getTotalDistance).isEqualTo(120.0);
        assertThat(repository.findEntrances("c1")).containsExactly(ENTRANCE);
    }

    @Test
    void redisGoingDownMidwayKeepsEarlierData() {
        when(redis.findState("c1")).thenReturn(Optional.empty());
        repository.findState("c1");
        repository.saveState("c1", stateWithDistance(300));
        repository.saveEntrance(ENTRANCE);

        when(redis.findState(anyString())).thenThrow(new RedisConnectionFailureException("down"));

        assertThat(repository.findState("c1")).get().extracting(CourierState::getTotalDistance).isEqualTo(300.0);
        assertThat(repository.findEntrances("c1")).containsExactly(ENTRANCE);
    }

    @Test
    void dataLoadedFromRedisBeforeAnOutageIsKept() {
        when(redis.findState("c1")).thenReturn(Optional.of(stateWithDistance(900)));
        when(redis.findEntrances("c1")).thenReturn(List.of(ENTRANCE));
        repository.findState("c1");

        when(redis.findState(anyString())).thenThrow(new RedisConnectionFailureException("down"));

        assertThat(repository.findState("c1")).get().extracting(CourierState::getTotalDistance).isEqualTo(900.0);
        assertThat(repository.findEntrances("c1")).containsExactly(ENTRANCE);
    }

    @Test
    void redisIsNotCalledAgainAfterSwitchingToMemory() {
        doThrow(new RedisConnectionFailureException("down")).when(redis).saveState(anyString(), any());
        repository.saveState("c1", stateWithDistance(50));
        clearInvocations(redis);

        repository.findState("c1");
        repository.saveState("c1", stateWithDistance(80));
        repository.saveEntrance(ENTRANCE);
        repository.findEntrances("c1");

        verifyNoInteractions(redis);
    }

    private static CourierState stateWithDistance(double meters) {
        CourierState state = new CourierState();
        state.addDistance(meters);
        return state;
    }
}
