package application.map;

public class TenSecondsStrategy implements LightDisplayStrategy {
    @Override
    public String getDisplayText(int currentState, int ticksRemaining) {
        // Chỉ khi thời gian còn <= 10 giây mới hiển thị số
        if (ticksRemaining <= 10) {
            return String.valueOf(ticksRemaining);
        }
        return "";
    }
}