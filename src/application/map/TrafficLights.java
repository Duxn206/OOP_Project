// File: TrafficLights.java
package application.map;

public class TrafficLights {
    private int currentState;       
    private int greenDuration;      
    private int yellowDuration;     
    private int redDuration;        
    private int ticksInState;       
    
    private LightDisplayStrategy displayStrategy;

    // 🔥 CÁC BIẾN ĐIỀU KHIỂN ĐỒNG BỘ
    private boolean isSynced = false;
    private int syncedRemainingSeconds = 0;

    public TrafficLights(int greenDuration, int yellowDuration, int redDuration, int startState, LightDisplayStrategy displayStrategy) {
        this.greenDuration = greenDuration;
        this.yellowDuration = yellowDuration;
        this.redDuration = redDuration;
        this.currentState = startState;
        this.displayStrategy = displayStrategy;
        this.ticksInState = 0;
    }

    // Nhận lệnh từ Junction
    public void setSyncedState(int state, int remainingSeconds) {
        this.isSynced = true;
        this.currentState = state;
        this.syncedRemainingSeconds = remainingSeconds;
    }

    public void tick() {
        if (isSynced) return; // Nếu đang trong chế độ đồng bộ thì cấm tự đếm số!
        
        // ... (Logic cũ giữ nguyên nếu cần dùng ngoài ngã tư)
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

    public void setDisplayStrategy(LightDisplayStrategy displayStrategy) {
        this.displayStrategy = displayStrategy;
    }

    public int getRemainingSeconds() {
        if (isSynced) {
            return syncedRemainingSeconds; // Luôn trả về số giây chính xác tuyệt đối do ngã tư cấp
        }
        
        switch (currentState) {
            case LightConstants.GREEN: return greenDuration - ticksInState;
            case LightConstants.YELLOW: return yellowDuration - ticksInState;
            case LightConstants.RED: return redDuration - ticksInState;
            default: return 0;
        }
    }

    public String getDisplayText() {
        if (displayStrategy != null) {
            return displayStrategy.getDisplayText(this.currentState, getRemainingSeconds());
        }
        return "";
    }
}