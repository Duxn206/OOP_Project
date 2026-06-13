package application.map;

/**
 * Lớp RoadSegment đại diện cho một phân đoạn đường bộ nối liền hai giao lộ (Junction).
 * Đây là lớp Model dữ liệu, không chứa logic vẽ đồ họa (View), đảm bảo tính độc lập
 * giữa cấu trúc bản đồ và cách hiển thị.
 */
public class RoadSegment {

    private final Junction startJunction; // Giao lộ bắt đầu của đoạn đường
    private final Junction endJunction;   // Giao lộ kết thúc của đoạn đường
    private final double width;           // Chiều rộng mặt đường (tính bằng pixel)
    private final int laneCount;          // Số làn đường (dùng để tính toán luồng di chuyển)
    
    /**
     * Khởi tạo một phân đoạn đường.
     * @param start     Điểm bắt đầu.
     * @param end       Điểm kết thúc.
     * @param width     Độ rộng đường.
     * @param laneCount Tổng số làn đường trên đoạn này.
     */
    public RoadSegment(Junction start, Junction end, double width, int laneCount) {
        this.startJunction = start;
        this.endJunction = end;
        this.width = width;
        this.laneCount = laneCount;
    }

    /**
     * Factory method tiện ích để tạo nhanh một RoadSegment giữa hai Junction.
     * Mặc định đặt 6 làn xe (3 làn mỗi chiều).
     */
    public static RoadSegment between(Junction start, Junction end) {
        return new RoadSegment(start, end, start.getRoadWidth(), 6);
    }

    // Trả về số làn đường của đoạn đường
    public int getLaneCount() { 
        return laneCount; 
    }

    // ==========================================================
    // CÁC HÀM GETTER CƠ BẢN DÙNG BỞI ENGINE VÀ AI ĐIỀU KHIỂN
    // ==========================================================

    // Trả về tọa độ X của nút bắt đầu
    public double getStartX() { return startJunction.getX(); }
    // Trả về tọa độ Y của nút bắt đầu
    public double getStartY() { return startJunction.getY(); }
    // Trả về tọa độ X của nút kết thúc
    public double getEndX()   { return endJunction.getX(); }
    // Trả về tọa độ Y của nút kết thúc
    public double getEndY()   { return endJunction.getY(); }
    
    // Trả về chiều rộng của đoạn đường
    public double getWidth()  { return width; }
    
    // Trả về đối tượng giao lộ bắt đầu
    public Junction getStartJunction() { return startJunction; }
    // Trả về đối tượng giao lộ kết thúc
    public Junction getEndJunction()   { return endJunction; }
    
    /**
     * Định nghĩa tầng hiển thị (Z-index) của đoạn đường.
     * Mặc định các đoạn đường cơ bản thuộc Layer 1 (Mặt đất).
     * Các đối tượng như BridgeSegment sẽ ghi đè (override) giá trị này thành 2.
     */
    public int getLayer() { 
        return 1; 
    }
}