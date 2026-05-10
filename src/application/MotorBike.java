
package application;

public class MotorBike extends Vehicles {
    public MotorBike(double x, double y, DrivingStrategy strategy) {
        // x, y, width=20, height=13, speed=2.0, angle=0, type="MotorBike", strategy, isEmergency=false
        super(x, y, 20, 13, 2.0, 0, "MotorBike", strategy, false);
    }
}