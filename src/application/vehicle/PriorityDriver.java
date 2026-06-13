package application.vehicle;

import java.util.List;

/**
 * PriorityDriver: Chiến thuật lái xe "Ưu tiên tuyệt đối".
 * Dành cho các loại xe khẩn cấp. Có khả năng bức tốc cực nhanh, 
 * lách làn linh hoạt và buộc các xe khác phải nhường đường.
 */
public class PriorityDriver extends NormalDriver {

    // Khi gặp đèn đỏ: Xe ưu tiên chỉ giảm tốc về mức 1.5, không dừng hẳn 
    // để đảm bảo vẫn giữ được trớn khi đèn chuyển xanh hoặc lách qua ngã tư.
    @Override
    protected void applyRedLightBrake(Vehicles v) {
        v.setSpeed(Math.max(1.5, v.getSpeed() - 0.2)); 
    }

    // Tầm nhìn xa nhất trong các loại Driver (130px) để quét đường và phát còi từ xa
    @Override
    protected double getLookAheadDistance() { return 130; }

    /**
     * Logic chuyển làn dành cho xe ưu tiên:
     * - Nếu làn giữa bị cản và vật cản không phải đồng nghiệp (emergencyAhead) -> Vượt ngay.
     * - Nếu phía trước có xe ưu tiên khác -> Ngoan ngoãn xếp hàng nối đuôi, không vượt.
     */
    @Override
    protected void adjustLane(Vehicles v, boolean needToOvertake, boolean emergencyAhead, List<Vehicles> nearbyVehicles) {
        if (v.currentLane == 2) {
            // Nếu làn giữa có vật cản VÀ vật cản đó không phải xe ưu tiên -> Lách làn
            if (needToOvertake && !emergencyAhead) {
                int bestLane = findOvertakeLane(v, nearbyVehicles);
                if (bestLane != 2) v.currentLane = bestLane; 
            }
        } 
        else {
            // Nếu đã vượt xong và làn giữa đã an toàn -> Tấp về làn giữa
            if (!needToOvertake && canReturnToLane2(v, nearbyVehicles)) {
                v.currentLane = 2; 
            }
        }
    }

    /**
     * Logic điều phối tốc độ (Thanh ghi ga khẩn cấp):
     * - Tăng tốc rất mạnh (baseSpeed + 3.5) để làm nhiệm vụ nhanh nhất có thể.
     * - Phanh mượt hơn xe thường khi gặp vật cản (giữ đà tốt hơn).
     */
    @Override
    protected void adjustSpeed(Vehicles v, boolean obstacleToBrake, boolean criticalBrake) {
        // ⏱ CẬP NHẬT: Quản lý bộ đếm thời gian kẹt cho xe ưu tiên
        if (criticalBrake || obstacleToBrake) {
            v.stuckTicks++; // Xe đang bị cản trở -> Tăng bộ đếm kẹt
        } else {
            if (v.stuckTicks > 0) v.stuckTicks -= 2; // Đường thoáng -> Giảm từ từ cục tức
        }

        if (criticalBrake) {
            // Phanh khẩn cấp nếu có nguy cơ đâm trực diện (giảm 0.8)
            v.setSpeed(Math.max(0.0, v.getSpeed() - 0.8)); 
        } else if (obstacleToBrake) {
            // Gặp cản đường: Chỉ giảm tốc nhẹ (1.0) để rà phanh chờ khoảng trống lách
            v.setSpeed(Math.max(1.0, v.getSpeed() - 0.2)); 
        } else {
            // Đường thông: Đạp ga xé gió, vượt mức baseSpeed tới 3.5 đơn vị
            if (v.getSpeed() < v.config.baseSpeed + 3.5) {
                v.setSpeed(v.getSpeed() + 0.35);
            }
        }
    }

    // Trả về tên chế độ để UI nhận diện (Hiển thị nhãn trên xe)
    @Override
    public String getModeName() { return "PRIORITY"; }
}