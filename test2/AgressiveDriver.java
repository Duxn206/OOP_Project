package application;

public class AgressiveDriver implements DrivingStrategy {
    @Override
    public void compute(Vehicles v) {
        // 1. Kiểm tra đèn giao thông tại ngã rẽ mục tiêu
        if (v.getTargetJunction() != null) {
            double distance = calculateDistance(v, v.getTargetJunction());
            
            // Giả sử lấy đèn đầu tiên của ngã rẽ để xét
            TrafficLights light = v.getTargetJunction().getLights().get(0);

            // Nếu gặp đèn đỏ/vàng ở khoảng cách gần thì chỉ giảm tốc chứ không dừng
            if (distance < 150 && light.getCurrentState() != LightConstants.GREEN) {
                v.setSpeed(1.5); 
            } else {
                v.setSpeed(3.0); // Chạy nhanh khi đèn xanh hoặc ở xa
            }

            // 2. Logic rẽ khi vào tâm ngã rẽ
            if (distance < 50) {
                if ("LEFT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() - 4.0); // Rẽ gắt hơn
                } else if ("RIGHT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() + 4.0);
                }
            }
        } else {
            v.setSpeed(3.0); // Không có ngã rẽ phía trước thì cứ phóng nhanh
        }
    }

    private double calculateDistance(Vehicles v, Junction j) {
        return Math.sqrt(Math.pow(v.getX() - j.getX(), 2) + Math.pow(v.getY() - j.getY(), 2));
    }
}