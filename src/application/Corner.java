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
