package com.migros.couriertracking.dto;

import com.migros.couriertracking.model.CourierLocation;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record LocationRequest(
        @NotBlank String courierId,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double lng,
        @NotNull Instant time
) {

    public CourierLocation toLocation() {
        return new CourierLocation(courierId, lat, lng, time);
    }
}
