
package application;

public class Bus extends Vehicles {
    public Bus(double x, double y, DrivingStrategy strategy) {
        // x, y, width=70, height=20, speed=2.0, angle=0, type="Bus", strategy, isEmergency=false
        super(x, y, 70, 20, 2.0, 0, "Bus", strategy, false);
    }
}