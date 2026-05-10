<<<<<<< HEAD
// File: NormalDriver.java
package application;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * NormalDriver - Bộ não lái xe cơ bản.
 * Đi đúng làn, dừng đèn đỏ, bo cua bùng binh mượt mà và tự động biến mất khi đến đích.
 */
public class NormalDriver implements DrivingStrategy {
    protected Random rand = new Random();
    
    // Biến trạng thái làn đường: 1.0 là Làn Phải, -1.0 là Làn Trái
    protected double laneMultiplier = 1.0; 

    @Override
    public void updateBehavior(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        if (v.getTargetJunction() == null) return;
        keepOnTrack(v);
        handleTrafficAndTrafficJams(v, cityMap, allVehicles);
    }

    /**
     * Logic "Nam châm" để giữ xe trên làn đường mượt mà
     */
    protected void keepOnTrack(Vehicles v) {
        Junction start = v.getStartJunction();
        Junction end = v.getTargetJunction();
        if (start == null || end == null) return;

        double dx = end.getX() - start.getX();
        double dy = end.getY() - start.getY();
        double length = Math.hypot(dx, dy);
        if (length < 1.0) return;

        double ux = dx / length;
        double uy = dy / length;
        double nx = -uy;
        double ny = ux;

        double vx = v.x - start.getX();
        double vy = v.y - start.getY();
        double progress = vx * ux + vy * uy;

        double laneOffset = (start.getRoadWidth() / 4.0) * laneMultiplier;
        double idealX = start.getX() + ux * progress + nx * laneOffset;
        double idealY = start.getY() + uy * progress + ny * laneOffset;

        v.x += (idealX - v.x) * 0.08;
        v.y += (idealY - v.y) * 0.08;
        v.setAngle(Math.toDegrees(Math.atan2(dy, dx)));
    }

    /**
     * Logic xử lý ngã tư, đèn đỏ và chống kẹt xe
     */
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

        // ====================================================================
        // 2. LOGIC ĐÈN ĐỎ
        // ====================================================================
        if (distToTarget < target.getJunctionRadius() + 100 && distToTarget > target.getJunctionRadius()) {
            if (!(target instanceof Corner)) {
                if (target.getLights() != null && !target.getLights().isEmpty()) {
                    TrafficLights light = target.getLights().get(0); 
                    if (light.getCurrentState() == LightConstants.RED && !v.isEmergency) {
                        v.setSpeed(0); // Phanh chờ đèn
                        return; 
                    }
                }
            }
        }

        // ====================================================================
        // 3. LOGIC CHỐNG KẸT XE (Kiểm tra hộp va chạm bằng Vector)
        // ====================================================================
        boolean obstacleAhead = false;
        double vxNormal = Math.cos(Math.toRadians(v.getAngle()));
        double vyNormal = Math.sin(Math.toRadians(v.getAngle()));
        double lookAheadDist = 65; 
        double checkRadius = 18; 
        
        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            
            double vecX = other.x - v.x;
            double vecY = other.y - v.y;
            double dist = Math.hypot(vecX, vecY);
            
            if (dist < 120) { 
                double aheadDist = vecX * vxNormal + vecY * vyNormal;
                double sideDist = vecX * -vyNormal + vecY * vxNormal; 

                // Nếu có xe nằm trong hộp bảo vệ trước mặt
                if (aheadDist > 0 && aheadDist < lookAheadDist + v.width/2 && Math.abs(sideDist) < checkRadius) {
                    obstacleAhead = true;
                    break; 
                }
            }
        }

        // Quyết định tốc độ
        if (obstacleAhead) {
            v.setSpeed(0); // Bị kẹt -> Dừng
        } else {
            if (v.getSpeed() < 3.5) v.setSpeed(v.getSpeed() + 0.1); // Tăng tốc lên Max
            
            // Từ từ kéo vô lăng về làn phải (1.0)
            laneMultiplier += 0.05;
            if (laneMultiplier > 1.0) laneMultiplier = 1.0;
        }
    }

    /**
     * Bốc thăm chọn đường đi tiếp theo
     */
    protected void pickNextRoad(Vehicles v, CityMap map) {
        Junction current = v.getTargetJunction();
        List<Junction> nextOptions = new ArrayList<>();
        
        // Quét tìm tất cả đường nối với ngã tư hiện tại (loại bỏ đường vừa đi ra)
        for (RoadSegment seg : map.getRoadSegments()) {
            if (seg.getStartJunction() == current && seg.getEndJunction() != v.getStartJunction()) {
                nextOptions.add(seg.getEndJunction());
            } else if (seg.getEndJunction() == current && seg.getStartJunction() != v.getStartJunction()) {
                nextOptions.add(seg.getStartJunction());
            }
        }
        
        if (!nextOptions.isEmpty()) {
            Junction next = nextOptions.get(rand.nextInt(nextOptions.size()));
            v.setStartJunction(current);
            v.setTargetJunction(next);
            
            // Cập nhật hướng xoay của xe về ngã tư mới
            double dx = next.getX() - current.getX();
            double dy = next.getY() - current.getY();
            v.setAngle(Math.toDegrees(Math.atan2(dy, dx)));
        } else {
            v.isFinished = true; // Đường cụt, dọn dẹp xe
        }
    }
}
=======
package application;

public class NormalDriver implements DrivingStrategy {
    @Override
    public void compute(Vehicles v) {
        Junction target = v.getTargetJunction();
        if (target != null) {
            double distance = calculateDistance(v, target);

            // Lấy đèn giao thông theo hướng xe (tránh lỗi index)
            TrafficLights light = null;
            if (!target.getLights().isEmpty()) {
                int roadIndex = (int)Math.round(v.getAngle() / 72.0) % target.getLights().size();
                if (roadIndex < 0) roadIndex += target.getLights().size();
                light = target.getLights().get(roadIndex);
            }

            // 1. Check đèn giao thông
            if (light != null && distance < 100) {
                if (light.getCurrentState() == LightConstants.RED) {
                    v.setSpeed(0); // Dừng hẳn khi đèn đỏ
                } else if (light.getCurrentState() == LightConstants.YELLOW) {
                    v.setSpeed(0.7); // Đi chậm khi đèn vàng
                } else {
                    v.setSpeed(1.5); // Tốc độ bình thường khi đèn xanh
                }
            } else {
                v.setSpeed(1.5);
            }

            // 2. Logic rẽ
            if (distance < 50 && v.getSpeed() > 0) {
                if ("LEFT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() - 3.0);
                } else if ("RIGHT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() + 3.0);
                }
            }

            // 3. Nhường xe ưu tiên
            Vehicles front = v.getFrontVehicle();
            if (front != null && front.isPriority() && v.getDistanceTo(front) < 120) {
                v.setSpeed(0); // Dừng hẳn để nhường xe ưu tiên
            }
        } else {
            v.setSpeed(1.5);
        }


    }

    private double calculateDistance(Vehicles v, Junction j) {
        return Math.sqrt(Math.pow(v.getX() - j.getX(), 2) + Math.pow(v.getY() - j.getY(), 2));
    }
}
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
