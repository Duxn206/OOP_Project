// File: FireTruck.java
package application.vehicle;

/**
 * FireTruck - Lớp đại diện cho xe chữa cháy.
 * Đây là một loại xe ưu tiên.
 */
public class FireTruck extends Vehicles {

    public FireTruck(double x, double y, DrivingStrategy brain) {
        // x, y, width, height, speed, angle, type, brain, isEmergency
        // Xe chữa cháy lớn: 50x25, tốc độ vừa phải: 2.2, isEmergency = true
        super(x, y, 50, 25, 2.2, 0, "FireTruck", brain, true);
    }
}