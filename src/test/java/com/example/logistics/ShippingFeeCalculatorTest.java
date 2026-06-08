package com.example.logistics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Kiểm thử chức năng tính phí vận chuyển của ShippingFeeCalculator.
 *
 * Cấu trúc test theo từng nhóm nghiệp vụ:
 *  1. Cân nặng <= 1kg, khoảng cách < 10km
 *  2. Cân nặng nguyên > 1kg, khoảng cách 10km–50km
 *  3. Cân nặng số lẻ, khoảng cách >= 50km
 *  4. Khoảng cách đúng ngưỡng biên (10km, 50km)
 *  5. Đầu vào không hợp lệ → IllegalArgumentException
 */
@DisplayName("ShippingFeeCalculator - Kiểm thử tính phí vận chuyển")
class ShippingFeeCalculatorTest {

    private ShippingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ShippingFeeCalculator();
    }

    // =========================================================
    // Nhóm 1: Cân nặng <= 1kg, khoảng cách < 10km
    // =========================================================
    @Nested
    @DisplayName("Nhóm 1: Cân nặng <= 1kg, khoảng cách < 10km")
    class WeightUpTo1kgDistanceUnder10km {

        @Test
        @DisplayName("TC01 - 1kg, 5km → chỉ phí cơ bản 50.000")
        void tc01_exactlyOneKg_shortDistance() {
            // Phí cân = 50.000, phí KCach = 0
            double fee = calculator.calculateFee(1.0, 5.0);
            assertThat(fee).isEqualTo(50_000.0);
        }

        @Test
        @DisplayName("TC02 - 0.5kg, 3km → phí cơ bản 50.000")
        void tc02_halfKg_veryShortDistance() {
            // 0.5kg <= 1kg → weightFee = 50.000
            // 3km < 10km  → distanceFee = 0
            double fee = calculator.calculateFee(0.5, 3.0);
            assertThat(fee).isEqualTo(50_000.0);
        }
    }

    // =========================================================
    // Nhóm 2: Cân nặng nguyên > 1kg, khoảng cách 10km–50km
    // =========================================================
    @Nested
    @DisplayName("Nhóm 2: Cân nặng nguyên > 1kg, khoảng cách 10–50km")
    class IntegerWeightOverOneKgDistanceMidRange {

        @Test
        @DisplayName("TC03 - 3kg, 20km → phí cân + phí khoảng cách vượt 10km")
        void tc03_threeKg_twentyKm() {
            // weightFee = 50.000 + ceil(2) * 10.000 = 70.000
            // distanceFee = (20 - 10) * 5.000 = 50.000
            // total = 120.000
            double fee = calculator.calculateFee(3.0, 20.0);
            assertThat(fee).isEqualTo(120_000.0);
        }

        @Test
        @DisplayName("TC04 - 2kg, 30km → kiểm tra cân nguyên và khoảng cách giữa")
        void tc04_twoKg_thirtyKm() {
            // weightFee = 50.000 + ceil(1) * 10.000 = 60.000
            // distanceFee = (30 - 10) * 5.000 = 100.000
            // total = 160.000
            double fee = calculator.calculateFee(2.0, 30.0);
            assertThat(fee).isEqualTo(160_000.0);
        }
    }

    // =========================================================
    // Nhóm 3: Cân nặng số lẻ, khoảng cách >= 50km
    // =========================================================
    @Nested
    @DisplayName("Nhóm 3: Cân nặng số lẻ, khoảng cách >= 50km")
    class DecimalWeightLongDistance {

        @Test
        @DisplayName("TC05 - 1.5kg, 100km → làm tròn lên cân nặng + rate 4.000/km")
        void tc05_onePointFiveKg_hundredKm() {
            // weightFee = 50.000 + ceil(0.5) * 10.000 = 50.000 + 1*10.000 = 60.000
            // distanceFee = 100 * 4.000 = 400.000
            // total = 460.000
            double fee = calculator.calculateFee(1.5, 100.0);
            assertThat(fee).isEqualTo(460_000.0);
        }

        @Test
        @DisplayName("TC06 - 2.3kg, 60km → làm tròn 1.3 lên thành 2 đơn vị")
        void tc06_twoPointThreeKg_sixtyKm() {
            // weightFee = 50.000 + ceil(1.3) * 10.000 = 50.000 + 2*10.000 = 70.000
            // distanceFee = 60 * 4.000 = 240.000
            // total = 310.000
            double fee = calculator.calculateFee(2.3, 60.0);
            assertThat(fee).isEqualTo(310_000.0);
        }
    }

    // =========================================================
    // Nhóm 4: Khoảng cách đúng ngưỡng biên 10km và 50km
    // =========================================================
    @Nested
    @DisplayName("Nhóm 4: Ngưỡng biên khoảng cách (10km, 50km)")
    class BoundaryDistances {

        @Test
        @DisplayName("TC07 - Đúng 10km → bắt đầu tính phí khoảng cách, phần vượt = 0")
        void tc07_exactlyTenKm() {
            // weightFee = 50.000 (1kg)
            // distanceFee = (10 - 10) * 5.000 = 0
            // total = 50.000
            double fee = calculator.calculateFee(1.0, 10.0);
            assertThat(fee).isEqualTo(50_000.0);
        }

        @Test
        @DisplayName("TC08 - 49km → vẫn thuộc nhóm 10–50km, tính phần vượt 10km")
        void tc08_fortyNineKm_boundaryBelow50() {
            // weightFee = 50.000 (1kg)
            // distanceFee = (49 - 10) * 5.000 = 39 * 5.000 = 195.000
            // total = 245.000
            double fee = calculator.calculateFee(1.0, 49.0);
            assertThat(fee).isEqualTo(245_000.0);
        }

        @Test
        @DisplayName("TC09 - Đúng 50km → chuyển sang rate 4.000/km cho toàn bộ khoảng cách")
        void tc09_exactlyFiftyKm() {
            // weightFee = 50.000 (1kg)
            // distanceFee = 50 * 4.000 = 200.000
            // total = 250.000
            double fee = calculator.calculateFee(1.0, 50.0);
            assertThat(fee).isEqualTo(250_000.0);
        }
    }

    // =========================================================
    // Nhóm 5: Đầu vào không hợp lệ → IllegalArgumentException
    // =========================================================
    @Nested
    @DisplayName("Nhóm 5: Đầu vào không hợp lệ")
    class InvalidInputs {

        @Test
        @DisplayName("TC10 - Cân nặng = 0 → ném IllegalArgumentException")
        void tc10_zeroWeight_throwsException() {
            assertThatThrownBy(() -> calculator.calculateFee(0, 10.0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Weight and distance must be positive");
        }

        @Test
        @DisplayName("TC11 - Cân nặng âm → ném IllegalArgumentException")
        void tc11_negativeWeight_throwsException() {
            assertThatThrownBy(() -> calculator.calculateFee(-1.0, 10.0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Weight and distance must be positive");
        }

        @Test
        @DisplayName("TC12 - Khoảng cách = 0 → ném IllegalArgumentException")
        void tc12_zeroDistance_throwsException() {
            assertThatThrownBy(() -> calculator.calculateFee(1.0, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Weight and distance must be positive");
        }

        @Test
        @DisplayName("TC13 - Khoảng cách âm → ném IllegalArgumentException")
        void tc13_negativeDistance_throwsException() {
            assertThatThrownBy(() -> calculator.calculateFee(1.0, -5.0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Weight and distance must be positive");
        }
    }
}
