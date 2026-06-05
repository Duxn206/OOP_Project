// File: MotorBike.java
package application.vehicle;

/**
 * MotorBike - Lớp đại diện cho xe máy.
 * Chiếc xe này nhỏ hơn, nhanh hơn và linh hoạt hơn xe hơi.
 */
public class MotorBike extends Vehicles {

    public MotorBike(double x, double y, DrivingStrategy brain) {
        // x, y, width, height, speed, angle, type, brain, isEmergency
        // Xe máy nhỏ: 30x15, nhanh hơn: 2.5, isEmergency = false
        super(x, y, 30, 15, 2.5, 0, "MotorBike", brain, false);
    }
}