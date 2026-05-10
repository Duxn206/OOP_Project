
package application;

public class PoliceCar extends Vehicles {
    public PoliceCar(double x, double y, DrivingStrategy strategy) {
        // x, y, width=70, height=20, speed=2.0, angle=0, type="PoliceCar", strategy, isEmergency=true
        super(x, y, 70, 20, 2.0, 0, "PoliceCar", strategy, true);
    }
}