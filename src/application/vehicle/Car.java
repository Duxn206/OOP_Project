package application.vehicle;

/**
 * Lớp Car (Xe con).
 * Model thuần túy, mọi việc vẽ vời đã có BasicRenderEngine lo.
 */
public class Car extends Vehicles {

    public Car(double x, double y, DrivingStrategy brain) {
    	super(x, y, VehicleConfig.CAR, brain);
    }
}