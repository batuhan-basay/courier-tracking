package com.migros.couriertracking;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

import java.time.Duration;

@ConfigurationProperties(prefix = "courier-tracking")
public record TrackingProperties(
        Resource storesFile,
        double storeRadiusMeters,
        Duration reentryThreshold
) {
}
