<<<<<<< HEAD

package application;

public class PoliceCar extends Vehicles {
    public PoliceCar(double x, double y, DrivingStrategy strategy) {
        // x, y, width=40, height=14, speed=2.0, angle=0, type="PoliceCar", strategy, isEmergency=true
        super(x, y, 40, 14, 2.0, 0, "PoliceCar", strategy, true);
=======
package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class PoliceCar extends Vehicles {
    public PoliceCar(double x, double y) {
        // Đảm bảo truyền đúng driverBrain là new PriorityDriver()
        super(x, y, 40, 20, 4.0, 0, "PoliceCar", new PriorityDriver(), true);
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
            gc.setFill(Color.BLUE); 
            gc.fillRect(-width * scale / 2, -height * scale / 2, width * scale, height * scale);


            // 4. Vẽ kính chắn gió (Mũi xe)
            gc.setFill(Color.LIGHTBLUE);
            gc.fillRect(width * scale / 6, -height * scale / 2, width * scale / 3, height * scale);

            gc.restore(); 

            // 5. Vẽ tên xe (Không xoay để chữ dễ đọc)
            gc.setFill(Color.BLUE);
            gc.fillText("Police Car", x * scale, (y * scale) - 5);
        }
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
    }
}