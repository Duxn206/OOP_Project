package application.map;

public class TrafficLights {
    private int currentState;
    private int remainingSeconds; // Chỉ chứa số giây bị Ngã tư ép vào
    private LightDisplayStrategy displayStrategy;

    public TrafficLights(int startState, LightDisplayStrategy displayStrategy) {
        this.currentState = startState;
        this.displayStrategy = displayStrategy;
    }

    // Nhận lệnh đè từ Ngã tư (Junction)
    public void setSyncedState(int state, int remainingSeconds) {
        this.currentState = state;
        this.remainingSeconds = remainingSeconds;
    }

    public int getCurrentState() { return currentState; }
    
    public void setDisplayStrategy(LightDisplayStrategy displayStrategy) {
        this.displayStrategy = displayStrategy;
    }

    public String getDisplayText() {
        if (displayStrategy != null) return displayStrategy.getDisplayText(this.currentState, this.remainingSeconds);
        return "";
    }
}