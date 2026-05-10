<<<<<<< HEAD
// File: PriorityDriver.java
package application;

import java.util.List;

public class PriorityDriver extends NormalDriver {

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

        // 2. KHÔNG CHECK ĐÈN ĐỎ (Đặc quyền xe ưu tiên)

        // 3. Quét gương chiếu hậu (Điểm mù)
        boolean clearBlindSpot = true;
        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            if (Math.hypot(v.x - other.x, v.y - other.y) < 65) {
                clearBlindSpot = false;
                break;
            }
        }

        // 4. KIỂM TRA CHƯỚNG NGẠI VẬT PHÍA TRƯỚC
        boolean obstacleAhead = false;
        boolean criticalBrake = false;
        
        double vxNormal = Math.cos(Math.toRadians(v.getAngle()));
        double vyNormal = Math.sin(Math.toRadians(v.getAngle()));
        double lookAheadDist = 110; // Tầm nhìn cực xa để chẻ làn từ sớm
        double checkRadius = 35;

        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            
            double vecX = other.x - v.x;
            double vecY = other.y - v.y;
            double dist = Math.hypot(vecX, vecY);
            
            if (dist < 180) { 
                double aheadDist = vecX * vxNormal + vecY * vyNormal;
                double sideDist = vecX * -vyNormal + vecY * vxNormal; 

                if (aheadDist > 0 && aheadDist < lookAheadDist + v.width/2 && Math.abs(sideDist) < checkRadius) {
                    obstacleAhead = true;
                    if (aheadDist < 50) {
                        criticalBrake = true; // Sắp húc đít người ta rồi mới phanh
                    }
                    break; 
=======
package application;

public class PriorityDriver implements DrivingStrategy {
    @Override
    public void compute(Vehicles v) {
        // 1. Xe ưu tiên luôn duy trì tốc độ cao mặc định
        v.setSpeed(3.0);

        // 2. Logic rẽ: Xe cần biết mình đang ở gần Junction nào
        Junction target = v.getTargetJunction();
        if (target != null) {
            double distance = calculateDistance(v, target);

            // Nếu gần đến tâm ngã rẽ (khoảng cách < 50 pixel)
            if (distance < 50) {
                if ("LEFT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() - 3.5); // Rẽ trái
                } else if ("RIGHT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() + 3.5); // Rẽ phải
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
                }
            }
        }

<<<<<<< HEAD
        // 5. Xử lý sau khi quét
        if (criticalBrake) {
            v.setSpeed(0); 
        } else if (obstacleAhead) {
            // Đánh lái chẻ làn cực gắt sang trái (-1.0)
            laneMultiplier -= 0.15;
            if (laneMultiplier < -1.0) laneMultiplier = -1.0;
            // Vẫn giữ tốc độ cao khi lách
            if (v.getSpeed() < 4.5) v.setSpeed(v.getSpeed() + 0.2); 
        } else {
            // Tốc độ bàn thờ (Max speed 5.0)
            if (v.getSpeed() < 5.0) v.setSpeed(v.getSpeed() + 0.2);
            
            // Tấp lề nhanh dứt khoát
            if (clearBlindSpot) {
                laneMultiplier += 0.1;
                if (laneMultiplier > 1.0) laneMultiplier = 1.0;
            }
        }
    }
}
=======
        // 3. Kiểm tra xe phía trước
        Vehicles front = v.getFrontVehicle();
        if (front != null) {
            double dist = v.getDistanceTo(front);

            if (front.isPriority()) {
                // Không được vượt xe ưu tiên khác
                if (dist < 100) {
                    v.setSpeed(2.0); // giảm tốc để giữ khoảng cách an toàn
                }
            } else {
                // Xe thường phải nhường, nhưng nếu quá gần thì giảm tốc để tránh va chạm
                if (dist < 80) {
                    v.setSpeed(2.5);
                }
            }
        }

        // 4. Kiểm tra biên bản đồ

        // LƯU Ý: Xe ưu tiên KHÔNG có logic kiểm tra đèn đỏ ở đây 
        // (vì nó được quyền vượt đèn).
    }

    // Hàm phụ trợ tính khoảng cách giữa xe và ngã rẽ
    private double calculateDistance(Vehicles v, Junction j) {
        return Math.sqrt(Math.pow(v.getX() - j.getX(), 2) + Math.pow(v.getY() - j.getY(), 2));
    }
}
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
