package application.vehicle;

/**
 * FireTruck - Lớp đại diện cho xe chữa cháy.
 * Đây là một loại xe ưu tiên.
 */
public class FireTruck extends Vehicles {

    public FireTruck(double x, double y, DrivingStrategy brain) {
    	super(x, y, VehicleConfig.FIRE_TRUCK, brain);
    }
}