// File: CustomJunction.java
package application.map;

public class CustomJunction extends Junction {
    private double[] specificAngles;

    public CustomJunction(double x, double y, double roadWidth, double[] angles) {
        // Tự động nhận diện số nhánh đường dựa vào độ dài mảng angles
        super(x, y, angles.length, 0, roadWidth); 
        this.specificAngles = angles;
        
        // Cấp cho nó cái bán kính bùng binh to một chút để bao trọn các nhánh
        this.junctionRadius = roadWidth * 0.9; 
    }

    public double[] getSpecificAngles() {
        return specificAngles;
    }

    // ĐÃ FIX: Đổi kiểu dữ liệu thành double và gán thẳng vào biến junctionRadius
    public void setJunctionRadius(double radius) {
        this.junctionRadius = radius;
    }
}