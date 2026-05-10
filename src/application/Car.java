// File: Car.java
package application;

public class Car extends Vehicles {
    public Car(double x, double y, DrivingStrategy strategy) {
        // x, y, width=40, height=20, speed=2.0, angle=0, type="Car", strategy, isEmergency=false
        super(x, y, 40, 20, 2.0, 0, "Car", strategy, false);
    }
}