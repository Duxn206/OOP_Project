// File: AggressiveDriver.java
package application;

import java.util.List;

public class AggressiveDriver extends NormalDriver {

    @Override
    protected void handleTrafficAndTrafficJams(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        Junction target = v.getTargetJunction();
        if (target == null) return;
        
        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());

        // ====================================================================
        // 1. ĐẾN GIAO LỘ: Kiểm tra số ngã tư đã đi và rẽ
        // ====================================================================
        if (distToTarget < target.getJunctionRadius() * 1.2) {
            v.junctionsPassed++;
            
            if (v.junctionsPassed >= v.junctionLimit) {
                v.isFinished = true; // Báo hiệu đã đến đích
                v.setSpeed(0);
                return; // Dừng lại, biến mất
            } else {
                pickNextRoad(v, cityMap); // Chọn đường mới
                this.laneMultiplier = 1.0; // Ép xe bám lề phải để bo cua
                return;
            }
        }

        // 2. Logic đèn đỏ (Phanh gấp, sát vạch mới phanh)
        if (distToTarget < target.getJunctionRadius() + 50 && distToTarget > target.getJunctionRadius()) {
            if (!(target instanceof Corner)) {
                if (target.getLights() != null && !target.getLights().isEmpty()) {
                    TrafficLights light = target.getLights().get(0); 
                    if (light.getCurrentState() == LightConstants.RED && !v.isEmergency) {
                        v.setSpeed(0); 
                        return; 
                    }
                }
            }
        }

        // 3. Quét gương chiếu hậu (Điểm mù)
        boolean clearBlindSpot = true;
        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            if (Math.hypot(v.x - other.x, v.y - other.y) < 60) {
                clearBlindSpot = false;
                break;
            }
        }

        // 4. KIỂM TRA CHƯỚNG NGẠI VẬT PHÍA TRƯỚC (Dùng Vector chuẩn xác)
        boolean obstacleAhead = false;
        boolean criticalBrake = false;
        
        double vxNormal = Math.cos(Math.toRadians(v.getAngle()));
        double vyNormal = Math.sin(Math.toRadians(v.getAngle()));
        double lookAheadDist = 80; // Nhìn xa hơn NormalDriver để chuẩn bị lách
        double checkRadius = 30;

        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            
            double vecX = other.x - v.x;
            double vecY = other.y - v.y;
            double dist = Math.hypot(vecX, vecY);
            
            if (dist < 150) { 
                double aheadDist = vecX * vxNormal + vecY * vyNormal;
                double sideDist = vecX * -vyNormal + vecY * vxNormal; 

                // Nếu có xe nằm trong vùng hộp chữ nhật phía trước
                if (aheadDist > 0 && aheadDist < lookAheadDist + v.width/2 && Math.abs(sideDist) < checkRadius) {
                    obstacleAhead = true;
                    // Nếu quá sát (dưới 45px) HOẶC xe phía trước là xe ưu tiên -> Buộc phải phanh cháy lốp
                    if (aheadDist < 45 || other.isEmergency) {
                        criticalBrake = true;
                    }
                    break; 
                }
            }
        }

        // 5. Xử lý sau khi quét
        if (criticalBrake) {
            v.setSpeed(0); // Quá nguy hiểm, phanh gấp!
        } else if (obstacleAhead) {
            // Lách sang trái
            laneMultiplier -= 0.1;
            if (laneMultiplier < -1.0) laneMultiplier = -1.0;
            // Cố tình tăng tốc bứt lên
            if (v.getSpeed() < 4.0) v.setSpeed(v.getSpeed() + 0.1); 
        } else {
            // Đường trống -> Max speed 4.5
            if (v.getSpeed() < 4.5) v.setSpeed(v.getSpeed() + 0.15);
            
            // Chỉ tấp về lề khi đã thoát khỏi xe bên cạnh
            if (clearBlindSpot) {
                laneMultiplier += 0.05;
                if (laneMultiplier > 1.0) laneMultiplier = 1.0;
            }
        }
    }
}