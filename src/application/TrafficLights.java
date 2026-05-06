package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Đèn giao thông (Traffic Lights) với 3 trạng thái: Xanh, Vàng, Đỏ.
 * 
 * ✅ Render dạng Gantry (Long môn) - treo ngang trên đường
 */
public class TrafficLights {
    
    private int currentState;       // 0=GREEN, 1=YELLOW, 2=RED
    private int greenDuration;      // số tick đèn xanh
    private int yellowDuration;     // số tick đèn vàng
    private int redDuration;        // số tick đèn đỏ
    private int ticksInState;       // đã ở trạng thái hiện tại bao lâu
    
    public TrafficLights(int greenDuration, int yellowDuration, int redDuration, int startState) {
        this.greenDuration = greenDuration;
        this.yellowDuration = yellowDuration;
        this.redDuration = redDuration;
        this.currentState = startState;
        this.ticksInState = 0;
    }
    
    /**
     * Cập nhật đèn mỗi giây (tick).
     */
    public void tick() {
        ticksInState++;
        
        switch (currentState) {
            case LightConstants.GREEN:
                if (ticksInState >= greenDuration) switchColor();
                break;
            case LightConstants.YELLOW:
                if (ticksInState >= yellowDuration) switchColor();
                break;
            case LightConstants.RED:
                if (ticksInState >= redDuration) switchColor();
                break;
        }
    }
    
    /**
     * Chuyển sang màu tiếp theo (GREEN → YELLOW → RED → GREEN).
     */
    public void switchColor() {
        ticksInState = 0;
        currentState = (currentState + 1) % 3;
    }
    
    public int getCurrentState() {
        return currentState;
    }
    
    /**
     * Vẽ đèn dạng Long môn (Gantry) - thanh ngang treo 3 đèn.
     * 
     * @param gc Graphics context
     * @param x Tọa độ x cột đèn (canvas pixels)
     * @param y Tọa độ y cột đèn (canvas pixels)
     * @param scale Tỷ lệ zoom
     * @param rotation Góc xoay thanh ngang (độ)
     * @param roadWidth Chiều rộng đường (world units)
     */
    public void drawGantry(GraphicsContext gc, double x, double y, 
                          double scale, double rotation, double roadWidth) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(rotation);
        
        // Kích thước cột và thanh
        double poleHeight = 80 * scale;
        double poleWidth = 8 * scale;
        double beamLength = roadWidth * scale * 0.9;
        double beamWidth = 6 * scale;
        double lightSize = 12 * scale;
        
        // Vẽ cột đứng
        gc.setFill(Color.web("#34495e"));
        gc.fillRect(-poleWidth / 2, -poleHeight, poleWidth, poleHeight);
        
        // Vẽ thanh ngang
        gc.fillRect(-beamLength / 2, -poleHeight - beamWidth, beamLength, beamWidth);
        
        // Vẽ 3 đèn trên thanh ngang
        double spacing = beamLength / 4.0;
        double lightY = -poleHeight - beamWidth - lightSize - 5 * scale;
        
        // Đèn trái (RED)
        gc.setFill(currentState == LightConstants.RED ? Color.RED : Color.web("#555"));
        gc.fillOval(-spacing - lightSize / 2, lightY, lightSize, lightSize);
        
        // Đèn giữa (YELLOW)
        gc.setFill(currentState == LightConstants.YELLOW ? Color.YELLOW : Color.web("#555"));
        gc.fillOval(-lightSize / 2, lightY, lightSize, lightSize);
        
        // Đèn phải (GREEN)
        gc.setFill(currentState == LightConstants.GREEN ? Color.LIME : Color.web("#555"));
        gc.fillOval(spacing - lightSize / 2, lightY, lightSize, lightSize);
        
        gc.restore();
    }
}
