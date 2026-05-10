<<<<<<< HEAD

package application;

public class MotorBike extends Vehicles {
    public MotorBike(double x, double y, DrivingStrategy strategy) {
        // x, y, width=20, height=13, speed=2.0, angle=0, type="MotorBike", strategy, isEmergency=false
        super(x, y, 20, 13, 2.0, 0, "MotorBike", strategy, false);
=======
package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class MotorBike extends Vehicles {
    public MotorBike(double x, double y, DrivingStrategy strategy) {
        // Xe thường isEmergency = false
        super(x, y, 20, 15, 2.0, 0, "MotorBike", strategy, false);
    }

    @Override
    public void updateBehavior() {
        // Sửa driverType thành driverBrain
        if (this.driverBrain != null) {
            this.driverBrain.compute(this);
        }
    }

    @Override
    public void draw(GraphicsContext gc, boolean isGraphicMode, double scale) {
        if (!isGraphicMode) {
            gc.save(); 

            // 1. Tính toán tâm xe
            double centerX = (x + width / 2) * scale;
            double centerY = (y + height / 2) * scale;

            // 2. Di chuyển hệ tọa độ đến tâm xe và xoay
            gc.translate(centerX, centerY);
            gc.rotate(this.angle); 

            // 3. Vẽ thân xe (Tọa độ 0,0 là tâm xe)
            gc.setFill(Color.BLACK);
            gc.fillRect(-width * scale / 2, -height * scale / 2, width * scale, height * scale);

            // 4. Vẽ tên xe (Không xoay để chữ dễ đọc)
            gc.setFill(Color.BLACK);
            gc.fillText("Motorbike", x * scale, (y * scale) - 5);
        }
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
    }
}