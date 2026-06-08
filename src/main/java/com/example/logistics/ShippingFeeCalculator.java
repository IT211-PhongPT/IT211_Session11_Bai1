package com.example.logistics;

import org.springframework.stereotype.Component;

/**
 * Tính phí vận chuyển dựa trên cân nặng (kg) và khoảng cách (km).
 *
 * Quy tắc nghiệp vụ:
 *  - Phí cơ bản cho 1kg đầu tiên: 50.000 VND
 *  - Mỗi kg tiếp theo (hoặc phân số của kg) tính thêm: 10.000 VND
 *  - Khoảng cách < 10km   : không tính thêm phí khoảng cách
 *  - 10km <= distance < 50km: tính thêm 5.000 VND/km (chỉ phần vượt 10km)
 *  - distance >= 50km      : tính thêm 4.000 VND/km (toàn bộ khoảng cách)
 */
@Component
public class ShippingFeeCalculator {

    public double calculateFee(double weightKg, double distanceKm) {
        if (weightKg <= 0 || distanceKm <= 0) {
            throw new IllegalArgumentException("Weight and distance must be positive");
        }

        // ---- Phí theo cân nặng ----
        // FIX: dùng Math.ceil thay vì Math.floor để làm tròn lên
        // Ví dụ: 1.5kg → ceil(0.5) = 1 đơn vị thêm → 50.000 + 10.000 = 60.000
        double weightFee;
        if (weightKg <= 1) {
            weightFee = 50_000;
        } else {
            weightFee = 50_000 + (Math.ceil(weightKg - 1) * 10_000);
        }

        // ---- Phí theo khoảng cách ----
        // FIX: chỉ tính phần khoảng cách vượt ngưỡng, không nhân toàn bộ distance
        // Ví dụ: 49km → (49 - 10) * 5000 = 195.000 (không phải 49 * 5000 = 245.000)
        double distanceFee;
        if (distanceKm < 10) {
            distanceFee = 0;
        } else if (distanceKm < 50) {
            // Chỉ tính phần vượt 10km
            distanceFee = (distanceKm - 10) * 5_000;
        } else {
            // Từ 50km trở lên: tính toàn bộ khoảng cách theo rate 4.000/km
            distanceFee = distanceKm * 4_000;
        }

        return weightFee + distanceFee;
    }
}
