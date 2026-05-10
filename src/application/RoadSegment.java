// File: RoadSegment.java
package application;

/**
 * Lớp đại diện cho một đoạn đường nối giữa 2 giao lộ.
 * Model thuần túy: Chỉ lưu dữ liệu, KHÔNG chứa code vẽ đồ họa.
 */
public class RoadSegment {

    private final Junction startJunction;
    private final Junction endJunction;
    private final double width; 

    public RoadSegment(Junction start, Junction end, double width) {
        this.startJunction = start;
        this.endJunction = end;
        this.width = width;
    }

    /** Tạo nhanh từ hai Junction với chiều rộng mặc định của ngã tư */
    public static RoadSegment between(Junction start, Junction end) {
        // Lấy chiều rộng đường dựa vào thông số của ngã tư bắt đầu
        return new RoadSegment(start, end, start.getRoadWidth());
    }

    // ==========================================
    // CÁC HÀM GETTER CHO RENDER ENGINE VÀ XE
    // ==========================================

    public double getStartX() { return startJunction.getX(); }
    public double getStartY() { return startJunction.getY(); }
    public double getEndX()   { return endJunction.getX(); }
    public double getEndY()   { return endJunction.getY(); }
    
    public double getWidth()  { return width; }

    public Junction getStartJunction() { return startJunction; }
    public Junction getEndJunction()   { return endJunction; }
}