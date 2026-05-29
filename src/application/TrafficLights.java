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
        this.greenDuration = greenDuration;
        this.yellowDuration = yellowDuration;
        this.redDuration = redDuration;
        this.currentState = startState;
        this.displayStrategy = displayStrategy;
        this.ticksInState = 0;
    }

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

    public void switchColor() {
        ticksInState = 0;
        currentState = (currentState + 1) % 3;
    }

    public int getCurrentState() {
        return currentState;
    }

    // =========================================================
    // --- MỚI THÊM: Setter để Controller đổi chiến thuật hiển thị ---
    // =========================================================
    public void setDisplayStrategy(LightDisplayStrategy displayStrategy) {
        this.displayStrategy = displayStrategy;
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
            // ĐÃ SỬA: Gọi đúng tên hàm getDisplayText của Interface và truyền vào 2 tham số
            return displayStrategy.getDisplayText(this.currentState, getRemainingSeconds());
        }
        return "";
    }
}