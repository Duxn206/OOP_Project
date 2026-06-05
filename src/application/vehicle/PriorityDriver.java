// File: PriorityDriver.java
package application.vehicle;

import java.util.List;

import application.map.CityMap;

public class PriorityDriver extends NormalDriver {

    @Override
    protected void handleTrafficAndTrafficJams(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        boolean vOnOverpass = isVehicleOnOverpass(v);
        
        // Quét gương chiếu hậu (Chỉ xét xe cùng tầng)
        boolean clearBlindSpot = true;
        for (Vehicles other : allVehicles) {
            if (v != other && vOnOverpass == isVehicleOnOverpass(other) && Math.hypot(v.x - other.x, v.y - other.y) < 65) {
                clearBlindSpot = false;
                break;
            }
        }

        boolean obstacleAhead = checkObstacleAhead(v, allVehicles, 130, 20); 
        boolean criticalBrake = checkObstacleAhead(v, allVehicles, 40, 12);  

        // 🔥 ĐÃ FIX: Không lấn qua làn ngược chiều (số âm). Lách đến 0.3 là vừa chạm sát vạch vàng!
        if (obstacleAhead) {
            laneMultiplier = Math.max(0.3, laneMultiplier - 0.2);
        } else if (clearBlindSpot) {
            laneMultiplier = Math.min(1.0, laneMultiplier + 0.1);
        }

        if (criticalBrake) {
            v.setSpeed(Math.max(1.0, v.getSpeed() - 0.6)); 
        } else if (obstacleAhead) {
            if (v.getSpeed() < 4.5) v.setSpeed(v.getSpeed() + 0.2); 
        } else {
            if (v.getSpeed() < 5.5) v.setSpeed(v.getSpeed() + 0.3);
        }
    }
}