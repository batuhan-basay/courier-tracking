package com.migros.couriertracking.controller;

import com.migros.couriertracking.dto.LocationRequest;
import com.migros.couriertracking.dto.TotalDistanceResponse;
import com.migros.couriertracking.model.StoreEntrance;
import com.migros.couriertracking.service.CourierTrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Couriers")
@RestController
@RequestMapping("/couriers")
public class CourierController {

    private final CourierTrackingService trackingService;

    public CourierController(CourierTrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @Operation(summary = "Send a courier location")
    @PostMapping("/locations")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void receiveLocation(@Valid @RequestBody LocationRequest request) {
        trackingService.track(request.toLocation());
    }

    @Operation(summary = "Total travel distance of a courier in meters")
    @GetMapping("/{courierId}/total-distance")
    public TotalDistanceResponse getTotalDistance(@PathVariable String courierId) {
        return new TotalDistanceResponse(courierId, trackingService.getTotalTravelDistance(courierId));
    }

    @Operation(summary = "Store entrances logged for a courier")
    @GetMapping("/{courierId}/store-entrances")
    public List<StoreEntrance> getStoreEntrances(@PathVariable String courierId) {
        return trackingService.getStoreEntrances(courierId);
    }
}
