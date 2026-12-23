package com.migros.couriertracking.model;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CourierState {

    private CourierLocation lastLocation;
    private double totalDistance;
    private Map<String, Instant> lastSeenInStore = new HashMap<>();
    private Set<String> insideStores = new HashSet<>();

    public CourierLocation getLastLocation() {
        return lastLocation;
    }

    public void setLastLocation(CourierLocation lastLocation) {
        this.lastLocation = lastLocation;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public void setTotalDistance(double totalDistance) {
        this.totalDistance = totalDistance;
    }

    public void addDistance(double meters) {
        totalDistance += meters;
    }

    public Map<String, Instant> getLastSeenInStore() {
        return lastSeenInStore;
    }

    public void setLastSeenInStore(Map<String, Instant> lastSeenInStore) {
        this.lastSeenInStore = lastSeenInStore;
    }

    public Set<String> getInsideStores() {
        return insideStores;
    }

    public void setInsideStores(Set<String> insideStores) {
        this.insideStores = insideStores;
    }
}
