
package application;

public class Ambulance extends Vehicles {
    public Ambulance(double x, double y, DrivingStrategy strategy) {
        // x, y, width=70, height=20, speed=2.0, angle=0, type="Bus", strategy, isEmergency=false
        super(x, y, 70, 20, 2.0, 0, "Ambulance", strategy, true);
    }
}