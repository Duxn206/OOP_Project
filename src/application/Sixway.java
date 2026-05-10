// File: Sixway.java
package application;

/**
 * Ngã sáu (Six-way Junction).
 * Thừa kế mọi logic từ Junction, chỉ định nghĩa số nhánh là 6.
 */
public class Sixway extends Junction {

    /**
     * Khởi tạo Ngã 6
     * @param x Tọa độ x tâm vòng xuyến
     * @param y Tọa độ y tâm vòng xuyến
     * @param startAngle Góc bắt đầu của nhánh đầu tiên
     */
    public Sixway(double x, double y, double startAngle) {
        // super(x, y, armCount, startAngle, roadWidth)
        // Số nhánh = 6, Chiều rộng đường mặc định = 120
        super(x, y, 6, startAngle, 120); 
        
        // Vì đây thường là vòng xuyến lớn, ta có thể chỉnh bán kính 
        // vùng lõi to hơn một chút để xe bo cua rộng hơn
        this.junctionRadius = 100; 
    }
}