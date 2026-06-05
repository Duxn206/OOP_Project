// File: Bus.java
package application.vehicle;

/**
 * Lớp Bus (Xe buýt).
 * Đã lược bỏ toàn bộ code vẽ để chuyển sang BasicRenderEngine.
 * Kích thước được tinh chỉnh để nằm gọn trong làn đường.
 */
public class Bus extends Vehicles {

    public Bus(double x, double y, DrivingStrategy strategy) {
        /**
         * super(x, y, width, height, speed, angle, type, brain, isEmergency)
         * * - width=60: Chiều dài xe buýt (dài hơn xe con)
         * - height=18: Chiều ngang xe (đã thu nhỏ từ 20 xuống 18 để không cạ vạch)
         * - speed=2.5: Tốc độ cơ sở của xe buýt
         * - isEmergency=false: Xe thường, phải dừng đèn đỏ
         */
        super(x, y, 60, 18, 2.5, 0, "Bus", strategy, false);
    }

    // Không cần Override updateBehavior và draw nữa. 
    // Mọi thứ đã có lớp cha Vehicles và lớp vẽ RenderEngine lo.
}