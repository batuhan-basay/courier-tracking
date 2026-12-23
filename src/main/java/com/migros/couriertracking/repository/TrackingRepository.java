package com.migros.couriertracking.repository;

import com.migros.couriertracking.model.CourierState;
import com.migros.couriertracking.model.StoreEntrance;

import java.util.List;
import java.util.Optional;

public interface TrackingRepository {

    Optional<CourierState> findState(String courierId);

    void saveState(String courierId, CourierState state);

    void saveEntrance(StoreEntrance entrance);

    List<StoreEntrance> findEntrances(String courierId);
}
