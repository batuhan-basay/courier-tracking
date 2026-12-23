package com.migros.couriertracking.event;

import com.migros.couriertracking.model.StoreEntrance;
import com.migros.couriertracking.repository.TrackingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class StoreEntranceListener {

    private static final Logger log = LoggerFactory.getLogger(StoreEntranceListener.class);

    private final TrackingRepository trackingRepository;

    public StoreEntranceListener(TrackingRepository trackingRepository) {
        this.trackingRepository = trackingRepository;
    }

    @EventListener
    public void onStoreEntrance(StoreEntranceEvent event) {
        StoreEntrance entrance = event.entrance();
        log.info("Courier {} entered {} at {}", entrance.courierId(), entrance.storeName(), entrance.time());
        trackingRepository.saveEntrance(entrance);
    }
}
