package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;

public class Crossroad extends Junction {
    private double roadWidth = 160; 

    public Crossroad(double x, double y) {
        super(x, y);
        // Thiết lập thời gian đèn (Ví dụ: Đỏ 10s, Xanh 10s, Vàng 2s)
        lights.add(new TrafficLights(10, 10, 2, 1)); 
        lights.add(new TrafficLights(10, 10, 2, 1)); // Thêm mode đếm số
        lights.add(new TrafficLights(10, 10, 2, 1)); 
        lights.add(new TrafficLights(10, 10, 2, 1));
    }

    @Override
    public void draw(GraphicsContext gc, double scale) {
        double sw = roadWidth * scale; // Chiều rộng đường đã scale
        double halfSw = sw / 2;
        double cx = x * scale; // Tâm X
        double cy = y * scale; // Tâm Y
        double r = 30 * scale; // Bán kính bo góc vỉa hè

        // 1. Vẽ mặt đường màu xám nền
        gc.setFill(Color.web("#3d3d3d")); // Màu nhựa đường đậm hơn cho đẹp
        
        // Vẽ trung tâm ngã tư (một hình vuông lớn)
        gc.fillRect(cx - halfSw, cy - halfSw, sw, sw);
        
        // Vẽ 4 nhánh đường đi ra (cần vẽ giới hạn độ dài lại, ví dụ 1000 pixel mỗi hướng)
        double length = 1000 * scale;
        gc.fillRect(0, cy - halfSw, length, sw); // Nhánh ngang
        gc.fillRect(cx - halfSw, 0, sw, length); // Nhánh dọc

        // 2. Vẽ vỉa hè và bo góc (Màu xanh cây hoặc vỉa hè xám nhạt)
        gc.setFill(Color.web("#2dcc71")); // Màu cỏ/vỉa hè
        // Bạn có thể vẽ nền cỏ trước, rồi vẽ đường đè lên, nhưng cách này dễ hơn:
        // Vẽ 4 góc vỉa hè hình vuông
        gc.fillRect(0, 0, cx - halfSw - r, cy - halfSw - r); // Góc trên trái
        gc.fillRect(cx + halfSw + r, 0, gc.getCanvas().getWidth() - (cx + halfSw + r), cy - halfSw - r); // Góc trên phải
        gc.fillRect(0, cy + halfSw + r, cx - halfSw - r, gc.getCanvas().getHeight() - (cy + halfSw + r)); // Góc dưới trái
        gc.fillRect(cx + halfSw + r, cy + halfSw + r, gc.getCanvas().getWidth() - (cx + halfSw + r), gc.getCanvas().getHeight() - (cy + halfSw + r)); // Góc dưới phải

        // Bo góc vỉa hè (dùng Arc)
        gc.setFill(Color.web("#3d3d3d")); // Dùng màu đường để vẽ bo góc âm
        gc.fillArc(cx - halfSw - 2*r, cy - halfSw - 2*r, 2*r, 2*r, 270, 90, ArcType.ROUND); // Bo trên trái
        gc.fillArc(cx + halfSw, cy - halfSw - 2*r, 2*r, 2*r, 180, 90, ArcType.ROUND); // Bo trên phải
        gc.fillArc(cx - halfSw - 2*r, cy + halfSw, 2*r, 2*r, 0, 90, ArcType.ROUND); // Bo dưới trái
        gc.fillArc(cx + halfSw, cy + halfSw, 2*r, 2*r, 90, 90, ArcType.ROUND); // Bo dưới phải

        // 3. Vẽ vạch kẻ đường (Vạch liền, vạch đứt, vạch đi bộ)
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2 * scale);
        
        // Vạch liền màu vàng ở trung tâm (tim đường)
        gc.setStroke(Color.web("#f1c40f")); 
        gc.strokeLine(cx, 0, cx, cy - halfSw - 20 * scale);
        gc.strokeLine(cx, cy + halfSw + 20 * scale, cx, gc.getCanvas().getHeight());
        gc.strokeLine(0, cy, cx - halfSw - 20 * scale, cy);
        gc.strokeLine(cx + halfSw + 20 * scale, cy, gc.getCanvas().getWidth(), cy);

        // Vạch đứt màu trắng (phân làn)
        gc.setStroke(Color.WHITE);
        gc.setLineDashes(15 * scale); // Vạch đứt
        double laneW = roadWidth * scale / 4; // Chia làm 4 làn
        
        gc.strokeLine(cx - laneW, 0, cx - laneW, cy - halfSw - 20 * scale); // Phân làn dọc trái
        gc.strokeLine(cx + laneW, 0, cx + laneW, cy - halfSw - 20 * scale); // Phân làn dọc phải
        gc.setLineDashes(0); // Reset vạch

        // 4. Vẽ vạch đi bộ (mấy vạch kẻ song song)
        gc.setLineWidth(10 * scale);
        for (int i = 0; i < 5; i++) {
            double offset = i * 20 * scale;
            gc.strokeLine(cx - halfSw, cy - halfSw - 50 * scale + offset, cx + halfSw, cy - halfSw - 50 * scale + offset); // Vạch trên
            gc.strokeLine(cx - halfSw, cy + halfSw + 10 * scale + offset, cx + halfSw, cy + halfSw + 10 * scale + offset); // Vạch dưới
        }
        gc.setLineWidth(2 * scale); // Reset width

        // 5. Vẽ đèn giao thông (Đặt ở góc vỉa hè)
        // Chú ý: Cần chỉnh lại góc quay đèn cho đúng hướng. Class TrafficLights cần thêm góc quay.
        if (lights.size() >= 4) {
            // Đèn cho nhánh trên (Nhìn xuống)
            lights.get(0).draw(gc, cx - halfSw - 40 * scale, cy - halfSw - 100 * scale); 
            // Đèn cho nhánh phải (Nhìn trái) - Cần Class TrafficLights có hàm draw với angle
            // lights.get(1).draw(gc, cx + halfSw + 10 * scale, cy - halfSw - 40 * scale, 90); 
            // ... Tương tự cho các đèn khác ...
        }
    }
}