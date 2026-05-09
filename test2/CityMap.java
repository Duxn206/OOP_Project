package application;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;

public class CityMap {
    private List<Junction> junctions;
    private double currentZoom = 1.0; // Tỷ lệ phóng to/thu nhỏ mặc định

    public CityMap() {
        junctions = new ArrayList<>();
        initMap();
    }

    // Thiết lập các ngã rẽ tại các vị trí cụ thể trên bản đồ
    private void initMap() {
        // Ví dụ: Đặt một Ngã tư ở trung tâm
        junctions.add(new Crossroad(400, 300));
        
        // Đặt một Ngã ba ở bên trái
        junctions.add(new ThreeWay(100, 300));
        
        // Đặt một Ngã năm ở phía dưới
        junctions.add(new FiveWay(960, 540));
    }

    // Hàm vẽ toàn bộ bản đồ
    public void render(GraphicsContext gc) {
        // Vẽ từng ngã rẽ trong danh sách
        for (Junction j : junctions) {
            j.draw(gc, currentZoom);
        }
    }

    // Hàm cập nhật trạng thái các đèn giao thông trong toàn thành phố
    public void updateLights() {
        for (Junction j : junctions) {
            for (TrafficLights light : j.getLights()) {
                light.tick(); // Mỗi giây gọi hàm này một lần
            }
        }
    }

    // Getter và Setter cho Zoom để thực hiện yêu cầu "To lên - Nhỏ đi"
    public void setZoom(double zoom) {
        this.currentZoom = zoom;
    }

    public List<Junction> getJunctions() {
        return junctions;
    }
}