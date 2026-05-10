
package application;

public class PoliceCar extends Vehicles {
    public PoliceCar(double x, double y, DrivingStrategy strategy) {
        // x, y, width=40, height=14, speed=2.0, angle=0, type="PoliceCar", strategy, isEmergency=true
        super(x, y, 40, 14, 2.0, 0, "PoliceCar", strategy, true);
    }
}