package com.migros.couriertracking.distance;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class HaversineDistanceCalculatorTest {

    private final DistanceCalculator calculator = new HaversineDistanceCalculator();

    @Test
    void samePointIsZero() {
        assertThat(calculator.distance(40.99, 29.12, 40.99, 29.12)).isZero();
    }

    @Test
    void ataSehirToNovadaIsAboutOneKm() {
        double d = calculator.distance(40.9923307, 29.1244229, 40.986106, 29.1161293);
        assertThat(d).isCloseTo(980, within(20.0));
    }
}
