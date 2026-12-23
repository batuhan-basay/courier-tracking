package com.migros.couriertracking.repository;

import com.migros.couriertracking.model.CourierState;
import com.migros.couriertracking.model.StoreEntrance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Primary
@Repository
public class FallbackTrackingRepository implements TrackingRepository {

    private static final Logger log = LoggerFactory.getLogger(FallbackTrackingRepository.class);

    private final RedisTrackingRepository redis;
    private final InMemoryTrackingRepository memory;

    private volatile boolean redisDown;

    public FallbackTrackingRepository(RedisTrackingRepository redis, InMemoryTrackingRepository memory) {
        this.redis = redis;
        this.memory = memory;
    }

    @Override
    public Optional<CourierState> findState(String courierId) {
        Optional<CourierState> fromRedis = callRedis(() -> redis.findState(courierId));
        if (fromRedis == null) {
            return memory.findState(courierId);
        }
        if (fromRedis.isPresent() && memory.findState(courierId).isEmpty()) {
            List<StoreEntrance> entrances = callRedis(() -> redis.findEntrances(courierId));
            if (entrances != null) {
                memory.replaceEntrances(courierId, entrances);
            }
        }
        fromRedis.ifPresent(state -> memory.saveState(courierId, state));
        return fromRedis;
    }

    @Override
    public void saveState(String courierId, CourierState state) {
        memory.saveState(courierId, state);
        callRedis(() -> {
            redis.saveState(courierId, state);
            return true;
        });
    }

    @Override
    public void saveEntrance(StoreEntrance entrance) {
        memory.saveEntrance(entrance);
        callRedis(() -> {
            redis.saveEntrance(entrance);
            return true;
        });
    }

    @Override
    public List<StoreEntrance> findEntrances(String courierId) {
        List<StoreEntrance> fromRedis = callRedis(() -> redis.findEntrances(courierId));
        return fromRedis != null ? fromRedis : memory.findEntrances(courierId);
    }

    private <T> T callRedis(Supplier<T> call) {
        if (redisDown) {
            return null;
        }
        try {
            return call.get();
        } catch (DataAccessException e) {
            switchToMemory(e);
            return null;
        }
    }

    private synchronized void switchToMemory(DataAccessException e) {
        if (!redisDown) {
            redisDown = true;
            log.warn("Redis is not reachable, keeping data in memory until restart: {}", e.getMessage());
        }
    }
}
