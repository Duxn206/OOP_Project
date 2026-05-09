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
                }
            }
        }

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
