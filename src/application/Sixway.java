<<<<<<< HEAD
package application;
public class Sixway extends Junction {
    // Ngã sáu (0, 60, 120, 180, 240, 300)
    public Sixway(double x, double y, double startAngle) {
        super(x, y, 6, startAngle, 120); 
    }
=======
package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Vòng xuyến 6 nhánh (SixWay / Roundabout).
 *
 * ✅ FIX MAJOR:
 * - Vạch kẻ vòng tròn đồng tâm (không đâm vào đảo cỏ)
 * - Loại bỏ vạch kẻ thẳng chồng chéo
 * - Vẽ polygon nhánh đường đúng logic
 */
public class Sixway extends Junction {

    private final double startAngle;
    private static final double ARM_LEN      = 300;
    private static final double ROUNDABOUT_R = 140;
    private static final double GRASS_RATIO  = 0.68;

    public Sixway(double x, double y) {
        this(x, y, 0);
    }

    public Sixway(double x, double y, double startAngle) {
        super(x, y, 6); 
        this.startAngle = startAngle;
        
        for (int i = 0; i < 6; i++) {
            lights.add(new TrafficLights(12, 10, 2, 1));
        }
    }

    @Override
    protected void drawRoads(GraphicsContext gc, double scale) {
        double cx  = x * scale;
        double cy  = y * scale;
        double sw  = roadWidth * scale;
        double len = ARM_LEN * scale;
        double r   = ROUNDABOUT_R * scale;

        gc.setFill(Color.web("#34495e"));

        // Vẽ 6 nhánh đường hình thang
        for (int i = 0; i < 6; i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = startAngle + i * 60.0;
            
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg);
            
            double halfW = sw / 2.0;
            double spreadAngle = Math.toRadians(30);
            double nearW = r * Math.tan(spreadAngle);
            
            gc.fillPolygon(
                new double[]{r, len, len, r},
                new double[]{nearW, halfW, -halfW, -nearW},
                4
            );
            
            gc.restore();
        }

        // Vẽ vành xe chạy (nhựa đường sẫm màu)
        gc.setFill(Color.web("#2c3e50"));
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);

        // ✅ FIX: Vẽ đảo cỏ TRƯỚC để vạch kẻ không đâm vào
        double gr = r * GRASS_RATIO;
        gc.setFill(Color.web("#27ae60"));
        gc.fillOval(cx - gr, cy - gr, gr * 2, gr * 2);

        // Vẽ viền trắng cho đảo cỏ
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.max(1.5, 2.5 * scale));
        gc.strokeOval(cx - gr, cy - gr, gr * 2, gr * 2);
    }

    @Override
    protected void drawSpecialFeatures(GraphicsContext gc, double scale) {
        double cx  = x * scale;
        double cy  = y * scale;
        double sw  = roadWidth * scale;
        double r   = ROUNDABOUT_R * scale;
        double gr  = r * GRASS_RATIO;

        // ✅ FIX MAJOR: Vẽ vạch kẻ THEO VÒNG TRÒN đồng tâm
        // Thay vì vẽ các đường thẳng đâm vào tâm
        drawCircularLaneMarkings(gc, cx, cy, r, gr, scale);

        // --- 1. Vạch chia làn trên nhánh đường (từ vòng xuyến ra ngoài) ---
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.max(0.8, 1.5 * scale));
        gc.setLineDashes(25 * scale, 25 * scale);
        
        double laneStep = sw / 6.0;
        
        for (int i = 0; i < 6; i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = startAngle + i * 60.0;
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg);
            
            // ✅ Chỉ vẽ vạch từ NGOÀI vòng xuyến ra
            double startDist = r + 10 * scale; // Cộng buffer để không tràn vào vòng
            
            for (int j = 1; j <= 2; j++) {
                double offsetY = j * laneStep;
                gc.strokeLine(startDist, offsetY, 
                             (r + ARM_LEN) * scale, offsetY);
                gc.strokeLine(startDist, -offsetY, 
                             (r + ARM_LEN) * scale, -offsetY);
            }
            
            gc.restore();
        }
        
        gc.setLineDashes(0);

        // --- 2. Vạch zebra trước mỗi nhánh ---
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.max(2.5, 7.0 * scale));
        double zebraStart  = r + 12 * scale;
        double zebraEnd    = zebraStart + 35 * scale;
        int    strips      = 6;

        for (int i = 0; i < 6; i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = startAngle + i * 60.0;
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg);
            for (int j = 0; j < strips; j++) {
                double t = -sw / 2 + (j + 0.5) * (sw / strips);
                gc.strokeLine(zebraStart, t, zebraEnd, t);
            }
            gc.restore();
        }

        // --- 3. Vạch dừng xe ---
        gc.setLineWidth(Math.max(2.0, 4.5 * scale));
        for (int i = 0; i < 6; i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = startAngle + i * 60.0;
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg);
            gc.strokeLine(zebraEnd + 10 * scale, -sw / 2,
                          zebraEnd + 10 * scale,  sw / 2);
            gc.restore();
        }

        // --- 4. Mũi tên lưu thông ---
        drawRoundaboutArrows(gc, cx, cy, r, gr, scale);
    }

    /**
     * ✅ FIX MAJOR: Vẽ vạch kẻ THEO VÒNG TRÒN đồng tâm
     * Thay vì các đường thẳng chồng chéo
     */
    private void drawCircularLaneMarkings(GraphicsContext gc, double cx, double cy, 
                                         double r, double gr, double scale) {
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.max(0.8, 1.5 * scale));
        gc.setLineDashes(20 * scale, 20 * scale);
        
        // ✅ Vẽ vòng tròn chia làn BÊN TRONG vòng xuyến
        // Tránh đảo cỏ (bán kính gr) và mép ngoài (bán kính r)
        
        // Vòng ngoài: gần mép vòng xuyến nhưng không chạm
        double outerR = r * 0.90;
        
        // Vòng giữa: chia đều khoảng trống
        double midR = (gr * 1.05 + outerR) / 2.0;
        
        // Vòng trong: ngay sát viền đảo cỏ
        double innerR = gr * 1.10;
        
        // ✅ Chỉ vẽ nếu có đủ không gian (tránh chồng chéo)
        if (innerR < midR && midR < outerR) {
            gc.strokeOval(cx - outerR, cy - outerR, outerR * 2, outerR * 2);
            gc.strokeOval(cx - midR, cy - midR, midR * 2, midR * 2);
            gc.strokeOval(cx - innerR, cy - innerR, innerR * 2, innerR * 2);
        }
        
        gc.setLineDashes(0);
    }

    private void drawRoundaboutArrows(GraphicsContext gc, double cx, double cy, 
                                     double r, double gr, double scale) {
        // ✅ Đặt mũi tên giữa đảo cỏ và vòng ngoài
        double arrowR = (gr + r * 0.9) / 2.0;
        
        gc.setStroke(Color.web("#2ecc71", 0.8));
        gc.setFill(Color.web("#2ecc71", 0.8));
        gc.setLineWidth(Math.max(1.2, 2.5 * scale));
        
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(startAngle + i * 60.0 + 30);
            double ax = cx + arrowR * Math.cos(a);
            double ay = cy + arrowR * Math.sin(a);
            
            gc.save();
            gc.translate(ax, ay);
            gc.rotate(startAngle + i * 60.0 + 120); 
            
            double aw = 8 * scale;
            double ah = 12 * scale;
            gc.fillPolygon(new double[]{0, -aw, aw}, new double[]{-ah, ah, ah}, 3);
            gc.restore();
        }
    }

    @Override
    protected void drawLights(GraphicsContext gc, double scale) {
        double cx = x * scale;
        double cy = y * scale;
        double dist = 240 * scale;

        for (int i = 0; i < 6; i++) {
            if (!activeArms[i]) continue;
            
            double armDeg = startAngle + i * 60.0;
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
    
    @Override
    public double getJunctionRadius() {
        // ✅ Override để trả về bán kính vòng xuyến thay vì roadWidth/2
        return ROUNDABOUT_R + 10; // Cộng buffer nhỏ
    }
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
}