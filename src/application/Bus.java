
package application;

public class Bus extends Vehicles {
    public Bus(double x, double y, DrivingStrategy strategy) {
        // x, y, width=60, height=18, speed=2.0, angle=0, type="Bus", strategy, isEmergency=false
        super(x, y, 60, 18, 2.0, 0, "Bus", strategy, false);
    }
}