package application.vehicle;


/**
 * Lớp Ambulance (Xe cứu thương).
 * Chỉ đóng vai trò là một Model chứa dữ liệu cơ bản.
 */
public class Ambulance extends Vehicles {

    // Constructor nhận tọa độ và bộ não (PriorityDriver)
    public Ambulance(double x, double y, DrivingStrategy brain) {
    	super(x, y, VehicleConfig.AMBULANCE, brain);
    }
}