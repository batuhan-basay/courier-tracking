package com.migros.couriertracking.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.migros.couriertracking.model.CourierState;
import com.migros.couriertracking.model.StoreEntrance;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RedisTrackingRepository implements TrackingRepository {

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public RedisTrackingRepository(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<CourierState> findState(String courierId) {
        String json = redis.opsForValue().get(stateKey(courierId));
        return json == null ? Optional.empty() : Optional.of(fromJson(json, CourierState.class));
    }

    @Override
    public void saveState(String courierId, CourierState state) {
        redis.opsForValue().set(stateKey(courierId), toJson(state));
    }

    @Override
    public void saveEntrance(StoreEntrance entrance) {
        redis.opsForList().rightPush(entrancesKey(entrance.courierId()), toJson(entrance));
    }

    @Override
    public List<StoreEntrance> findEntrances(String courierId) {
        List<String> items = redis.opsForList().range(entrancesKey(courierId), 0, -1);
        if (items == null) {
            return List.of();
        }
        return items.stream().map(json -> fromJson(json, StoreEntrance.class)).toList();
    }

    private static String stateKey(String courierId) {
        return "courier:" + courierId + ":state";
    }

    private static String entrancesKey(String courierId) {
        return "courier:" + courierId + ":entrances";
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize " + value, e);
        }
    }

    private <T> T fromJson(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not read " + type.getSimpleName() + " from redis", e);
        }
    }
}
