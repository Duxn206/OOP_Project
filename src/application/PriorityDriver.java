// File: PriorityDriver.java
package application;

import java.util.List;

public class PriorityDriver extends NormalDriver {

    @Override
    protected void handleIntersectionAndLogic(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        Junction target = v.getTargetJunction();
        if (target == null) return;

        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());

        // 1. CHUYỂN HƯỚNG
        if (distToTarget < target.getJunctionRadius() * 0.8) {
            pickNextRoad(v, cityMap);
            return;
        }

        // 2. KHÔNG QUAN TÂM ĐÈN ĐỎ (Bỏ hẳn logic check đèn)

        // 3. NÉ XE (Lách liên tục, còi hú)
        Vehicles obstacle = null;
        double minSafeDist = 100; // Tầm nhìn xa hơn để chuẩn bị lách

        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            double d = Math.hypot(v.x - other.x, v.y - other.y);
            if (d < minSafeDist && isAhead(v, other)) {
                obstacle = other;
                minSafeDist = d;
            }
        }

        if (obstacle != null) {
            láchQuaVatCan(v, obstacle);
            v.setSpeed(Math.max(v.getSpeed() * 0.98, 3.5)); // Duy trì tốc độ cao khi lách
        } else {
            // Tốc độ bàn thờ
            if (v.getSpeed() < 5.0) v.setSpeed(v.getSpeed() + 0.2);
        }
    }

    private void láchQuaVatCan(Vehicles v, Vehicles obstacle) {
        double rad = Math.toRadians(v.getAngle());
        v.x -= Math.sin(rad) * 1.5;
        v.y += Math.cos(rad) * 1.5;
    }
}