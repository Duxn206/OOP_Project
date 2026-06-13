package application.map;

/**
 * Lớp BridgeSegment mở rộng từ RoadSegment, đại diện cho các phân đoạn đường bộ 
 * đóng vai trò là cầu vượt (Overpass).
 * * Sự khác biệt chính so với đường bình thường là BridgeSegment có "tầng" (layer) 
 * và phạm vi tọa độ giới hạn để xác định phần nào của đoạn đường được "nổi" lên.
 */
public class BridgeSegment extends RoadSegment {
    
    // Tọa độ giới hạn theo trục X (vùng bắt đầu và kết thúc cầu)
    // Giúp xác định phần không gian mà các xe được coi là đang ở trên cao (Layer 2)
    private double bridgeMinX;
    private double bridgeMaxX;
    private double bridgeMinY, bridgeMaxY;

    public BridgeSegment(Junction start, Junction end, double width, int lanes, double minX, double maxX, double minY, double maxY) {
        super(start, end, width, lanes);
        this.bridgeMinX = minX; this.bridgeMaxX = maxX;
        this.bridgeMinY = minY; this.bridgeMaxY = maxY;
    }

    // Trả về tọa độ bắt đầu của phần cầu vượt
    public double getBridgeMinX() { 
        return bridgeMinX; 
    }

    // Trả về tọa độ kết thúc của phần cầu vượt
    public double getBridgeMaxX() { 
        return bridgeMaxX; 
    }
    public double getBridgeMinY() { return bridgeMinY;}
    public double getBridgeMaxY() { 
        return bridgeMaxY; 
    }
    /**
     * Ghi đè phương thức getLayer để chỉ định đoạn đường này thuộc tầng thứ 2.
     * Việc phân tầng giúp Engine vẽ (Render Engine) ưu tiên vẽ BridgeSegment 
     * lên trên xe cộ hoặc các đối tượng thuộc Layer 1 (mặt đất).
     */
    @Override
    public int getLayer() {return 2;}
}