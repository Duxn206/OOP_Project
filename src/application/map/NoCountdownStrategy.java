package application.map;

public class NoCountdownStrategy implements LightDisplayStrategy {
    @Override
    public String getDisplayText(int currentState, int ticksRemaining) {
        // Không trả về gì cả (chuỗi rỗng) để RenderEngine không vẽ số
        return ""; 
    }
}