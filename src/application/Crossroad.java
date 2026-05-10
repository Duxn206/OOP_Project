package application;
<<<<<<< HEAD
public class Crossroad extends Junction {
    // Ngã tư mặc định 4 nhánh, góc chênh lệch nhau 90 độ (0, 90, 180, 270)
    public Crossroad(double x, double y) {
        super(x, y, 4, 0, 120); 
    }
}
=======

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Ngã tư vuông góc (4 hướng: Đông – Tây – Bắc – Nam).
 *
 * Arm length = 300 world units (đủ cho RoadSegment nối vào).
 *
 * ✅ FIX: 
 * - Vạch tim đường vàng LIỀN NÉT, liên tục xuyên qua ngã tư
 * - Vạch chia làn nhất quán
 * - Đèn giao thông đặt đúng vị trí chuẩn (bên phải, trước vạch dừng)
 */
public class Crossroad extends Junction {

    private static final double ARM_LEN = 300; // world units

    public Crossroad(double x, double y) {
        super(x, y, 4); 
        for (int i = 0; i < 4; i++) {
            lights.add(new TrafficLights(12, 10, 3, 1));
        }
    }
    
    // ---------------------------------------------------------------
    @Override
    protected void drawRoads(GraphicsContext gc, double scale) {
        double sw   = roadWidth * scale;
        double half = sw / 2;
        double cx   = x * scale;
        double cy   = y * scale;
        double len  = ARM_LEN * scale;

        gc.setFill(Color.web("#34495e"));
        // Ô vuông trung tâm (tránh nứt/vỡ tại giao điểm hai trục)
        gc.fillRect(cx - half, cy - half, sw, sw);
        
        // 4 cánh đường - CHỈ VẼ NẾU ACTIVE
        if (activeArms[0]) // Đông
            gc.fillRect(cx + half, cy - half, len, sw);
        if (activeArms[1]) // Tây
            gc.fillRect(cx - len - half, cy - half, len, sw);
        if (activeArms[2]) // Nam
            gc.fillRect(cx - half, cy + half, sw, len);
        if (activeArms[3]) // Bắc
            gc.fillRect(cx - half, cy - len - half, sw, len);
    }

    @Override
    protected void drawSpecialFeatures(GraphicsContext gc, double scale) {
        double sw   = roadWidth * scale;
        double half = sw / 2;
        double cx   = x * scale;
        double cy   = y * scale;
        double len  = ARM_LEN * scale;

        // --- 1. Vạch chia làn (Vạch đứt quãng trắng) ---
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.max(0.8, 1.5 * scale));
        gc.setLineDashes(25 * scale, 25 * scale); // Mật độ NHẤT QUÁN
        
        double laneStep = sw / 6.0;
        
        // Vẽ vạch chia làn trục ngang (Tây - Đông)
        if (activeArms[0] || activeArms[1]) {
            for (int i = 1; i <= 2; i++) {
                double offsetY = i * laneStep;
                // Vạch phía trên tim đường
                gc.strokeLine(cx - len - half, cy - offsetY, cx + len + half, cy - offsetY);
                // Vạch phía dưới tim đường
                gc.strokeLine(cx - len - half, cy + offsetY, cx + len + half, cy + offsetY);
            }
        }
        
        // Vẽ vạch chia làn trục dọc (Bắc - Nam)
        if (activeArms[2] || activeArms[3]) {
            for (int i = 1; i <= 2; i++) {
                double offsetX = i * laneStep;
                // Vạch bên trái tim đường
                gc.strokeLine(cx - offsetX, cy - len - half, cx - offsetX, cy + len + half);
                // Vạch bên phải tim đường
                gc.strokeLine(cx + offsetX, cy - len - half, cx + offsetX, cy + len + half);
            }
        }
        
        // Reset LineDashes
        gc.setLineDashes(0);

        // --- 2. Vạch tim đường vàng (NÉT LIỀN - XUYÊN SUỐT) ---
        // ✅ FIX: Vạch tim đường LIỀN, không đứt quãng, tạo cảm giác liên tục
        gc.setStroke(Color.web("#f1c40f"));
        gc.setLineWidth(Math.max(1.2, 2.5 * scale));
        
        double gap = 2.5 * scale; // Khoảng cách giữa 2 vạch vàng song song
        
        // Vạch tim ngang (Tây - Đông)
        if (activeArms[0] || activeArms[1]) {
            gc.strokeLine(cx - len - half, cy - gap, cx + len + half, cy - gap);
            gc.strokeLine(cx - len - half, cy + gap, cx + len + half, cy + gap);
        }
        
        // Vạch tim dọc (Bắc - Nam)
        if (activeArms[2] || activeArms[3]) {
            gc.strokeLine(cx - gap, cy - len - half, cx - gap, cy + len + half);
            gc.strokeLine(cx + gap, cy - len - half, cx + gap, cy + len + half);
        }

        // --- 3. Vạch đi bộ Zebra và Vạch dừng ---
        gc.setStroke(Color.WHITE);
        int strips = 6; // Tăng số vạch zebra lên 6 để rõ hơn
        double zebraLen = 40 * scale;
        double offset   = 15 * scale;
        double stop     = half + offset + zebraLen + 10 * scale;

        for (int i = 0; i < 4; i++) {
            if (activeArms[i]) {
                gc.save();
                gc.translate(cx, cy);
                gc.rotate(i * 90);

                // Vẽ Zebra
                gc.setLineWidth(Math.max(2.5, 8.0 * scale));
                for (int j = 0; j < strips; j++) {
                    double t = -half + (j + 0.5) * (sw / strips);
                    gc.strokeLine(half + offset, t, half + offset + zebraLen, t);
                }

                // Vẽ vạch dừng xe (dày hơn, rõ hơn)
                gc.setLineWidth(Math.max(2.0, 5.0 * scale));
                gc.strokeLine(stop, -half, stop, half);

                gc.restore();
            }
        }
    }
    
    @Override
    protected void drawLights(GraphicsContext gc, double scale) {
        double cx = x * scale;
        double cy = y * scale;
        
        // ✅ FIX: Đặt đèn ở khoảng cách chuẩn, TRƯỚC vạch dừng
        double dist = 200 * scale; // Khoảng cách từ tâm đến cột đèn

        for (int i = 0; i < 4; i++) {
            if (!activeArms[i]) continue; // Chỉ vẽ đèn nếu nhánh đang hoạt động
            
            double armDeg = i * 90.0;
            double armRad = Math.toRadians(armDeg);

            // 1. Tọa độ cơ sở trên trục đường
            double bx = cx + dist * Math.cos(armRad);
            double by = cy + dist * Math.sin(armRad);

            // 2. ✅ FIX: Dịch cột sang LỀ PHẢI (theo chiều xe chạy vào ngã tư)
            double rightRad = Math.toRadians(armDeg - 90);
            double laneOffset = (roadWidth / 2.0 - 20) * scale; // Lùi vào 20 units từ mép đường
            double lx = bx + laneOffset * Math.cos(rightRad);
            double ly = by + laneOffset * Math.sin(rightRad);

            // 3. Xoay thanh xà ngang vuông góc với đường (+90 độ)
            double rotation = armDeg + 90;

            // 4. Vẽ đèn Long môn (Gantry)
            lights.get(i).drawGantry(gc, lx, ly, scale, rotation, roadWidth);
        }
    }
}
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
