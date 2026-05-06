package application;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class TrafficLights {
    // Trạng thái hiện tại (sẽ nhận giá trị 0, 1, hoặc 2)
    private int currentState; 
    
    private int timer; 
    private int redDuration, greenDuration, yellowDuration;
    private int displayMode; // 1: Đếm suốt, 2: Không đếm, 3: <10s mới đếm

    public TrafficLights(int red, int green, int yellow, int mode) {
    	this.redDuration = red;
        this.greenDuration = green;
        this.yellowDuration = yellow;
        this.displayMode = mode;

        // Tạo đối tượng ngẫu nhiên
        Random rand = new Random();
        // rand.nextInt(3) sẽ trả về ngẫu nhiên 0, 1, hoặc 2
        this.currentState = rand.nextInt(3); 

        // Gán thời gian tương ứng với trạng thái ngẫu nhiên đó
        if (this.currentState == LightConstants.RED) {
            this.timer = redDuration;
        } else if (this.currentState == LightConstants.GREEN) {
            this.timer = greenDuration;
        } else {
            this.timer = yellowDuration;
        }
    }

    // Hàm cập nhật thời gian (gọi mỗi giây)
    public void tick() {
        timer--;
        if (timer <= 0) {
            switchColor();
        }
    }

    // Logic chuyển màu đèn
    public void switchColor() {
        if (currentState == LightConstants.RED) {
            currentState = LightConstants.GREEN;
            timer = greenDuration;
        } else if (currentState == LightConstants.GREEN) {
            currentState = LightConstants.YELLOW;
            timer = yellowDuration;
        } else {
            currentState = LightConstants.RED;
            timer = redDuration;
        }
    }

    // Vẽ đèn lên màn hình
    public void draw(GraphicsContext gc, double x, double y) {
        // Vẽ khung đèn
        gc.setFill(Color.BLACK);
        gc.fillRect(x, y, 30, 90);

        // Vẽ các bóng đèn dựa trên currentState
        // Đèn Đỏ
        gc.setFill(currentState == LightConstants.RED ? Color.RED : Color.rgb(60, 0, 0));
        gc.fillOval(x + 5, y + 5, 20, 20);
        
        // Đèn Vàng
        gc.setFill(currentState == LightConstants.YELLOW ? Color.YELLOW : Color.rgb(60, 60, 0));
        gc.fillOval(x + 5, y + 35, 20, 20);
        
        // Đèn Xanh
        gc.setFill(currentState == LightConstants.GREEN ? Color.LIME : Color.rgb(0, 60, 0));
        gc.fillOval(x + 5, y + 65, 20, 20);

        // Logic hiển thị số giây
        renderTimer(gc, x, y);
    }

    private void renderTimer(GraphicsContext gc, double x, double y) {
        String text = "";
        if (displayMode == 1) text = String.valueOf(timer);
        else if (displayMode == 3 && timer <= 10) text = String.valueOf(timer);

        if (!text.isEmpty()) {
            gc.setFill(Color.BLACK); // Màu chữ số
            gc.setFont(new Font("Arial Bold", 15));
            gc.fillText(text, x + 35, y + 50);
        }
    }

    // Getter để xe "hỏi" xem đèn đang màu gì
    public int getCurrentState() {
        return currentState;
    }
}