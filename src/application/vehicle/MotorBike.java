package application.vehicle;

/**
 * MotorBike - Lớp đại diện cho xe máy.
 * Chiếc xe này nhỏ hơn, nhanh hơn và linh hoạt hơn xe hơi.
 */
public class MotorBike extends Vehicles {

    public MotorBike(double x, double y, DrivingStrategy brain) {
    	super(x, y, VehicleConfig.MOTORBIKE, brain);
    }
}