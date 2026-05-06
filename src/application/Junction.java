package application;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Lớp trừu tượng cho mọi loại giao lộ.
 * 
 * CÁC FIX QUAN TRỌNG:
 * 1. Thêm getJunctionRadius(): Để RoadSegment biết điểm dừng, tránh Overlapping.
 * 2. Thêm drawCenterYellowLine(): Đảm bảo vạch vàng xuyên tâm liên tục.
 * 3. Thêm renderLightAt(): Chuẩn hóa vị trí đèn bên phải lề đường.
 */
public abstract class Junction {

    protected double x, y;
    protected double roadWidth = 240;          // Chiều rộng mỗi trục đường
    protected List<TrafficLights> lights = new ArrayList<>();
    protected boolean[] activeArms; 

    public Junction(double x, double y, int armCount) {
        this.x = x;
        this.y = y;
        this.activeArms = new boolean[armCount];
        for (int i = 0; i < armCount; i++) activeArms[i] = true;
    }

    // Template Method – KHÔNG override trong lớp con
    public final void render(GraphicsContext gc, double scale) {
        drawRoads(gc, scale);
        drawSpecialFeatures(gc, scale);
        drawLights(gc, scale);
    }

    protected abstract void drawRoads(GraphicsContext gc, double scale);
    protected abstract void drawSpecialFeatures(GraphicsContext gc, double scale);
    protected abstract void drawLights(GraphicsContext gc, double scale);

    // --- PHƯƠNG THỨC FIX LỖI KHỚP NỐI ---
    
    /** 
     * Trả về bán kính vùng lõi của nút giao. 
     * File RoadSegment_2.java sẽ gọi hàm này để biết điểm bắt đầu/kết thúc nhựa đường.
     */
    public double getJunctionRadius() {
        return roadWidth / 2;
    }

    // --- PHƯƠNG THỨC FIX VẠCH KẺ ---

    /**
     * Vẽ vạch vàng nối liền mạch giữa các nhánh để tránh cảm giác đứt gãy.
     */
    protected void drawCenterYellowLine(GraphicsContext gc, double scale, double angle) {
        gc.setStroke(Color.YELLOW);
        gc.setLineWidth(2 * scale);
        double r = getJunctionRadius() * scale;
        
        gc.save();
        gc.translate(x * scale, y * scale);
        gc.rotate(angle);
        gc.strokeLine(-r, 0, r, 0); // Vẽ xuyên tâm từ mép này sang mép kia
        gc.restore();
    }

    // --- PHƯƠNG THỨC FIX ĐÈN GIAO THÔNG ---

    /**
     * Đặt đèn chuẩn tại lề phải, trước vạch dừng của mỗi nhánh.
     */
    protected void renderLightAt(GraphicsContext gc, double scale, double angle, TrafficLights light) {
        double distFromCenter = (roadWidth / 2 + 10) * scale; // Đẩy ra ngoài vạch dừng chút ít
        double distFromLaneCenter = (roadWidth / 2 - 25) * scale; // Đẩy sang lề phải của làn
        
        double rad = Math.toRadians(angle);
        double lx = (x * scale) + distFromCenter * Math.cos(rad) - distFromLaneCenter * Math.sin(rad);
        double ly = (y * scale) + distFromCenter * Math.sin(rad) + distFromLaneCenter * Math.cos(rad);
        
        light.draw(gc, lx, ly, scale);
    }

    /** Cập nhật tất cả đèn (gọi mỗi giây). */
    public void update() {
        for (TrafficLights light : lights) light.tick();
    }

    public List<TrafficLights> getLights() { return lights; }
    public double getX()         { return x; }
    public double getY()         { return y; }
    public double getRoadWidth() { return roadWidth; }
    
    public void setArms(boolean... states) {
        for (int i = 0; i < states.length && i < activeArms.length; i++) {
            activeArms[i] = states[i];
        }
    }
}
