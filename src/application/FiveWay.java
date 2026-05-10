package application;
<<<<<<< HEAD
public class FiveWay extends Junction {
    // Ngã năm (0, 72, 144, 216, 288)
    public FiveWay(double x, double y) {
        super(x, y, 5, 0, 120); 
=======

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class FiveWay extends Junction {

    public FiveWay(double x, double y) {
        // Khởi tạo ngã 5 với 5 nhánh và tọa độ x, y
        super(x, y, 5);
        this.roadWidth = 150; // Giữ độ rộng đường riêng cho FiveWay

        // Khởi tạo 5 cột đèn giao thông
        for (int i = 0; i < 5; i++) {
            lights.add(new TrafficLights(12, 10, 2, 1));
        }
    }

    @Override
    protected void drawRoads(GraphicsContext gc, double scale) {
        double sw = roadWidth * scale;
        double halfSw = sw / 2;
        double cx = x * scale;
        double cy = y * scale;
        double roadLength = 2000 * scale; 

        gc.setFill(Color.web("#3d3d3d")); // Màu nhựa đường

        // 1. Vẽ 5 nhánh đường đâm ra ngoài
        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(i * 72); 
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            
            // Vector pháp tuyến để tính độ rộng
            double nx = -sin; 
            double ny = cos;

            double x1 = cx + nx * halfSw;
            double y1 = cy + ny * halfSw;
            double x2 = cx - nx * halfSw;
            double y2 = cy - ny * halfSw;

            double x3 = x2 + cos * roadLength;
            double y3 = y2 + sin * roadLength;
            double x4 = x1 + cos * roadLength;
            double y4 = y1 + sin * roadLength;

            gc.fillPolygon(new double[]{x1, x2, x3, x4}, new double[]{y1, y2, y3, y4}, 4);
        }

        // 2. Vẽ nền bùng binh (Lớp nhựa tròn trung tâm)
        double roundaboutRadius = 180 * scale; 
        gc.fillOval(cx - roundaboutRadius, cy - roundaboutRadius, roundaboutRadius * 2, roundaboutRadius * 2);
    }

    @Override
    protected void drawSpecialFeatures(GraphicsContext gc, double scale) {
        double cx = x * scale;
        double cy = y * scale;
        double islandRadius = 80 * scale;

        // 1. Vẽ đảo cỏ xanh ở giữa
        gc.setFill(Color.web("#27ae60")); 
        gc.fillOval(cx - islandRadius, cy - islandRadius, islandRadius * 2, islandRadius * 2);
        
        // 2. Viền trắng bao quanh đảo cỏ
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(4 * scale);
        gc.strokeOval(cx - islandRadius, cy - islandRadius, islandRadius * 2, islandRadius * 2);

        // 3. Vẽ vạch kẻ làn đứt quãng trong bùng binh
        gc.setStroke(Color.web("#ffffff", 0.6));
        gc.setLineWidth(2 * scale);
        gc.setLineDashes(15 * scale); 
        double dashRadius = islandRadius + 40 * scale;
        gc.strokeOval(cx - dashRadius, cy - dashRadius, dashRadius * 2, dashRadius * 2);
        
        gc.setLineDashes(0); // Reset vạch liền
    }

    @Override
    protected void drawLights(GraphicsContext gc, double scale) {
        double cx = x * scale;
        double cy = y * scale;
        double roundaboutRadius = 180 * scale;

        if (lights.size() >= 5) {
            for (int i = 0; i < 5; i++) {
                double angle = Math.toRadians(i * 72);
                
                // Đặt đèn ở mép ngoài bùng binh (cách tâm một khoảng R + offset)
                double lx = cx + (roundaboutRadius + 30 * scale) * Math.cos(angle);
                double ly = cy + (roundaboutRadius + 30 * scale) * Math.sin(angle);
                
                // Sử dụng hàm draw của TrafficLights đã thêm lúc nãy
                lights.get(i).draw(gc, lx, ly, scale);
            }
        }
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
    }
}