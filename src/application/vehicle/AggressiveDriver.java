package application.vehicle;

import java.util.List;

/**
 * AggressiveDriver: Chiến thuật lái xe "Hung hãn".
 * Ưu tiên tốc độ, sẵn sàng lách làn để vượt xe chậm và giữ khoảng cách sát hơn xe thường.
 */
public class AggressiveDriver extends NormalDriver {

    // Khi gặp đèn đỏ: Phanh gấp hơn xe thường để tối ưu thời gian chờ
    @Override
    protected void applyRedLightBrake(Vehicles v) {
        v.setSpeed(Math.max(0.0, v.getSpeed() - 0.5)); 
    }

    // Tầm nhìn xa hơn (100px) để AI có đủ thời gian tính toán lách làn từ xa
    @Override
    protected double getLookAheadDistance() { return 100; } 

    /**
     * Logic chuyển làn chủ động:
     * - Nếu đang ở làn giữa (2) mà thấy cản (obstacle) -> Tìm làn trống (1 hoặc 3) để vọt.
     * - Nếu đã lách sang làn khác, chỉ quay về làn 2 khi thực sự an toàn (clearBlindSpot).
     */
    @Override
    protected void adjustLane(Vehicles v, boolean needToOvertake, boolean emergencyAhead, List<Vehicles> nearbyVehicles) {
        if (v.currentLane == 2) {
            // Chỉ lách nếu cản đường KHÔNG PHẢI là xe ưu tiên
            if (needToOvertake && !emergencyAhead) {
                int bestLane = findOvertakeLane(v, nearbyVehicles);
                // Nếu tìm được làn tốt hơn làn 2 thì chuyển
                if (bestLane != 2) v.currentLane = bestLane; 
            }
        } 
        else {
            // Sau khi vượt xong, quét radar làn giữa xem trống chưa mới được tấp vào
            if (!needToOvertake && canReturnToLane2(v, nearbyVehicles)) {
                v.currentLane = 2; 
            }
        }
    }

    /**
     * Logic điều phối tốc độ (Thanh ghi ga):
     * - criticalBrake: Phanh đứng hình nếu sắp đâm.
     * - obstacleToBrake: Rà phanh khi thấy xe phía trước (giữ trớn để lách).
     * - Tăng tốc: Bức tốc lên cao hơn baseSpeed 2.5 đơn vị khi đường trống.
     */
    @Override
    protected void adjustSpeed(Vehicles v, boolean obstacleToBrake, boolean criticalBrake) {
        // ⏱ CẬP NHẬT: Quản lý bộ đếm thời gian kẹt cho tài xế hung hãn
        if (criticalBrake || obstacleToBrake) {
            v.stuckTicks++; // Xe đang bị cản trở -> Tăng bộ đếm kẹt
        } else {
            if (v.stuckTicks > 0) v.stuckTicks -= 2; // Đường thoáng -> Giảm từ từ cục tức
        }

        if (criticalBrake) {
            // Sắp tông đít xe khác: Phanh cháy đường (0.0)
            v.setSpeed(Math.max(0.0, v.getSpeed() - 0.8)); 
        } 
        else if (obstacleToBrake) {
            // Đang gặp cản phía trước: Chỉ giảm tốc vừa phải, không dừng hẳn để giữ đà vượt
            v.setSpeed(Math.max(1.0, v.getSpeed() - 0.2)); 
        } 
        else {
            // Đường thông hè thoáng: Đạp lút ga vượt giới hạn baseSpeed lên thêm 2.5 đơn vị
            if (v.getSpeed() < v.config.baseSpeed + 2.5) {
                v.setSpeed(v.getSpeed() + 0.25); 
            }
        }
    }
    
    // Trả về tên chế độ để UI hiển thị
    @Override
    public String getModeName() { return "AGGRESSIVE"; }
}