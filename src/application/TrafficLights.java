<<<<<<< HEAD
// File: TrafficLights.java
package application;

public class TrafficLights {
    private int currentState;       // 0=GREEN, 1=YELLOW, 2=RED
    private int greenDuration;      
    private int yellowDuration;     
    private int redDuration;        
    private int ticksInState;       
    
    // Yêu cầu mới: Loại đèn đếm ngược
    private LightDisplayStrategy displayStrategy;

    public TrafficLights(int greenDuration, int yellowDuration, int redDuration, int startState, LightDisplayStrategy displayStrategy) {
=======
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
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
        this.greenDuration = greenDuration;
        this.yellowDuration = yellowDuration;
        this.redDuration = redDuration;
        this.currentState = startState;
<<<<<<< HEAD
        this.displayStrategy = displayStrategy;
        this.ticksInState = 0;
    }

    public void tick() {
        ticksInState++;
=======
        this.ticksInState = 0;
    }
    
    /**
     * Cập nhật đèn mỗi giây (tick).
     */
    public void tick() {
        ticksInState++;
        
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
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
<<<<<<< HEAD

=======
    
    /**
     * Chuyển sang màu tiếp theo (GREEN → YELLOW → RED → GREEN).
     */
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
    public void switchColor() {
        ticksInState = 0;
        currentState = (currentState + 1) % 3;
    }
<<<<<<< HEAD

    public int getCurrentState() {
        return currentState;
    }

    // --- CÁC HÀM HỖ TRỢ LẤY DỮ LIỆU ---

    // Tính thời gian còn lại của đèn hiện tại
    public int getRemainingSeconds() {
        switch (currentState) {
            case LightConstants.GREEN: return greenDuration - ticksInState;
            case LightConstants.YELLOW: return yellowDuration - ticksInState;
            case LightConstants.RED: return redDuration - ticksInState;
            default: return 0;
        }
    }

    // Nhờ Strategy quyết định xem có xuất ra chữ số đếm ngược không
    public String getDisplayText() {
        if (displayStrategy != null) {
            return displayStrategy.getDisplayString(this);
        }
        return "";
    }
}
=======
    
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
    /**
     * Hàm draw cơ bản (dạng cột đứng) để khớp với các lời gọi từ Junction/TrafficController.
     * * @param gc Graphics context
     * @param x Tọa độ x
     * @param y Tọa độ y
     */
    public void draw(GraphicsContext gc, double x, double y) {
        // Gọi hàm draw có scale với giá trị mặc định là 1.0
        draw(gc, x, y, 1.0);
    }

    /**
     * Hàm draw có hỗ trợ scale để đồng bộ với hệ thống zoom của bản đồ.
     */
    public void draw(GraphicsContext gc, double x, double y, double scale) {
        double width = 14 * scale;
        double height = 35 * scale;
        double radius = 8 * scale;
        double padding = 3 * scale;

        // 1. Vẽ thân hộp đèn (hình chữ nhật bo góc)
        gc.setFill(Color.web("#2c3e50")); // Màu xám đen kim loại
        gc.fillRoundRect(x - width / 2, y - height / 2, width, height, 5 * scale, 5 * scale);

        // 2. Vẽ cột đứng phía dưới hộp đèn
        gc.setStroke(Color.web("#34495e"));
        gc.setLineWidth(4 * scale);
        gc.strokeLine(x, y + height / 2, x, y + height / 2 + 15 * scale);

        // 3. Vẽ 3 bóng đèn (Đỏ, Vàng, Xanh)
        
        // Đèn Đỏ (Trên cùng)
        gc.setFill(currentState == LightConstants.RED ? Color.RED : Color.web("#4d0000"));
        gc.fillOval(x - radius / 2, y - height / 2 + padding, radius, radius);

        // Đèn Vàng (Giữa)
        gc.setFill(currentState == LightConstants.YELLOW ? Color.YELLOW : Color.web("#4d4d00"));
        gc.fillOval(x - radius / 2, y - height / 2 + padding + radius + 2 * scale, radius, radius);

        // Đèn Xanh (Dưới cùng)
        gc.setFill(currentState == LightConstants.GREEN ? Color.LIME : Color.web("#004d00"));
        gc.fillOval(x - radius / 2, y - height / 2 + padding + (radius + 2 * scale) * 2, radius, radius);
        
        // 4. Vẽ quầng sáng nhẹ nếu đèn đang bật (tạo hiệu ứng phát sáng)
        drawGlow(gc, x, y, radius, scale);
    }

    /**
     * Hiệu ứng phát sáng nhẹ cho bóng đèn đang bật.
     */
    private void drawGlow(GraphicsContext gc, double x, double y, double radius, double scale) {
        double height = 35 * scale;
        double padding = 3 * scale;
        double glowX = x - radius / 2;
        double glowY = 0;

        if (currentState == LightConstants.RED) {
            gc.setStroke(Color.web("#ff0000", 0.4));
            glowY = y - height / 2 + padding;
        } else if (currentState == LightConstants.YELLOW) {
            gc.setStroke(Color.web("#ffff00", 0.4));
            glowY = y - height / 2 + padding + radius + 2 * scale;
        } else if (currentState == LightConstants.GREEN) {
            gc.setStroke(Color.web("#00ff00", 0.4));
            glowY = y - height / 2 + padding + (radius + 2 * scale) * 2;
        }

        if (glowY != 0) {
            gc.setLineWidth(2 * scale);
            gc.strokeOval(glowX - 2 * scale, glowY - 2 * scale, radius + 4 * scale, radius + 4 * scale);
        }
    }
}
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
