package application;
public class FullCountdownStrategy implements LightDisplayStrategy {
    @Override
    public String getDisplayString(TrafficLights light) {
        return String.valueOf(light.getRemainingSeconds());
    }
}