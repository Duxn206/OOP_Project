<<<<<<< HEAD
// File: Junction.java
=======
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
package application;

import java.util.ArrayList;
import java.util.List;
<<<<<<< HEAD

public abstract class Junction {
    protected double x;
    protected double y;
    protected int armCount;          // Số nhánh (3, 4, 5, 6)
    protected double startAngle;     // Góc bắt đầu
    protected double roadWidth;      // Chiều rộng đường
    protected double junctionRadius; // Bán kính giao lộ (Dùng để trim RoadSegment)
    
    protected List<TrafficLights> lights = new ArrayList<>();
    protected boolean[] activeArms;

    public Junction(double x, double y, int armCount, double startAngle, double roadWidth) {
        this.x = x;
        this.y = y;
        this.armCount = armCount;
        this.startAngle = startAngle;
        this.roadWidth = roadWidth;
        
        // Bán kính vùng lõi của giao lộ (Để nối RoadSegment không bị đâm xuyên)
        this.junctionRadius = roadWidth / 1.2; 
        
        this.activeArms = new boolean[armCount];
        for (int i = 0; i < armCount; i++) {
            this.activeArms[i] = true; // Mặc định bật tất cả các nhánh
            // Thêm đèn giao thông cho từng nhánh (Áp dụng Strategy đếm ngược)
            this.lights.add(new TrafficLights(12, 3, 10, LightConstants.RED, new FullCountdownStrategy()));
        }
    }

    public void updateLights() {
        for (TrafficLights light : lights) {
            light.tick();
        }
    }

    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public int getArmCount() { return armCount; }
    public double getStartAngle() { return startAngle; }
    public double getRoadWidth() { return roadWidth; }
    public double getJunctionRadius() { return junctionRadius; }
    public List<TrafficLights> getLights() { return lights; }
    public boolean[] getActiveArms() { return activeArms; }
=======
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Junction {

    protected double x, y; // Tọa độ thực của nút giao (world coordinates)
    protected double roadWidth = 240; // Chiều rộng mặc định
    protected List<TrafficLights> lights = new ArrayList<>();
    protected boolean[] activeArms;

    // --- CONSTRUCTORS ---

    public Junction(double x, double y, int armCount) {
        this.x = x;
        this.y = y;
        this.activeArms = new boolean[armCount];
        for (int i = 0; i < armCount; i++) activeArms[i] = true;
    }

    public Junction(double x, double y) {
        this(x, y, 0); // Gọi constructor trên với 0 nhánh mặc định
    }

    // --- TEMPLATE METHOD (Hàm entry point duy nhất) ---

    /**
     * Hàm render là điểm vào chính từ CityMap. 
     * Khóa 'final' để đảm bảo thứ tự vẽ không bị lớp con phá vỡ.
     */
    public final void render(GraphicsContext gc, double scale) {
        gc.save(); // Bảo vệ trạng thái canvas
        try {
            // Thứ tự vẽ từ dưới lên trên:
            drawRoads(gc, scale);           // 1. Nhựa đường
            drawSpecialFeatures(gc, scale); // 2. Vạch kẻ, đảo cỏ, bùng binh
            drawLights(gc, scale);          // 3. Đèn giao thông
            
            // drawDebugInfo(gc, scale);    // Bật lên nếu muốn xem tọa độ
        } catch (Exception e) {
            System.err.println("Lỗi render tại Junction (" + x + "," + y + "): " + e.getMessage());
        }
        gc.restore(); // Khôi phục trạng thái canvas
    }

    /** Alias của render để tương thích nếu chỗ khác gọi .draw() */
    public void draw(GraphicsContext gc, double scale) {
        render(gc, scale);
    }

    // --- CÁC HÀM ABSTRACT (Lớp con như FiveWay phải triển khai) ---

    protected abstract void drawRoads(GraphicsContext gc, double scale);
    protected abstract void drawSpecialFeatures(GraphicsContext gc, double scale);
    protected abstract void drawLights(GraphicsContext gc, double scale);

    // --- HÀM HỖ TRỢ (HELPERS) ---

    /** Trả về bán kính vùng lõi để RoadSegment khớp nối */
    public double getJunctionRadius() {
        return roadWidth / 2;
    }

    /** Vẽ vạch vàng xuyên tâm */
    protected void drawCenterYellowLine(GraphicsContext gc, double scale, double angle) {
        gc.setStroke(Color.YELLOW);
        gc.setLineWidth(2 * scale);
        double r = getJunctionRadius() * scale;
        
        gc.save();
        gc.translate(x * scale, y * scale);
        gc.rotate(angle);
        gc.strokeLine(-r, 0, r, 0); 
        gc.restore();
    }

    /** Đặt đèn tại vị trí chuẩn của nhánh đường */
    protected void renderLightAt(GraphicsContext gc, double scale, double angle, TrafficLights light) {
        if (light == null) return;

        double distFromCenter = (roadWidth / 2 + 15) * scale; 
        double distFromLaneCenter = (roadWidth / 2 - 30) * scale; 
        
        double rad = Math.toRadians(angle);
        // Tính toán tọa độ đèn dựa trên góc xoay của nhánh
        double lx = (x * scale) + distFromCenter * Math.cos(rad) - distFromLaneCenter * Math.sin(rad);
        double ly = (y * scale) + distFromCenter * Math.sin(rad) + distFromLaneCenter * Math.cos(rad);
        
        light.draw(gc, lx, ly, scale); 
    }

    public void update() {
        for (TrafficLights light : lights) {
            if (light != null) light.tick();
        }
    }

    // --- GETTERS & SETTERS ---

    public List<TrafficLights> getLights() { return lights; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getRoadWidth() { return roadWidth; }
    
    public void setArms(boolean... states) {
        for (int i = 0; i < states.length && i < activeArms.length; i++) {
            activeArms[i] = states[i];
        }
    }

    private void drawDebugInfo(GraphicsContext gc, double scale) {
        gc.setFill(Color.WHITE);
        gc.fillText("ID: " + this.hashCode() % 100, x * scale, (y - 20) * scale);
    }
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
}