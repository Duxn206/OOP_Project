// File: Car.java
package application.vehicle;

/**
 * Lớp Car (Xe con).
 * Model thuần túy, mọi việc vẽ vời đã có BasicRenderEngine lo.
 */
public class Car extends Vehicles {

    public Car(double x, double y, DrivingStrategy strategy) {
        /**
         * super(x, y, width, height, speed, angle, type, brain, isEmergency)
         * - width=40: Chiều dài xe con.
         * - height=14: Đã giảm từ 20 xuống 14 để xe nằm gọn trong làn đường.
         * - speed=3.5: Tốc độ cơ sở linh hoạt của xe con.
         * - isEmergency=false: Xe dân sự, chấp hành nghiêm chỉnh luật giao thông.
         */
        super(x, y, 40, 14, 3.5, 0, "Car", strategy, false);
    }

    // Xóa bỏ hoàn toàn @Override draw và updateBehavior.
    // Lớp cha Vehicles đã lo hết logic rồi!
}