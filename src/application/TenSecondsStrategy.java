package application;
public class TenSecondsStrategy implements LightDisplayStrategy {
    @Override
    public String getDisplayString(TrafficLights light) {
        int remain = light.getRemainingSeconds();
        return remain <= 10 ? String.valueOf(remain) : "";
    }
}