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

    public CityMap() {
        initMap();
    }

    // ---------------------------------------------------------------
    private void initMap() {
        // ================= 1. KHỞI TẠO CÁC NÚT GIAO CHÍNH =================
        
        // 4 Ngã tư cốt lõi tạo khung thành phố
        Crossroad jNW = new Crossroad(1000, 1000); // Tây Bắc
        Crossroad jNE = new Crossroad(2500, 1000); // Đông Bắc
        Crossroad jSW = new Crossroad(1000, 2500); // Tây Nam
        Crossroad jSE = new Crossroad(2500, 2500); // Đông Nam

        // Ngã ba phụ nằm giữa Đông Bắc và Đông Nam
        ThreeWay jMidEast = new ThreeWay(2500, 1750, 270); 

        // Ngã 6 (Vòng xoay tâm điểm phía Đông)
        SixWay jRoundabout = new SixWay(3500, 1750, 0); 

        // ================= 2. KHỞI TẠO CÁC NÚT PHỤ TẠO VÀNH ĐAI =================
        
        // Vành đai trên (Top)
        Crossroad cNW_N = new Crossroad(1000, 300);
        Crossroad cNE_N = new Crossroad(3500, 300);
        
        // Vành đai trái (Left)
        Crossroad cNW_W = new Crossroad(300, 1000);
        Crossroad cSW_W = new Crossroad(300, 2500);
        
        // Vành đai dưới (Bottom)
        Crossroad cSW_S = new Crossroad(1000, 3200);
        Crossroad cSE_S_Mid = new Crossroad(2500, 3200);
        Crossroad cSE_S_Right = new Crossroad(3800, 3200);
        
        // ✅ FIX: Thêm nút đóng vòng phía phải để LOẠI BỎ ĐƯỜNG CỤT
        Crossroad cNE_E = new Crossroad(4200, 1000); // Nút phía Đông trên
        Crossroad cSE_E = new Crossroad(4200, 2500); // Nút phía Đông dưới

        junctions.addAll(List.of(
            jNW, jNE, jSW, jSE, jMidEast, jRoundabout, 
            cNW_N, cNE_N, cNW_W, cSW_W, cSW_S, cSE_S_Mid, cSE_S_Right,
            cNE_E, cSE_E
        ));

        // ================= 3. NỐI ĐƯỜNG (ROAD SEGMENTS) =================

        // --- LÕI TRUNG TÂM (Khung chữ thập) ---
        roadSegments.add(RoadSegment.between(jNW, jNE));      // NW ↔ NE (ngang trên)
        roadSegments.add(RoadSegment.between(jSW, jSE));      // SW ↔ SE (ngang dưới)
        roadSegments.add(RoadSegment.between(jNW, jSW));      // NW ↔ SW (dọc trái)
        roadSegments.add(RoadSegment.between(jNE, jMidEast)); // NE ↔ Mid
        roadSegments.add(RoadSegment.between(jMidEast, jSE)); // Mid ↔ SE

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

        // --- ✅ FIX: VÀNH ĐAI PHẢI (Đóng vòng lặp, loại bỏ đường cụt) ---
        roadSegments.add(RoadSegment.between(jNE, cNE_E));         // NE → Đông trên
        roadSegments.add(RoadSegment.between(cNE_E, cNE_N));       // Đóng góc trên-phải
        roadSegments.add(RoadSegment.between(cNE_E, jRoundabout)); // Nối vào vòng xuyến
        roadSegments.add(RoadSegment.between(jRoundabout, cSE_E)); // Vòng xuyến → Đông dưới
        roadSegments.add(RoadSegment.between(cSE_E, jSE));         // Đông dưới → SE
        roadSegments.add(RoadSegment.between(cSE_E, cSE_S_Right)); // Đóng góc dưới-phải

        // --- CÁC NHÁNH VÀO VÒNG XOAY ---
        roadSegments.add(RoadSegment.between(jNE, jRoundabout));
        roadSegments.add(RoadSegment.between(jMidEast, jRoundabout));
        roadSegments.add(RoadSegment.between(jSE, jRoundabout));
        
        // ✅ Tất cả các đường đều được kết nối thành vòng lặp kín
        // ✅ Không còn đường cụt
        
    }
    
    // ---------------------------------------------------------------
    /**
     * Vẽ toàn bộ bản đồ.
     * Thứ tự: nền → đường nối → giao lộ (đè lên nhau đúng lớp).
     */
    public void render(GraphicsContext gc) {
        // 1. Nền cỏ (phủ toàn canvas)
        gc.setFill(Color.web("#2d5a1b"));
        gc.fillRect(0, 0, 5000, 4000);

        // 2. Đường nối (vẽ trước)
        for (RoadSegment seg : roadSegments) {
            seg.render(gc, currentZoom);
        }

        // 3. Giao lộ (vẽ đè lên)
        for (Junction j : junctions) {
            j.render(gc, currentZoom);
        }
    }

    // ---------------------------------------------------------------
    /** Cập nhật đèn tất cả giao lộ (gọi mỗi giây). */
    public void updateLights() {
        for (Junction j : junctions) {
            j.update();
            if (j instanceof Crossroad) {
                syncOpposite(j.getLights());
            }
        }
    }

    /**
     * Đồng bộ cặp đèn đối diện ở ngã tư:
     *   Trục Bắc-Nam (đèn 0 và 1) cùng pha.
     *   Trục Đông-Tây (đèn 2 và 3) cùng pha.
     *   Hai trục ngược pha nhau.
     */
    private void syncOpposite(List<TrafficLights> lights) {
        if (lights.size() < 4) return;
        // Đèn 1 follow đèn 0
        mirrorState(lights.get(0), lights.get(1));
        // Đèn 2 và 3 ngược pha với đèn 0
        invertState(lights.get(0), lights.get(2));
        mirrorState(lights.get(2), lights.get(3));
    }

    private void mirrorState(TrafficLights src, TrafficLights dst) {
        while (dst.getCurrentState() != src.getCurrentState()) dst.switchColor();
    }

    private void invertState(TrafficLights src, TrafficLights dst) {
        // Ngược pha: nếu src=GREEN thì dst=RED, src=RED thì dst=GREEN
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
}
