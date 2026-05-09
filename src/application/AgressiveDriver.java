package application;

public class AgressiveDriver implements DrivingStrategy {
    @Override
    public void compute(Vehicles v) {
        // 1. Kiểm tra ngã rẽ mục tiêu
        Junction target = v.getTargetJunction();
        if (target != null) {
            double distance = calculateDistance(v, target);

            // Lấy đèn giao thông theo hướng xe (tránh IndexOutOfBounds)
            TrafficLights light = null;
            if (!target.getLights().isEmpty()) {
                int roadIndex = (int)Math.round(v.getAngle() / 72.0) % target.getLights().size();
                if (roadIndex < 0) roadIndex += target.getLights().size();
                light = target.getLights().get(roadIndex);
            }

            // 2. Xử lý tốc độ theo đèn
            if (light != null && distance < 150 && light.getCurrentState() != LightConstants.GREEN) {
                v.setSpeed(1.5); // giảm tốc khi gần đèn đỏ/vàng
            } else {
                v.setSpeed(3.0); // chạy nhanh khi đèn xanh hoặc ở xa
            }

            // 3. Logic rẽ khi vào tâm ngã rẽ
            if (distance < 50) {
                if ("LEFT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() - 4.0);
                } else if ("RIGHT".equals(v.getPlannedRoute())) {
                    v.setAngle(v.getAngle() + 4.0);
                }
            }

            // 4. Kiểm tra xe phía trước để vượt
         // Giả sử biến 'v' là đối tượng xe hiện tại (AgressiveDriver điều khiển)
         // và 'front' là xe đang đi phía trước

         Vehicles front = v.getFrontVehicle();

         if (front != null) {
             double distance1 = v.getDistanceTo(front);

             // 1. Kiểm tra khoảng cách an toàn (ví dụ < 100 đơn vị)
             if (distance1 < 100) {
                 
                 // 2. Chỉ cố gắng vượt nếu xe phía trước KHÔNG PHẢI xe ưu tiên
                 if (!front.isPriority()) {
                     
                     // 3. Kiểm tra xem có đủ điều kiện/khoảng trống để chuyển làn không
                     if (v.canChangeLane()) {
                         v.changeLane();
                         v.setSpeed(3.5); // Tăng tốc để vượt qua nhanh chóng
                         System.out.println("Đang vượt xe thường...");
                     } 
                     else {
                         // 4. Có xe thường nhưng không có khoảng trống để vượt -> Giảm tốc
                         v.setSpeed(front.getSpeed() * 0.8); 
                         System.out.println("Không có khoảng trống, đang giảm tốc bám đuôi...");
                     }
                 } 
                 else {
                     // 5. Nếu xe phía trước là xe ưu tiên (Ambulance,...) -> Không được vượt, phải giảm tốc
                     v.setSpeed(front.getSpeed() * 0.9);
                     System.out.println("Xe ưu tiên phía trước, giảm tốc giữ khoảng cách.");
                 }
             }
         } else {
             // Không có xe phía trước, duy trì tốc độ bình thường
             v.setSpeed(2.0);
         }
        }}

    private double calculateDistance(Vehicles v, Junction j) {
        return Math.sqrt(Math.pow(v.getX() - j.getX(), 2) + Math.pow(v.getY() - j.getY(), 2));
    }
    
}
