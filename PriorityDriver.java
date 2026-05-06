package application;

public class PriorityDriver implements DrivingStrategy {
    @Override
    public void compute(Vehicles v) {
        // 1. Xe ưu tiên luôn duy trì tốc độ cao
        v.setSpeed(3.0); 
        
        // 2. Logic rẽ: Xe cần biết mình đang ở gần Junction nào
        // Giả sử trong Vehicles có một thuộc tính là targetJunction
        if (v.getTargetJunction() != null) {
            double distance = calculateDistance(v, v.getTargetJunction());
            
            // Nếu gần đến tâm ngã rẽ (khoảng cách < 50 pixel)
            if (distance < 50) {
                // Thực hiện rẽ dựa trên lộ trình đã định (PlannedRoute)
                if ("LEFT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() - 3.5); // Rẽ trái
                } else if ("RIGHT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() + 3.5); // Rẽ phải
                }
            }
        }
        
        // LƯU Ý: Xe ưu tiên KHÔNG có logic kiểm tra đèn đỏ ở đây 
        // (vì nó được quyền vượt đèn).
    }

    // Hàm phụ trợ tính khoảng cách giữa xe và ngã rẽ
    private double calculateDistance(Vehicles v, Junction j) {
        return Math.sqrt(Math.pow(v.getX() - j.getX(), 2) + Math.pow(v.getY() - j.getY(), 2));
    }
}