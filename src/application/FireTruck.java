
package application;

public class FireTruck extends Vehicles {
    public FireTruck(double x, double y, DrivingStrategy strategy) {
        // x, y, width=60, height=18, speed=2.0, angle=0, type="FireTruck", strategy, isEmergency=true
        super(x, y, 60, 18, 2.0, 0, "FireTruck", strategy, true);
    }
}