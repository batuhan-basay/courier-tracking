package com.migros.couriertracking.repository;

import com.migros.couriertracking.model.CourierState;
import com.migros.couriertracking.model.StoreEntrance;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class InMemoryTrackingRepository implements TrackingRepository {

    private final Map<String, CourierState> states = new ConcurrentHashMap<>();
    private final Map<String, List<StoreEntrance>> entrances = new ConcurrentHashMap<>();

    @Override
    public Optional<CourierState> findState(String courierId) {
        return Optional.ofNullable(states.get(courierId));
    }

    @Override
    public void saveState(String courierId, CourierState state) {
        states.put(courierId, state);
    }

    @Override
    public void saveEntrance(StoreEntrance entrance) {
        entrances.computeIfAbsent(entrance.courierId(), id -> new CopyOnWriteArrayList<>()).add(entrance);
    }

    public void replaceEntrances(String courierId, List<StoreEntrance> list) {
        entrances.put(courierId, new CopyOnWriteArrayList<>(list));
    }

    @Override
    public List<StoreEntrance> findEntrances(String courierId) {
        return List.copyOf(entrances.getOrDefault(courierId, List.of()));
    }
}
