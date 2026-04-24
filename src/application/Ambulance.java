package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Ambulance extends Vehicles {
    public Ambulance(double x, double y) {
        super(x, y, 60, 20, 4.0, 0, "Ambulance", new PriorityDriver(), true);
    }

    @Override
    public void updateBehavior() {
        if (this.driverBrain != null) {
            this.driverBrain.compute(this);
        }
    } // <-- Nhớ đóng ngoặc ở đây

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
            gc.setFill(Color.WHITE); 
            gc.fillRect(-width * scale / 2, -height * scale / 2, width * scale, height * scale);

            // 4. Vẽ chữ thập đỏ
            gc.setStroke(Color.RED);
            gc.setLineWidth(3 * scale);
            gc.strokeLine(-8 * scale, 0, 8 * scale, 0);
            gc.strokeLine(0, -8 * scale, 0, 8 * scale);

            // 5. Vẽ kính chắn gió (Mũi xe)
            gc.setFill(Color.LIGHTBLUE);
            gc.fillRect(width * scale / 6, -height * scale / 2, width * scale / 3, height * scale);

            gc.restore(); 

            // 6. Vẽ tên xe (Không xoay để chữ dễ đọc)
            gc.setFill(Color.WHITE);
            gc.fillText("Ambulance", x * scale, (y * scale) - 5);
        }
    }
}