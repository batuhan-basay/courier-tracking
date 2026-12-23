package com.migros.couriertracking.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.migros.couriertracking.TrackingProperties;
import com.migros.couriertracking.model.Store;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

@Repository
public class StoreRepository {

    private final List<Store> stores;

    public StoreRepository(TrackingProperties properties, ObjectMapper objectMapper) {
        try (InputStream in = properties.storesFile().getInputStream()) {
            this.stores = List.copyOf(objectMapper.readValue(in, new TypeReference<List<Store>>() {}));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load stores from " + properties.storesFile(), e);
        }
    }

    public List<Store> findAll() {
        return stores;
    }
}
