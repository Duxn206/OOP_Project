package application.map;

/**
 * Lớp CustomJunction đại diện cho các nút giao phức tạp có hình dạng không đối xứng.
 * Thay vì sử dụng cách chia đều góc (360/n), lớp này cho phép sếp định nghĩa 
 * chính xác góc của từng nhánh đường kết nối vào nút giao.
 */
public class CustomJunction extends Junction {
    
    // Mảng lưu trữ các góc độ cụ thể của từng nhánh đường (ví dụ: {0, 90, 180, 270})
    private double[] specificAngles;


    public CustomJunction(double x, double y, double roadWidth, double[] angles) {
        // Gọi constructor lớp cha (Junction):
        // angles.length: số lượng nhánh đường (armCount)
        // 0: góc bắt đầu mặc định (có thể bị ghi đè bởi specificAngles)
        // roadWidth: chiều rộng đường
        super(x, y, angles.length, 0, roadWidth); 
        
        this.specificAngles = angles;
        
        // Thiết lập bán kính nút giao dựa trên độ rộng đường
        this.junctionRadius = roadWidth * 0.9; 
    }

    /**
     * Trả về mảng các góc kết nối hiện có của nút giao.
     * Dùng bởi DrivingStrategy để tính toán hướng rẽ chính xác tại nút giao này.
     */
    public double[] getSpecificAngles() {
        return specificAngles;
    }

    /**
     * Cho phép điều chỉnh bán kính nút giao linh hoạt.
     */
    public void setJunctionRadius(double radius) {
        this.junctionRadius = radius;
    }
}