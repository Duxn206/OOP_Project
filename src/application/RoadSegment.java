<<<<<<< HEAD
// File: RoadSegment.java
package application;

/**
 * Lớp đại diện cho một đoạn đường nối giữa 2 giao lộ.
 * Model thuần túy: Chỉ lưu dữ liệu, KHÔNG chứa code vẽ đồ họa.
 */
public class RoadSegment {

    private final Junction startJunction;
    private final Junction endJunction;
    private final double width; 

    public RoadSegment(Junction start, Junction end, double width) {
        this.startJunction = start;
        this.endJunction = end;
        this.width = width;
    }

    /** Tạo nhanh từ hai Junction với chiều rộng mặc định của ngã tư */
    public static RoadSegment between(Junction start, Junction end) {
        // Lấy chiều rộng đường dựa vào thông số của ngã tư bắt đầu
        return new RoadSegment(start, end, start.getRoadWidth());
    }

    // ==========================================
    // CÁC HÀM GETTER CHO RENDER ENGINE VÀ XE
    // ==========================================

    public double getStartX() { return startJunction.getX(); }
    public double getStartY() { return startJunction.getY(); }
    public double getEndX()   { return endJunction.getX(); }
    public double getEndY()   { return endJunction.getY(); }
    
    public double getWidth()  { return width; }

    public Junction getStartJunction() { return startJunction; }
    public Junction getEndJunction()   { return endJunction; }
}
=======
package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Đoạn đường thẳng nối hai giao lộ.
 *
 * ✅ FIX MAJOR:
 * - Sử dụng getJunctionRadius() để tính toán trim chính xác
 * - Ngăn đường nhựa đâm xuyên qua tâm ngã tư
 * - Ngăn vạch kẻ làn tràn vào khu vực nút giao
 * - Render order: nhựa đường → lề trắng → vạch tim vàng liền
 */
public class RoadSegment {

    private final Junction junctionA;  // Giao lộ đầu
    private final Junction junctionB;  // Giao lộ cuối
    private final double width;        // Chiều rộng đường (thế giới)

    public RoadSegment(Junction a, Junction b, double width) {
        this.junctionA = a;
        this.junctionB = b;
        this.width = width;
    }
 // Thêm vào trong class RoadSegment
    public Junction getJunctionA() {
        return junctionA;
    }

    public Junction getJunctionB() {
        return junctionB;
    }
    /** Tạo nhanh từ hai Junction với chiều rộng mặc định */
    public static RoadSegment between(Junction a, Junction b) {
        return new RoadSegment(a, b, a.getRoadWidth());
    }
    
    public void render(GraphicsContext gc, double scale) {
        double x1 = junctionA.getX();
        double y1 = junctionA.getY();
        double x2 = junctionB.getX();
        double y2 = junctionB.getY();
        
        double len = Math.hypot(x2 - x1, y2 - y1);
        if (len < 1.0) return;

        // ✅ FIX: Sử dụng getJunctionRadius() để tính trim chính xác
        // Thay vì trim cố định = roadWidth/2, giờ trim = bán kính thực của junction
        double trimStart = junctionA.getJunctionRadius();
        double trimEnd   = junctionB.getJunctionRadius();

        // Vector đơn vị dọc đường
        double ux = (x2 - x1) / len;
        double uy = (y2 - y1) / len;

        // ✅ Điểm bắt đầu/kết thúc SAU TRIM - dừng chính xác ở mép junction
        double sx = x1 + ux * trimStart;
        double sy = y1 + uy * trimStart;
        double ex = x2 - ux * trimEnd;
        double ey = y2 - uy * trimEnd;

        // Half-width trong canvas pixels
        double half = (width * scale) / 2.0;

        // Pháp tuyến đơn vị (sang phải khi nhìn start→end)
        double nx = -uy;
        double ny =  ux;

        // Bốn góc hình chữ nhật mặt đường (canvas pixels)
        double[] px = {
            sx * scale + nx * half,  // start-right
            ex * scale + nx * half,  // end-right
            ex * scale - nx * half,  // end-left
            sx * scale - nx * half   // start-left
        };
        double[] py = {
            sy * scale + ny * half,
            ey * scale + ny * half,
            ey * scale - ny * half,
            sy * scale - ny * half
        };

        // --- 1. Nhựa đường ---
        gc.setFill(Color.web("#34495e"));
        gc.fillPolygon(px, py, 4);

        // ✅ FIX: Buffer dài hơn để cách xa vạch dừng của Junction
        double laneBuffer = 15.0; // Khoảng cách trống trước khi đến vạch đi bộ
        double laneStart = trimStart + laneBuffer;
        double laneEnd = len - trimEnd - laneBuffer;
        
        if (laneStart < laneEnd) {
            double lsx = x1 + ux * laneStart;
            double lsy = y1 + uy * laneStart;
            double lex = x1 + ux * laneEnd;
            double ley = y1 + uy * laneEnd;

            // --- 2. Vạch chia làn (Vạch đứt quãng trắng) ---
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(Math.max(0.8, 1.5 * scale));
            gc.setLineDashes(25 * scale, 25 * scale);
            
            double laneStep = (width * scale) / 6.0; 
            
            // Vẽ 2 vạch chia làn mỗi bên
            for (int i = 1; i <= 2; i++) {
                double offset = i * laneStep;
                // Vạch chia làn bên phải
                gc.strokeLine(
                    lsx * scale + nx * offset, 
                    lsy * scale + ny * offset, 
                    lex * scale + nx * offset, 
                    ley * scale + ny * offset
                );
                // Vạch chia làn bên trái
                gc.strokeLine(
                    lsx * scale - nx * offset, 
                    lsy * scale - ny * offset, 
                    lex * scale - nx * offset, 
                    ley * scale - ny * offset
                );
            }

            // --- 3. Vạch tim đường vàng (NÉT LIỀN) ---
            gc.setLineDashes(0);
            gc.setStroke(Color.web("#f1c40f"));
            gc.setLineWidth(Math.max(1.2, 2.5 * scale));
            
            // Vẽ 2 vạch vàng song song
            double doubleLineGap = 2.5 * scale;
            gc.strokeLine(
                lsx * scale + nx * doubleLineGap, 
                lsy * scale + ny * doubleLineGap, 
                lex * scale + nx * doubleLineGap, 
                ley * scale + ny * doubleLineGap
            );
            gc.strokeLine(
                lsx * scale - nx * doubleLineGap, 
                lsy * scale - ny * doubleLineGap, 
                lex * scale - nx * doubleLineGap, 
                ley * scale - ny * doubleLineGap
            );
        }
        
        // Reset LineDashes
        gc.setLineDashes(0);
    }
}
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
