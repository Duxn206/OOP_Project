// File: NormalDriver.java
package application;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NormalDriver implements DrivingStrategy {
    protected Random rand = new Random();
    protected double laneMultiplier = 1.0; 

    protected boolean isJunctionRoundabout(Junction j) {
        if (j == null) return false;
        return j.getArmCount() >= 5 || j.getClass().getSimpleName().toLowerCase().contains("roundabout");
    }

    protected boolean isVehicleOnOverpass(Vehicles v) {
        Junction start = v.getStartJunction();
        Junction end = v.getTargetJunction();
        if (start == null || end == null) return false;
        boolean isHorizontalOverpass = start.getY() == 1000 && end.getY() == 1000 && Math.min(start.getX(), end.getX()) >= 2500;
        return isHorizontalOverpass && v.x >= 3300 && v.x <= 3700;
    }

// File: NormalDriver.java (Copy đè 2 hàm này)

    @Override
    public void updateBehavior(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        if (v.getTargetJunction() == null || v.isFinished) return;
        
        // ====================================================
        // 🔥 LOGIC MỚI GỌN NHẸ: Đủ 15s + Lướt qua Cơ sở (ĐÚNG CHIỀU) là biến mất
        // ====================================================
        if (System.currentTimeMillis() - v.getSpawnTime() >= 15000) {
            for (CityMap.Facility f : cityMap.getFacilities()) {
                // Kiểm tra xem xe có đang ở gần điểm Facility không (bán kính 100px)
                if (Math.hypot(v.x - f.x, v.y - f.y) < 100) {
                    // Kiểm tra ĐÚNG CHIỀU (Đích đến của xe phải trùng với hướng đích của Facility)
                    if (v.getTargetJunction() == f.to) {
                        v.isFinished = true;      // Đánh dấu xóa
                        v.x = -9999; v.y = -9999; // Dấu xác xe ra khỏi map ngay lập tức
                        return;                   // Dừng chạy logic
                    }
                }
            }
        }
        
        keepOnTrack(v);
        handleCommonRouting(v, cityMap); 
        handleTrafficAndTrafficJams(v, cityMap, allVehicles);
    }

    protected void handleCommonRouting(Vehicles v, CityMap cityMap) {
        Junction target = v.getTargetJunction();
        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());
        double triggerRadius = isJunctionRoundabout(target) ? (target.getJunctionRadius() * 1.4) : (target.getJunctionRadius() * 0.8);

        // Bỏ qua mọi việc đếm ngã tư, tới ngã tư là lượn tìm đường mới luôn!
        if (distToTarget < triggerRadius) {
            pickNextRoad(v, cityMap); 
            if (isJunctionRoundabout(v.getStartJunction())) {
                v.setInRoundabout(true);
            }
            this.laneMultiplier = 1.0; 
        }
    }

    protected void keepOnTrack(Vehicles v) {
        Junction start = v.getStartJunction();
        Junction end = v.getTargetJunction();
        if (start == null || end == null) return;

        if (v.isInRoundabout()) {
            Junction roundabout = start; 
            double centerX = roundabout.getX();
            double centerY = roundabout.getY();
            double radius = roundabout.getJunctionRadius() * 0.85; 

            double currentAngle = Math.atan2(v.y - centerY, v.x - centerX);
            double exitAngle = Math.atan2(end.getY() - centerY, end.getX() - centerX);
            
            double adjustedExitAngle = exitAngle - 0.3; 
            double exitX = centerX + radius * Math.cos(adjustedExitAngle);
            double exitY = centerY + radius * Math.sin(adjustedExitAngle);

            if (Math.hypot(v.x - exitX, v.y - exitY) < 45) {
                v.setInRoundabout(false); 
            } else {
                currentAngle -= 0.035; 
                double idealX = centerX + radius * Math.cos(currentAngle);
                double idealY = centerY + radius * Math.sin(currentAngle);
                v.x += (idealX - v.x) * 0.18; 
                v.y += (idealY - v.y) * 0.18;
                
                double distToCenter = Math.hypot(v.x - centerX, v.y - centerY);
                double islandRadius = roundabout.getJunctionRadius() * 0.65; 
                if (distToCenter < islandRadius) {
                    double pushAngle = Math.atan2(v.y - centerY, v.x - centerX);
                    v.x = centerX + islandRadius * Math.cos(pushAngle);
                    v.y = centerY + islandRadius * Math.sin(pushAngle);
                }
                
                double targetAngle = Math.toDegrees(currentAngle) - 90;
                smoothSteering(v, targetAngle, 0.25); 
                return; 
            }
        }

        double dx = end.getX() - start.getX();
        double dy = end.getY() - start.getY();
        double length = Math.hypot(dx, dy);
        if (length < 1.0) return;

        double ux = dx / length; double uy = dy / length;
        double nx = -uy; double ny = ux;

        double progress = (v.x - start.getX()) * ux + (v.y - start.getY()) * uy;
        double laneOffset = (start.getRoadWidth() / 4.0) * laneMultiplier;
        
        if (isJunctionRoundabout(end)) {
            double distToJunc = length - progress;
            if (distToJunc < 180 && distToJunc > 0) {
                double curveFactor = (180 - distToJunc) / 180.0; 
                laneOffset += curveFactor * (end.getJunctionRadius() * 0.7); 
            }
        }
        
        double idealX = start.getX() + ux * progress + nx * laneOffset;
        double idealY = start.getY() + uy * progress + ny * laneOffset;

        v.x += (idealX - v.x) * 0.12; 
        v.y += (idealY - v.y) * 0.12;

        double targetRoadAngle = Math.toDegrees(Math.atan2(dy, dx));
        smoothSteering(v, targetRoadAngle, 0.2);
    }

    protected void smoothSteering(Vehicles v, double targetAngle, double lerpFactor) {
        double current = v.getAngle();
        double diff = targetAngle - current;
        while (diff < -180) diff += 360;
        while (diff > 180) diff -= 360;
        v.setAngle(current + diff * lerpFactor);
    }



    protected TrafficLights getCorrectTrafficLight(Vehicles v, Junction junction) {
        if (junction == null || junction.getLights() == null || junction.getLights().isEmpty()) return null;
        Junction start = v.getStartJunction();
        double roadAngleDeg = (start != null) 
            ? Math.toDegrees(Math.atan2(start.getY() - junction.getY(), start.getX() - junction.getX()))
            : v.getAngle() + 180;

        roadAngleDeg = (roadAngleDeg % 360 + 360) % 360;
        int armCount = junction.getArmCount();
        double angleStep = 360.0 / armCount;
        int bestArmIndex = 0;
        double minDiff = 360;

        for (int i = 0; i < armCount; i++) {
            double armAngle = (junction instanceof CustomJunction) 
                ? ((CustomJunction) junction).getSpecificAngles()[i] 
                : junction.getStartAngle() + i * angleStep;
            armAngle = (armAngle % 360 + 360) % 360;

            double diff = Math.abs(armAngle - roadAngleDeg);
            if (diff > 180) diff = 360 - diff;
            if (diff < minDiff) { minDiff = diff; bestArmIndex = i; }
        }
        if (bestArmIndex < junction.getLights().size()) return junction.getLights().get(bestArmIndex);
        return junction.getLights().get(0);
    }

    protected void handleTrafficAndTrafficJams(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        Junction target = v.getTargetJunction();
        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());

        if (distToTarget < target.getJunctionRadius() + 100 && distToTarget > target.getJunctionRadius() && !v.isInRoundabout()) {
            if (!(target instanceof Corner)) {
                TrafficLights light = getCorrectTrafficLight(v, target);
                if (light != null && light.getCurrentState() == LightConstants.RED && !v.isEmergency) {
                    v.setSpeed(0);
                    return; 
                }
            }
        }

        if (checkObstacleAhead(v, allVehicles, 65, 18)) {
            v.setSpeed(0);
        } else {
            if (v.getSpeed() < 3.5) v.setSpeed(v.getSpeed() + 0.1);
            laneMultiplier = Math.min(1.0, laneMultiplier + 0.05);
        }
    }

    protected boolean checkObstacleAhead(Vehicles v, List<Vehicles> allVehicles, double lookAhead, double radius) {
        double vxNormal = Math.cos(Math.toRadians(v.getAngle()));
        double vyNormal = Math.sin(Math.toRadians(v.getAngle()));
        boolean vOnOverpass = isVehicleOnOverpass(v);

        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            if (vOnOverpass != isVehicleOnOverpass(other)) continue; 

            double vecX = other.x - v.x; double vecY = other.y - v.y;
            double dist = Math.hypot(vecX, vecY);
            if (dist < lookAhead + 50) {
                double aheadDist = vecX * vxNormal + vecY * vyNormal;
                double sideDist = vecX * -vyNormal + vecY * vxNormal; 
                if (aheadDist > 0 && aheadDist < lookAhead + v.width/2 && Math.abs(sideDist) < radius) {
                    return true;
                }
            }
        }
        return false;
    }

    protected void pickNextRoad(Vehicles v, CityMap map) {
        Junction current = v.getTargetJunction();
        List<Junction> nextOptions = new ArrayList<>();
        
        for (RoadSegment seg : map.getRoadSegments()) {
            if (seg.getStartJunction() == current && seg.getEndJunction() != v.getStartJunction()) nextOptions.add(seg.getEndJunction());
            else if (seg.getEndJunction() == current && seg.getStartJunction() != v.getStartJunction()) nextOptions.add(seg.getStartJunction());
        }
        
        if (nextOptions.isEmpty()) {
            for (RoadSegment seg : map.getRoadSegments()) {
                if (seg.getStartJunction() == current) nextOptions.add(seg.getEndJunction());
                else if (seg.getEndJunction() == current) nextOptions.add(seg.getStartJunction());
            }
        }

        if (!nextOptions.isEmpty()) {
            Junction next = nextOptions.get(rand.nextInt(nextOptions.size()));
            v.setStartJunction(current); 
            v.setTargetJunction(next);
        } else {
            v.isParking = true; 
        }
    }
}