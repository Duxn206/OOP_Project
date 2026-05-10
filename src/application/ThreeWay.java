package application;
<<<<<<< HEAD
public class ThreeWay extends Junction {
    // Ngã 3 truyền vào góc xuất phát để dễ xoay (ví dụ chữ T nằm ngang hay dọc)
    public ThreeWay(double x, double y, double startAngle) {
        super(x, y, 3, startAngle, 120); // Giả sử chiều rộng đường là 120
    }
}
=======

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Ngã ba (3 hướng) - Junction với 3 nhánh đường.
 * 
 * ✅ Thiết kế nhất quán với Crossroad và SixWay:
 * - Vạch kẻ đường chuẩn hóa
 * - Đèn giao thông đặt đúng vị trí
 * - Vạch tim đường liền nét
 */
public class ThreeWay extends Junction {

    private final double startAngle; // góc arm 0 (độ)
    private static final double ARM_LEN = 300; // world units

    public ThreeWay(double x, double y, double startAngle) {
        super(x, y, 3);
        this.startAngle = startAngle;
        
        // Khởi tạo 3 cụm đèn cho 3 nhánh
        for (int i = 0; i < 3; i++) {
            lights.add(new TrafficLights(12, 10, 3, 1));
        }
    }

    @Override
    protected void drawRoads(GraphicsContext gc, double scale) {
        double sw   = roadWidth * scale;
        double half = sw / 2;
        double cx   = x * scale;
        double cy   = y * scale;
        double len  = ARM_LEN * scale;

        gc.setFill(Color.web("#34495e"));
        
        // Vẽ vùng trung tâm (hình tam giác bo tròn)
        gc.fillOval(cx - half, cy - half, sw, sw);
        
        // 3 cánh đường theo góc startAngle
        for (int i = 0; i < 3; i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = startAngle + i * 120.0; // Cách nhau 120 độ
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg);
            gc.fillRect(0, -half, len, sw);
            gc.restore();
        }
    }

    @Override
    protected void drawSpecialFeatures(GraphicsContext gc, double scale) {
        double sw   = roadWidth * scale;
        double half = sw / 2;
        double cx   = x * scale;
        double cy   = y * scale;
        double len  = ARM_LEN * scale;

        // --- 1. Vạch chia làn ---
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.max(0.8, 1.5 * scale));
        gc.setLineDashes(25 * scale, 25 * scale);
        
        double laneStep = sw / 6.0;
        
        for (int i = 0; i < 3; i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = startAngle + i * 120.0;
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg);
            
            for (int j = 1; j <= 2; j++) {
                double offsetY = j * laneStep;
                gc.strokeLine(0, offsetY, len, offsetY);
                gc.strokeLine(0, -offsetY, len, -offsetY);
            }
            
            gc.restore();
        }
        
        gc.setLineDashes(0);

        // --- 2. Vạch tim đường vàng (nét liền) ---
        gc.setStroke(Color.web("#f1c40f"));
        gc.setLineWidth(Math.max(1.2, 2.5 * scale));
        
        double gap = 2.5 * scale;
        
        for (int i = 0; i < 3; i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = startAngle + i * 120.0;
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg);
            
            gc.strokeLine(0, gap, len, gap);
            gc.strokeLine(0, -gap, len, -gap);
            
            gc.restore();
        }

        // --- 3. Vạch zebra và vạch dừng ---
        gc.setStroke(Color.WHITE);
        int strips = 6;
        double zebraLen = 40 * scale;
        double offset   = 15 * scale;
        double stop     = half + offset + zebraLen + 10 * scale;

        for (int i = 0; i < 3; i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = startAngle + i * 120.0;
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg);

            // Zebra
            gc.setLineWidth(Math.max(2.5, 8.0 * scale));
            for (int j = 0; j < strips; j++) {
                double t = -half + (j + 0.5) * (sw / strips);
                gc.strokeLine(half + offset, t, half + offset + zebraLen, t);
            }

            // Vạch dừng
            gc.setLineWidth(Math.max(2.0, 5.0 * scale));
            gc.strokeLine(stop, -half, stop, half);

            gc.restore();
        }
    }

    @Override
    protected void drawLights(GraphicsContext gc, double scale) {
        double cx = x * scale;
        double cy = y * scale;
        double dist = 200 * scale;

        for (int i = 0; i < 3; i++) {
            if (!activeArms[i]) continue;
            
            double armDeg = startAngle + i * 120.0;
            double armRad = Math.toRadians(armDeg);

            double bx = cx + dist * Math.cos(armRad);
            double by = cy + dist * Math.sin(armRad);

            double rightRad = Math.toRadians(armDeg - 90);
            double laneOffset = (roadWidth / 2.0 - 20) * scale;
            double lx = bx + laneOffset * Math.cos(rightRad);
            double ly = by + laneOffset * Math.sin(rightRad);

            lights.get(i).drawGantry(gc, lx, ly, scale, armDeg + 90, roadWidth);
        }
    }
}
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
