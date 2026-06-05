// File: PoliceCar.java
package application.vehicle;

/**
 * PoliceCar - Lớp đại diện cho xe cảnh sát.
 * Đây là một loại xe ưu tiên.

 */
public class PoliceCar extends Vehicles {

    public PoliceCar(double x, double y, DrivingStrategy brain) {
        // x, y, width, height, speed, angle, type, brain, isEmergency
        // Xe cảnh sát vừa: 42x18, tốc độ nhanh: 2.6, isEmergency = true
        super(x, y, 42, 18, 2.6, 0, "PoliceCar", brain, true);
    }
}