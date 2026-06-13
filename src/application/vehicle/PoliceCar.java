package application.vehicle;

/**
 * PoliceCar - Lớp đại diện cho xe cảnh sát.
 * Đây là một loại xe ưu tiên.

 */
public class PoliceCar extends Vehicles {

    public PoliceCar(double x, double y, DrivingStrategy brain) {
    	super(x, y, VehicleConfig.POLICE, brain);
    }
}