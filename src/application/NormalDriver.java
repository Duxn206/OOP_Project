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
