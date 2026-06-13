package application.map;

public class FullCountdownStrategy implements LightDisplayStrategy {
    @Override
    public String getDisplayText(int currentState, int ticksRemaining) {
        // Luôn luôn hiển thị số giây còn lại
        return String.valueOf(ticksRemaining);
    }
}