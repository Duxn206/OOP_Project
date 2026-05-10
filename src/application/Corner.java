// File: Corner.java
package application;

/**
 * Lớp đại diện cho một khúc cua (Góc đường).
 * Nơi 2 đoạn đường giao nhau nhưng không phải là ngã tư, 
 * không có đèn tín hiệu và không có vạch đi bộ.
 */
public class Corner extends Junction {
    
    private double angle1;
    private double angle2;

    public Corner(double x, double y, double angle1, double angle2) {
        // armCount = 2, startAngle = angle1, roadWidth = 120 (mặc định)
        super(x, y, 2, angle1, 120); 
        this.angle1 = angle1;
        this.angle2 = angle2;

        // Quan trọng: Khúc cua trơn thì KHÔNG có đèn giao thông!
        // Hàm super() đã lỡ tạo đèn, ta phải clear nó đi.
        this.lights.clear(); 
    }

    // Getters cho 2 góc cua nếu sau này View cần vẽ vạch kẻ cong
    public double getAngle1() { return angle1; }
    public double getAngle2() { return angle2; }
}