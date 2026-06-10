// File: RoadSegment.java
package application.map;

/**
 * Lớp đại diện cho một đoạn đường nối giữa 2 giao lộ.
 * Model thuần túy: Chỉ lưu dữ liệu, KHÔNG chứa code vẽ đồ họa.
 */
public class RoadSegment {

    private final Junction startJunction;
    private final Junction endJunction;
    private final double width; 
    private final int laneCount; // 🔥 THÊM: Quản lý số làn đường
    
    public RoadSegment(Junction start, Junction end, double width, int laneCount) {
        this.startJunction = start;
        this.endJunction = end;
        this.width = width;
        this.laneCount = laneCount;
    }

    public static RoadSegment between(Junction start, Junction end) {
        // 🔥 ĐỔI SỐ 4 THÀNH SỐ 6 (Tổng cộng 6 làn, tức là 3 làn mỗi chiều)
        return new RoadSegment(start, end, start.getRoadWidth(), 6);
    }

    public int getLaneCount() { return laneCount; }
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