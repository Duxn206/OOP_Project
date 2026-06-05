// File: AggressiveDriver.java
package application.vehicle;

import java.util.List;

import application.map.CityMap;
import application.map.Corner;
import application.map.Junction;
import application.map.LightConstants;
import application.map.TrafficLights;

public class AggressiveDriver extends NormalDriver {

    @Override
    protected void handleTrafficAndTrafficJams(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        Junction target = v.getTargetJunction();
        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());

        if (distToTarget < target.getJunctionRadius() + 50 && distToTarget > target.getJunctionRadius() && !v.isInRoundabout()) {
            if (!(target instanceof Corner)) {
                TrafficLights light = getCorrectTrafficLight(v, target);
                if (light != null && light.getCurrentState() == LightConstants.RED && !v.isEmergency) {
                    v.setSpeed(Math.max(0, v.getSpeed() - 0.5)); 
                    return; 
                }
            }
        }

        boolean vOnOverpass = isVehicleOnOverpass(v);
        boolean clearBlindSpot = true;
        for (Vehicles other : allVehicles) {
            if (v != other && vOnOverpass == isVehicleOnOverpass(other) && Math.hypot(v.x - other.x, v.y - other.y) < 60) {
                clearBlindSpot = false;
                break;
            }
        }

        boolean obstacleAhead = checkObstacleAhead(v, allVehicles, 100, 18);
        boolean criticalBrake = checkObstacleAhead(v, allVehicles, 40, 12);

        // Nhường xe ưu tiên (Cũng chỉ nhường nếu ở cùng tầng)
        if (!criticalBrake && obstacleAhead) {
            double vxNormal = Math.cos(Math.toRadians(v.getAngle()));
            double vyNormal = Math.sin(Math.toRadians(v.getAngle()));
            for (Vehicles other : allVehicles) {
                if (v == other || vOnOverpass != isVehicleOnOverpass(other)) continue;
                
                double vecX = other.x - v.x; double vecY = other.y - v.y;
                double aheadDist = vecX * vxNormal + vecY * vyNormal;
                double sideDist = vecX * -vyNormal + vecY * vxNormal; 

                if (aheadDist > 0 && aheadDist < 80 + v.width/2 && Math.abs(sideDist) < 15 && other.isEmergency) {
                    criticalBrake = true;
                    break; 
                }
            }
        }

        // 🔥 ĐÃ FIX: Giữ xe ở làn cùng chiều (>= 0.3)
        if (obstacleAhead) {
            laneMultiplier = Math.max(0.3, laneMultiplier - 0.15); 
        } else if (clearBlindSpot) {
            laneMultiplier = Math.min(1.0, laneMultiplier + 0.05);
        }

        if (criticalBrake) {
            v.setSpeed(Math.max(0, v.getSpeed() - 0.5)); 
        } else if (obstacleAhead) {
            if (v.getSpeed() < 4.2) v.setSpeed(v.getSpeed() + 0.15); 
        } else {
            if (v.getSpeed() < 5.0) v.setSpeed(v.getSpeed() + 0.2); 
        }
    }
}