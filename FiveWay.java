package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class FiveWay extends Junction {
    private double roadWidth = 150; // Tăng nhẹ chiều rộng đường cho cân đối với map lớn

    public FiveWay(double x, double y) {
        // Gợi ý truyền vào x=1500, y=800 từ CityMap
        super(x, y);
        // Ngã 5 cần 5 cột đèn giao thông
        for (int i = 0; i < 5; i++) {
            lights.add(new TrafficLights(12, 10, 2, 1));
        }
    }

    @Override
    public void draw(GraphicsContext gc, double scale) {
        double sw = roadWidth * scale;
        double halfSw = sw / 2;
        double cx = x * scale;
        double cy = y * scale;
        
        // Tăng bán kính vòng xuyến cho xứng tầm với Canvas 3000
        double roundaboutRadius = 180 * scale; 
        double islandRadius = 80 * scale;

        // 1. Vẽ các nhánh đường đâm ra tận biên màn hình
        gc.setFill(Color.web("#3d3d3d"));
        double roadLength = 3000 * scale; // Đảm bảo đường chạy hết Canvas

        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(i * 72); // 360/5 = 72 độ
            double sin = Math.sin(angle);
            double cos = Math.cos(angle);
            
            // Tính toán 4 góc của đa giác nhánh đường
            // Xoay các tọa độ dựa trên góc quay 72 độ
            double x1 = cx + (halfSw * sin);
            double y1 = cy - (halfSw * cos);
            double x2 = cx - (halfSw * sin);
            double y2 = cy + (halfSw * cos);
            
            // Kéo dài nhánh đường ra xa
            double x3 = x2 + (roadLength * cos);
            double y3 = y2 + (roadLength * sin);
            double x4 = x1 + (roadLength * cos);
            double y4 = y1 + (roadLength * sin);

            gc.fillPolygon(new double[]{x1, x2, x3, x4}, new double[]{y1, y2, y3, y4}, 4);
        }

        // 2. Vẽ bùng binh trung tâm (Roundabout)
        // Lớp nhựa đường tròn
        gc.setFill(Color.web("#3d3d3d"));
        gc.fillOval(cx - roundaboutRadius, cy - roundaboutRadius, roundaboutRadius * 2, roundaboutRadius * 2);
        
        // Đảo cỏ màu xanh ở giữa
        gc.setFill(Color.web("#27ae60")); 
        gc.fillOval(cx - islandRadius, cy - islandRadius, islandRadius * 2, islandRadius * 2);
        
        // Viền trắng bao quanh đảo cỏ
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(4 * scale);
        gc.strokeOval(cx - islandRadius, cy - islandRadius, islandRadius * 2, islandRadius * 2);

        // 3. Vẽ vạch kẻ làn tròn trong vòng xuyến (Vạch đứt)
        gc.setStroke(Color.web("#ffffff", 0.6)); // Màu trắng hơi trong suốt
        gc.setLineWidth(2 * scale);
        gc.setLineDashes(15 * scale); // Tạo vạch đứt
        gc.strokeOval(cx - (islandRadius + 40 * scale), cy - (islandRadius + 40 * scale), 
                      (islandRadius + 40 * scale) * 2, (islandRadius + 40 * scale) * 2);
        gc.setLineDashes(0); // Reset vạch liền cho các nét vẽ sau

        // 4. Vẽ đèn giao thông tại các lối vào vòng xuyến
        if (lights.size() >= 5) {
            for (int i = 0; i < 5; i++) {
                double angle = Math.toRadians(i * 72);
                // Đặt đèn ở mép ngoài bùng binh để xe dễ quan sát
                double lx = cx + (roundaboutRadius + 30 * scale) * Math.cos(angle);
                double ly = cy + (roundaboutRadius + 30 * scale) * Math.sin(angle);
                lights.get(i).draw(gc, lx, ly);
            }
        }
    }
}