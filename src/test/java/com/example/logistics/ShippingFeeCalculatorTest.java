package com.example.logistics;

import com.example.bt1.ShippingFeeCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingFeeCalculatorTest {

    private ShippingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ShippingFeeCalculator();
    }

    @Test
    @DisplayName("Cân nặng <= 1kg và khoảng cách < 10km chỉ tính phí cơ bản")
    void shouldChargeBaseWeightFeeOnlyWhenDistanceUnder10Km() {
        assertThat(calculator.calculateFee(1, 5)).isEqualTo(50_000);
        assertThat(calculator.calculateFee(0.5, 9.9)).isEqualTo(50_000);
    }

    @Test
    @DisplayName("Cân nặng > 1kg (số nguyên) và khoảng cách 10km đến dưới 50km")
    void shouldChargeWeightAndDistanceFeeInMiddleTier() {
        // 2kg: 50k + 1*10k = 60k; 20km: (20-10)*5k = 50k
        assertThat(calculator.calculateFee(2, 20)).isEqualTo(110_000);
    }

    @ParameterizedTest
    @CsvSource({
            "1.5, 60, 300000",
            "2.3, 55, 290000"
    })
    @DisplayName("Cân nặng lẻ và khoảng cách >= 50km")
    void shouldChargeFractionalWeightAndLongDistance(double weight, double distance, double expected) {
        assertThat(calculator.calculateFee(weight, distance)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Khoảng cách đúng 10km và đúng 50km")
    void shouldHandleDistanceBoundaries() {
        // 1kg, 10km: 50k + (10-10)*5k = 50k
        assertThat(calculator.calculateFee(1, 10)).isEqualTo(50_000);
        // 1kg, 50km: 50k + 40*5k + 0 = 250k
        assertThat(calculator.calculateFee(1, 50)).isEqualTo(250_000);
    }

    @ParameterizedTest
    @CsvSource({
            "0, 10",
            "-1, 5",
            "1, 0",
            "1, -10"
    })
    @DisplayName("Đầu vào không hợp lệ ném IllegalArgumentException")
    void shouldRejectInvalidInput(double weight, double distance) {
        assertThatThrownBy(() -> calculator.calculateFee(weight, distance))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }
}
