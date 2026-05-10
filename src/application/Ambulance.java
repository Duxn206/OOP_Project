<<<<<<< HEAD

package application;

public class Ambulance extends Vehicles {
    public Ambulance(double x, double y, DrivingStrategy strategy) {
        // x, y, width=70, height=20, speed=2.0, angle=0, type="Bus", strategy, isEmergency=false
        super(x, y, 70, 20, 2.0, 0, "Ambulance", strategy, true);
    }
}
=======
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


    }

    @Override
    public void draw(GraphicsContext gc, boolean isGraphicMode, double scale) {
        gc.save();

        double centerX = (x + width / 2) * scale;
        double centerY = (y + height / 2) * scale;

        gc.translate(centerX, centerY);
        gc.rotate(this.angle);

        // Vẽ thân xe (áp dụng cho cả Basic và Graphic mode)
        gc.setFill(Color.WHITE);
        gc.fillRect(-width * scale / 2, -height * scale / 2, width * scale, height * scale);

        // Vẽ chữ thập đỏ
        gc.setStroke(Color.RED);
        gc.setLineWidth(3 * scale);
        gc.strokeLine(-8 * scale, 0, 8 * scale, 0);
        gc.strokeLine(0, -8 * scale, 0, 8 * scale);

        // Vẽ kính chắn gió (mũi xe)
        gc.setFill(Color.LIGHTBLUE);
        gc.fillRect(width * scale / 6, -height * scale / 2, width * scale / 3, height * scale);

        gc.restore();

        // Vẽ tên xe (không xoay để dễ đọc)
        gc.setFill(Color.WHITE);
        gc.fillText("Ambulance", x * scale, (y * scale) - 5);
    }
}
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
