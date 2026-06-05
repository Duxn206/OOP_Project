package application.vehicle;


/**
 * Lớp Ambulance (Xe cứu thương).
 * Chỉ đóng vai trò là một Model chứa dữ liệu cơ bản.
 */
public class Ambulance extends Vehicles {

    // Constructor nhận tọa độ và bộ não (PriorityDriver)
    public Ambulance(double x, double y, DrivingStrategy brain) {
        /**
         * super(x, y, width, height, speed, angle, type, brain, isEmergency)
         * * - width=45, height=16: Kích thước đã thu nhỏ để không đè vạch
         * - speed=4.0: Tốc độ cơ sở (sẽ được brain điều chỉnh)
         * - isEmergency=true: Để bật đèn chớp và ưu tiên vượt đèn đỏ
         */
        super(x, y, 45, 16, 4.0, 0, "Ambulance", brain, true);
    }
}