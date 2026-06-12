package application.vehicle;

/**
 * Lớp Bus (Xe buýt).
 * Đã lược bỏ toàn bộ code vẽ để chuyển sang BasicRenderEngine.
 * Kích thước được tinh chỉnh để nằm gọn trong làn đường.
 */
public class Bus extends Vehicles {

    public Bus(double x, double y, DrivingStrategy brain) {
    	super(x, y, VehicleConfig.BUS, brain);
    }

}