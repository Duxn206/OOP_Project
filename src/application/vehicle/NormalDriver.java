// File: NormalDriver.java
package application.vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import application.map.CityMap;
import application.map.Corner;
import application.map.CustomJunction;
import application.map.Junction;
import application.map.LightConstants;
import application.map.RoadSegment;
import application.map.TrafficLights;

public class NormalDriver implements DrivingStrategy {
    protected Random rand = new Random();
    protected double laneMultiplier = 1.0; 


    protected boolean isVehicleOnOverpass(Vehicles v) {
        Junction start = v.getStartJunction();
        Junction end = v.getTargetJunction();
        if (start == null || end == null) return false;
        boolean isHorizontalOverpass = start.getY() == 1000 && end.getY() == 1000 && Math.min(start.getX(), end.getX()) >= 2500;
        return isHorizontalOverpass && v.x >= 3300 && v.x <= 3700;
    }

// File: NormalDriver.java
@Override
    public void updateBehavior(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        if (v.getTargetJunction() == null || v.isFinished) return;
        
        // 1. 🔥 AI VỀ NHÀ ĐỖ XE
        if (v.isParking) {
            CityMap.Facility f = (CityMap.Facility) v.targetFacility;
            
            double dxNgo = f.iX - f.bX;
            double dyNgo = f.iY - f.bY;
            double lenNgo = Math.hypot(dxNgo, dyNgo);
            double ux = dxNgo / lenNgo; double uy = dyNgo / lenNgo;
            double nx = -uy; double ny = ux;

            // 🔥 ĐÃ FIX: Offset 30px
            double parkX = f.bX - nx * 30;
            double parkY = f.bY - ny * 30;

            if (Math.hypot(v.x - parkX, v.y - parkY) < 45) {
                v.isFinished = true; 
                v.x = -9999; v.y = -9999;
                return;
            }

            double turnX = f.iX - nx * 30;
            double turnY = f.iY - ny * 30;

            double progressIntoAlley = ((v.x - turnX) * (-ux) + (v.y - turnY) * (-uy));

            if (progressIntoAlley < 0 && Math.hypot(v.x - turnX, v.y - turnY) > 50) {
                keepOnTrack(v); 
                v.setSpeed(Math.max(v.getSpeed() - 0.02, 1.5)); 
            } else {
                double targetAngle = Math.toDegrees(Math.atan2(parkY - v.y, parkX - v.x));
                smoothSteering(v, targetAngle, 0.15); 
                v.setSpeed(Math.max(v.getSpeed() - 0.05, 1.0)); 
            }
            
            v.x += Math.cos(Math.toRadians(v.getAngle())) * (v.getSpeed() * 0.2);
            v.y += Math.sin(Math.toRadians(v.getAngle())) * (v.getSpeed() * 0.2);
            return;
        }

        // 2. 🔥 AI RA NGÕ
        if (v.isEmerging) {
            CityMap.Facility f = (CityMap.Facility) v.targetFacility;
            
            double dxNgo = f.iX - f.bX;
            double dyNgo = f.iY - f.bY;
            double lenNgo = Math.hypot(dxNgo, dyNgo);
            double ux = dxNgo / lenNgo; double uy = dyNgo / lenNgo;
            double nx = -uy; double ny = ux;
            
            // 🔥 ĐÃ FIX: Offset 30px
            double exitX = f.iX + nx * 30;
            double exitY = f.iY + ny * 30;

            double dxM = f.to.getX() - f.from.getX();
            double dyM = f.to.getY() - f.from.getY();
            double lenM = Math.hypot(dxM, dyM);
            double mx = dxM / lenM; double my = dyM / lenM;
            double mnx = -my; double mny = mx;
            double laneOffset = f.from.getRoadWidth() / 4.0;

            double targetX = f.iX + mnx * laneOffset + mx * 80;
            double targetY = f.iY + mny * laneOffset + my * 80;

            double dotMain = (v.x - exitX) * mx + (v.y - exitY) * my;
            double distToMainLine = Math.abs((v.x - f.from.getX()) * mnx + (v.y - f.from.getY()) * mny);

            if (dotMain > 30 && distToMainLine <= laneOffset + 15) {
                v.isEmerging = false; 
            } else {
                double distToExit = Math.hypot(v.x - exitX, v.y - exitY);

                if (distToExit > 60) {
                    double alleyAngle = Math.toDegrees(Math.atan2(dyNgo, dxNgo));
                    smoothSteering(v, alleyAngle, 0.4);
                } 
                else {
                    double targetAngle = Math.toDegrees(Math.atan2(targetY - v.y, targetX - v.x));
                    smoothSteering(v, targetAngle, 0.12); 
                }
                
                v.setSpeed(Math.min(v.getSpeed() + 0.05, 1.8)); 
                v.x += Math.cos(Math.toRadians(v.getAngle())) * (v.getSpeed() * 0.2);
                v.y += Math.sin(Math.toRadians(v.getAngle())) * (v.getSpeed() * 0.2);
                return; 
            }
        }

        // 3. ĐI BỤI TÌM ĐƯỜNG VỀ NHÀ
        if (System.currentTimeMillis() - v.getSpawnTime() >= 15000) {
            for (CityMap.Facility f : cityMap.getFacilities()) {
                if (v.getTargetJunction() == f.to) {
                    if (Math.hypot(v.x - f.iX, v.y - f.iY) < 70) {
                        double dx = f.to.getX() - f.from.getX();
                        double dy = f.to.getY() - f.from.getY();
                        if ((f.iX - v.x) * dx + (f.iY - v.y) * dy > 0) {
                            v.isParking = true;
                            v.targetFacility = f;
                            break;
                        }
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
        double triggerRadius = target.isRoundabout() ? (target.getJunctionRadius() * 1.4) : (target.getJunctionRadius() * 0.8);
        if (distToTarget < triggerRadius) {
            pickNextRoad(v, cityMap);
            if (v.getStartJunction().isRoundabout()) {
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
        
        if (end.isRoundabout()) {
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

        // Nếu xe đang chui ngõ hoặc rẽ vào nhà, TẦM NHÌN CHỐNG VA CHẠM bị thu ngắn (còn 25px) để khỏi kẹt nhau
        double lookAhead = (v.isEmerging || v.isParking) ? 25 : 65;
        
        if (checkObstacleAhead(v, allVehicles, lookAhead, 18)) {
            if (v.isEmerging || v.isParking) {
                v.setSpeed(Math.max(0.5, v.getSpeed() - 0.1)); // Chỉ đi chậm lại chứ không phanh chết
            } else {
                v.setSpeed(0);
            }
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
 // Gom chung thuật toán soi gương chiếu hậu cho tất cả các con kế thừa xài
    protected boolean isBlindSpotClear(Vehicles v, List<Vehicles> allVehicles, double radius) {
        boolean vOnOverpass = isVehicleOnOverpass(v);
        for (Vehicles other : allVehicles) {
            if (v != other && vOnOverpass == isVehicleOnOverpass(other) && 
                Math.hypot(v.x - other.x, v.y - other.y) < radius) {
                return false; // Phát hiện có xe bên cạnh
            }
        }
        return true; // Gương chiếu hậu an toàn
    }
    public String getModeName() { return "NORMAL"; }
}