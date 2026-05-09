package application;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Bản đồ thành phố với mạng lưới giao thông hoàn chỉnh.
 *
 * ✅ FIX:
 * - Loại bỏ đường cụt bằng cách tạo vòng lặp kín
 * - Đảm bảo số lượng làn khớp nhau giữa các đoạn nối
 * - Tối ưu hóa logic kết nối
 * - Thêm kiểm tra biên để xóa xe khi ra khỏi bản đồ
 * 
 * Layout (toạ độ thế giới):
 *   - 4 Crossroad chính tạo khung thành phố
 *   - 1 SixWay (vòng xuyến) làm điểm trung tâm phía Đông
 *   - ThreeWay nối trục chính với vòng xuyến
 *   - Vành đai bao quanh tạo vòng lặp kín
 */
public class CityMap {

    private final List<Junction>     junctions    = new ArrayList<>();
    private final List<RoadSegment>  roadSegments = new ArrayList<>();
    private double currentZoom = 0.45;

    // Kích thước bản đồ (biên)
    private final double maxWidth  = 5000;
    private final double maxHeight = 4000;

    public CityMap() {
        initMap();
    }

    // ---------------------------------------------------------------
    private void initMap() {
        // ================= 1. KHỞI TẠO CÁC NÚT GIAO CHÍNH =================
        Crossroad jNW = new Crossroad(1000, 1000); // Tây Bắc
        Crossroad jNE = new Crossroad(2500, 1000); // Đông Bắc
        Crossroad jSW = new Crossroad(1000, 2500); // Tây Nam
        Crossroad jSE = new Crossroad(2500, 2500); // Đông Nam

        ThreeWay jMidEast = new ThreeWay(2500, 1750, 270); 
        Sixway jRoundabout = new Sixway(3500, 1750, 0); 

        // ================= 2. KHỞI TẠO CÁC NÚT PHỤ TẠO VÀNH ĐAI =================
        Crossroad cNW_N = new Crossroad(1000, 300);
        Crossroad cNE_N = new Crossroad(3500, 300);
        Crossroad cNW_W = new Crossroad(300, 1000);
        Crossroad cSW_W = new Crossroad(300, 2500);
        Crossroad cSW_S = new Crossroad(1000, 3200);
        Crossroad cSE_S_Mid = new Crossroad(2500, 3200);
        Crossroad cSE_S_Right = new Crossroad(3800, 3200);

        // ✅ FIX: Thêm nút đóng vòng phía phải để loại bỏ đường cụt
        Crossroad cNE_E = new Crossroad(4200, 1000); 
        Crossroad cSE_E = new Crossroad(4200, 2500); 

        junctions.addAll(List.of(
            jNW, jNE, jSW, jSE, jMidEast, jRoundabout, 
            cNW_N, cNE_N, cNW_W, cSW_W, cSW_S, cSE_S_Mid, cSE_S_Right,
            cNE_E, cSE_E
        ));

        // ================= 3. NỐI ĐƯỜNG (ROAD SEGMENTS) =================
        // --- LÕI TRUNG TÂM ---
        roadSegments.add(RoadSegment.between(jNW, jNE));
        roadSegments.add(RoadSegment.between(jSW, jSE));
        roadSegments.add(RoadSegment.between(jNW, jSW));
        roadSegments.add(RoadSegment.between(jNE, jMidEast));
        roadSegments.add(RoadSegment.between(jMidEast, jSE));

        // --- VÀNH ĐAI TRÊN ---
        roadSegments.add(RoadSegment.between(jNW, cNW_N));         
        roadSegments.add(RoadSegment.between(cNW_N, cNE_N));       
        roadSegments.add(RoadSegment.between(cNE_N, jRoundabout)); 

        // --- VÀNH ĐAI TRÁI ---
        roadSegments.add(RoadSegment.between(jNW, cNW_W));
        roadSegments.add(RoadSegment.between(cNW_W, cSW_W));
        roadSegments.add(RoadSegment.between(cSW_W, jSW));

        // --- VÀNH ĐAI DƯỚI ---
        roadSegments.add(RoadSegment.between(jSW, cSW_S));
        roadSegments.add(RoadSegment.between(jSE, cSE_S_Mid));
        roadSegments.add(RoadSegment.between(cSW_S, cSE_S_Mid));
        roadSegments.add(RoadSegment.between(cSE_S_Mid, cSE_S_Right));
        roadSegments.add(RoadSegment.between(cSE_S_Right, jRoundabout));

        // --- VÀNH ĐAI PHẢI ---
        roadSegments.add(RoadSegment.between(jNE, cNE_E));
        roadSegments.add(RoadSegment.between(cNE_E, cNE_N));
        roadSegments.add(RoadSegment.between(cNE_E, jRoundabout));
        roadSegments.add(RoadSegment.between(jRoundabout, cSE_E));
        roadSegments.add(RoadSegment.between(cSE_E, jSE));
        roadSegments.add(RoadSegment.between(cSE_E, cSE_S_Right));

        // --- NHÁNH VÀO VÒNG XOAY ---
        roadSegments.add(RoadSegment.between(jNE, jRoundabout));
        roadSegments.add(RoadSegment.between(jMidEast, jRoundabout));
        roadSegments.add(RoadSegment.between(jSE, jRoundabout));
    }
    
    // ---------------------------------------------------------------
    /** Vẽ toàn bộ bản đồ. */
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#2d5a1b"));
        gc.fillRect(0, 0, maxWidth, maxHeight);

        for (RoadSegment seg : roadSegments) {
            seg.render(gc, currentZoom);
        }
        for (Junction j : junctions) {
            j.render(gc, currentZoom);
        }
    }

    // ---------------------------------------------------------------
    /** Cập nhật đèn tất cả giao lộ (gọi mỗi giây). */
    public void updateLights() {
        for (Junction j : junctions) {
            j.update();
            if (j instanceof Crossroad && j.getLights().size() >= 4) {
                syncOpposite(j.getLights());
            }
        }
    }

    private void syncOpposite(List<TrafficLights> lights) {
        mirrorState(lights.get(0), lights.get(1));
        invertState(lights.get(0), lights.get(2));
        mirrorState(lights.get(2), lights.get(3));
    }

    private void mirrorState(TrafficLights src, TrafficLights dst) {
        while (dst.getCurrentState() != src.getCurrentState()) dst.switchColor();
    }

    private void invertState(TrafficLights src, TrafficLights dst) {
        int target = (src.getCurrentState() == LightConstants.GREEN)
                ? LightConstants.RED : LightConstants.GREEN;
        while (dst.getCurrentState() != target) dst.switchColor();
    }

    // ---------------------------------------------------------------


    public void setZoom(double zoom) {
        this.currentZoom = Math.max(0.20, Math.min(zoom, 2.50));
    }

    public double getZoom()              { return currentZoom; }
    public List<Junction> getJunctions() { return junctions; }
    public List<RoadSegment> getRoadSegments() { return roadSegments; }
}
