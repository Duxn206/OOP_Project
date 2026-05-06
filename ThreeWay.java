package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class ThreeWay extends Junction {
    private double roadWidth = 160; 

    public ThreeWay(double x, double y) {
        super(x, y);
        // Ngã 3 thường cần ít nhất 3 cột đèn
        lights.add(new TrafficLights(15, 12, 3, 1)); 
        lights.add(new TrafficLights(15, 12, 3, 1));
        lights.add(new TrafficLights(15, 12, 3, 1));
    }

    @Override
    public void draw(GraphicsContext gc, double scale) {
        double sw = roadWidth * scale;
        double halfSw = sw / 2;
        double cx = x * scale;
        double cy = y * scale;

        // 1. Vẽ mặt đường (Màu nhựa đường đậm)
        gc.setFill(Color.web("#3d3d3d"));
        
        // Vẽ trục đường chính (Giả sử là trục ngang chạy hết màn hình)
        gc.fillRect(0, cy - halfSw, 2000, sw);
        
        // Vẽ đường nhánh (Giả sử đâm từ dưới lên đến tâm ngã 3)
        gc.fillRect(cx - halfSw, cy, sw, 1000);

        // 2. Vẽ vạch kẻ đường
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2 * scale);

        // Vạch tim đường màu vàng (liền) cho đường chính
        gc.setStroke(Color.web("#f1c40f"));
        gc.strokeLine(0, cy, 2000, cy); 
        
        // Vạch tim đường cho đường nhánh
        gc.strokeLine(cx, cy + halfSw, cx, 2000);

        // 3. Vạch đi bộ (Zebra Crossing) tại đường nhánh
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(8 * scale);
        for (int i = 0; i < 5; i++) {
            double offset = i * 20 * scale;
            // Vạch dừng ở đường nhánh trước khi nhập vào đường chính
            gc.strokeLine(cx - halfSw + 10, cy + halfSw + 10 + offset, 
                          cx + halfSw - 10, cy + halfSw + 10 + offset);
        }

        // 4. Vẽ đèn giao thông (Đặt ở các góc vỉa hè của ngã 3)
        if (lights.size() >= 3) {
            // Đèn cho xe đi từ bên trái đường chính
            lights.get(0).draw(gc, cx - halfSw - 50 * scale, cy - halfSw - 100 * scale);
            
            // Đèn cho xe đi từ bên phải đường chính
            lights.get(1).draw(gc, cx + halfSw + 20 * scale, cy - halfSw - 100 * scale);
            
            // Đèn cho xe từ đường nhánh đi lên
            lights.get(2).draw(gc, cx + halfSw + 10 * scale, cy + halfSw + 10 * scale);
        }
        
        // Reset lại các thông số vẽ
        gc.setLineWidth(1 * scale);
    }
}