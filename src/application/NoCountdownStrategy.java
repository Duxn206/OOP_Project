package application;
public class NoCountdownStrategy implements LightDisplayStrategy {
    @Override
    public String getDisplayString(TrafficLights light) {
        return ""; // Không hiển thị gì
    }
}