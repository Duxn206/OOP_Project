package application;

public class NormalDriver implements DrivingStrategy {
    @Override
    public void compute(Vehicles v) {
        if (v.getTargetJunction() != null) {
            double distance = calculateDistance(v, v.getTargetJunction());
            TrafficLights light = v.getTargetJunction().getLights().get(0);

            // 1. Check đèn giao thông
            if (distance < 100) { // Khi tiến gần ngã rẽ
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
        } else {
            v.setSpeed(1.5);
        }
    }

    private double calculateDistance(Vehicles v, Junction j) {
        return Math.sqrt(Math.pow(v.getX() - j.getX(), 2) + Math.pow(v.getY() - j.getY(), 2));
    }
}