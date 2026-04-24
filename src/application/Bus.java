package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Bus extends Vehicles {
    public Bus(double x, double y, DrivingStrategy strategy) {
        // Xe thường isEmergency = false
        super(x, y, 70, 20, 2.0, 0, "Bus", strategy, false);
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
            gc.setFill(Color.YELLOW); 
            gc.fillRect(-width * scale / 2, -height * scale / 2, width * scale, height * scale);


            // 4. Vẽ kính chắn gió (Mũi xe)
            gc.setFill(Color.LIGHTBLUE);
            gc.fillRect(width * scale / 6, -height * scale / 2, width * scale / 3, height * scale);

            gc.restore(); 

            // 5. Vẽ tên xe (Không xoay để chữ dễ đọc)
            gc.setFill(Color.YELLOW);
            gc.fillText("Bus", x * scale, (y * scale) - 5);
        }
    }
}