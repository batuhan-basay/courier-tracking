package com.migros.couriertracking.service;

import com.migros.couriertracking.TrackingProperties;
import com.migros.couriertracking.distance.DistanceCalculator;
import com.migros.couriertracking.event.StoreEntranceEvent;
import com.migros.couriertracking.exception.CourierNotFoundException;
import com.migros.couriertracking.model.CourierLocation;
import com.migros.couriertracking.model.CourierState;
import com.migros.couriertracking.model.Store;
import com.migros.couriertracking.model.StoreEntrance;
import com.migros.couriertracking.repository.StoreRepository;
import com.migros.couriertracking.repository.TrackingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CourierTrackingService {

    private static final Logger log = LoggerFactory.getLogger(CourierTrackingService.class);

    private final Map<String, Object> locks = new ConcurrentHashMap<>();

    private final StoreRepository storeRepository;
    private final TrackingRepository trackingRepository;
    private final DistanceCalculator distanceCalculator;
    private final ApplicationEventPublisher eventPublisher;
    private final double storeRadiusMeters;
    private final Duration reentryThreshold;

    public CourierTrackingService(StoreRepository storeRepository,
                                  TrackingRepository trackingRepository,
                                  DistanceCalculator distanceCalculator,
                                  ApplicationEventPublisher eventPublisher,
                                  TrackingProperties properties) {
        this.storeRepository = storeRepository;
        this.trackingRepository = trackingRepository;
        this.distanceCalculator = distanceCalculator;
        this.eventPublisher = eventPublisher;
        this.storeRadiusMeters = properties.storeRadiusMeters();
        this.reentryThreshold = properties.reentryThreshold();
    }

    public void track(CourierLocation location) {
        String courierId = location.courierId();
        List<StoreEntrance> entrances;

        synchronized (locks.computeIfAbsent(courierId, id -> new Object())) {
            CourierState state = trackingRepository.findState(courierId).orElseGet(CourierState::new);

            CourierLocation last = state.getLastLocation();
            if (last != null && location.time().isBefore(last.time())) {
                log.warn("Ignoring out of order location for courier {} ({} < {})", courierId, location.time(), last.time());
                return;
            }

            if (last != null) {
                state.addDistance(distanceCalculator.distance(last.lat(), last.lng(), location.lat(), location.lng()));
            }
            state.setLastLocation(location);

            entrances = checkStores(state, location);
            trackingRepository.saveState(courierId, state);
        }

        entrances.forEach(e -> eventPublisher.publishEvent(new StoreEntranceEvent(e)));
    }

    public double getTotalTravelDistance(String courierId) {
        return trackingRepository.findState(courierId)
                .map(CourierState::getTotalDistance)
                .orElseThrow(() -> new CourierNotFoundException(courierId));
    }

    public List<StoreEntrance> getStoreEntrances(String courierId) {
        return trackingRepository.findEntrances(courierId);
    }

    private List<StoreEntrance> checkStores(CourierState state, CourierLocation location) {
        List<StoreEntrance> entrances = new ArrayList<>();

        for (Store store : storeRepository.findAll()) {
            double distance = distanceCalculator.distance(location.lat(), location.lng(), store.lat(), store.lng());
            if (distance > storeRadiusMeters) {
                state.getInsideStores().remove(store.name());
                continue;
            }

            Instant lastSeen = state.getLastSeenInStore().put(store.name(), location.time());

            if (!state.getInsideStores().add(store.name())) {
                continue;
            }

            if (lastSeen == null || Duration.between(lastSeen, location.time()).compareTo(reentryThreshold) > 0) {
                entrances.add(new StoreEntrance(location.courierId(), store.name(), location.time()));
            }
        }
        return entrances;
    }
}
