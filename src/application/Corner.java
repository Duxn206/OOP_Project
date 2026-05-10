<<<<<<< HEAD
// File: Corner.java
package application;

/**
 * Lớp đại diện cho một khúc cua (Góc đường).
 * Nơi 2 đoạn đường giao nhau nhưng không phải là ngã tư, 
 * không có đèn tín hiệu và không có vạch đi bộ.
 */
public class Corner extends Junction {
    
    private double angle1;
    private double angle2;

    public Corner(double x, double y, double angle1, double angle2) {
        // armCount = 2, startAngle = angle1, roadWidth = 120 (mặc định)
        super(x, y, 2, angle1, 120); 
        this.angle1 = angle1;
        this.angle2 = angle2;

        // Quan trọng: Khúc cua trơn thì KHÔNG có đèn giao thông!
        // Hàm super() đã lỡ tạo đèn, ta phải clear nó đi.
        this.lights.clear(); 
    }

    // Getters cho 2 góc cua nếu sau này View cần vẽ vạch kẻ cong
    public double getAngle1() { return angle1; }
    public double getAngle2() { return angle2; }
}
=======
package application;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Corner extends Junction {
    private double angle1, angle2; // Hai hướng của khúc cua

    public Corner(double x, double y, double a1, double a2) {
        super(x, y, 2);
        this.angle1 = a1;
        this.angle2 = a2;
    }

    @Override
    protected void drawRoads(GraphicsContext gc, double scale) {
        double cx = x * scale, cy = y * scale;
        double sw = roadWidth * scale;
        gc.setFill(Color.web("#34495e"));
        
        // Vẽ 2 nhánh nhựa đường
        double[] angles = {angle1, angle2};
        for (double a : angles) {
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(a);
            gc.fillRect(-2, -sw / 2, 200 * scale, sw);
            gc.restore();
        }
        // Vẽ khớp nối ở giữa cho mượt
        gc.fillOval(cx - sw/2, cy - sw/2, sw, sw);
    }

    @Override protected void drawSpecialFeatures(GraphicsContext gc, double scale) {} // Không có vạch kẻ
    @Override protected void drawLights(GraphicsContext gc, double scale) {} // Không có đèn
}
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
