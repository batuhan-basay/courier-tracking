package com.migros.couriertracking.distance;

public interface DistanceCalculator {
    double distance(double lat1, double lng1, double lat2, double lng2);
}
