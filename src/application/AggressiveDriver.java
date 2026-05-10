// File: AggressiveDriver.java
package application;

import java.util.List;

/**
 * Tài xế "hổ báo": 
 * - Phóng nhanh, tăng tốc lẹ.
 * - Phanh cực trễ khi gặp đèn đỏ.
 * - Thích bám đuôi sát (tailgating) và lách ra để vượt.
 */
public class AggressiveDriver extends NormalDriver {

    @Override
    protected void handleIntersectionAndLogic(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        Junction target = v.getTargetJunction();
        if (target == null) return;

        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());

        // ========================================================
        // 1. CHUYỂN HƯỚNG KHI ĐẾN GIAO LỘ (Dùng lại não của NormalDriver)
        // ========================================================
        if (distToTarget < target.getJunctionRadius() * 0.8) {
            pickNextRoad(v, cityMap);
            return;
        }

        // ========================================================
        // 2. LOGIC ĐÈN ĐỎ (Phanh gấp, sát vạch mới thèm phanh)
        // ========================================================
        // NormalDriver phanh từ khoảng cách 100, Aggressive phanh ở khoảng cách 50
        if (distToTarget < target.getJunctionRadius() + 50 && distToTarget > target.getJunctionRadius()) {
            if (!(target instanceof Corner)) {
                if (target.getLights() != null && !target.getLights().isEmpty()) {
                    TrafficLights light = target.getLights().get(0); 
                    if (light.getCurrentState() == LightConstants.RED && !v.isEmergency) {
                        v.setSpeed(0); // Phanh cháy lốp
                        return; 
                    }
                }
            }
        }

        // ========================================================
        // 3. LOGIC NÉ XE (Bám đuôi sát, hở ra là lách)
        // ========================================================
        Vehicles obstacle = null;
        double minSafeDist = 70; // Tầm nhìn rất ngắn, thích đi sát xe trước

        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            double d = Math.hypot(v.x - other.x, v.y - other.y);
            
            if (d < minSafeDist && isAhead(v, other)) {
                obstacle = other;
                minSafeDist = d;
            }
        }

        if (obstacle != null) {
            if (obstacle.isEmergency) { 
                v.setSpeed(0); 
                return; 
            } 
            
            // Nếu quá sát (dưới 30) thì mới phanh, còn không thì cố tình lách
            if (minSafeDist < 30) {
                v.setSpeed(0); 
            } else {
                láchQuaVatCan(v, obstacle); 
                v.setSpeed(obstacle.getSpeed() * 1.1); // Tăng tốc cố vượt xe trước
            }
        } else {
            // Đường trống -> Đạp ga sát ván (Max speed = 4.5)
            if (v.getSpeed() < 4.5) v.setSpeed(v.getSpeed() + 0.15);
        }
    }

    /**
     * Thuật toán lách xe (Swerve)
     */
    private void láchQuaVatCan(Vehicles v, Vehicles obstacle) {
        double rad = Math.toRadians(v.getAngle());
        double lateralForce = 1.2; // Lực đánh lái sang hai bên
        
        // Đẩy tọa độ xe trượt sang lề trái một chút để lách
        v.x -= Math.sin(rad) * lateralForce;
        v.y += Math.cos(rad) * lateralForce;
    }
}