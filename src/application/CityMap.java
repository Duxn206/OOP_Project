// File: CityMap.java
package application;

import java.util.ArrayList;
import java.util.List;

/**
 * Bản đồ thành phố với mạng lưới giao thông hoàn chỉnh.
 * Lớp này CHỈ chứa dữ liệu tọa độ và liên kết đường, không chứa code Vẽ.
 */
public class CityMap {

    private final List<Junction>     junctions    = new ArrayList<>();
    private final List<RoadSegment>  roadSegments = new ArrayList<>();
    
    // Biến quản lý thời gian cập nhật đèn
    private long lastLightUpdateTime = 0;

    public CityMap() {
        initMap();
    }

    private void initMap() {
        // ================= 1. KHỞI TẠO CÁC NÚT GIAO CHÍNH =================
        Crossroad jNW = new Crossroad(1000, 1000); 
        Crossroad jNE = new Crossroad(2500, 1000); 
        Crossroad jSW = new Crossroad(1000, 2500); 
        Crossroad jSE = new Crossroad(2500, 2500); 

        // Ngã 3 có nhánh trên (270), nhánh dưới (90), và nhánh ngang phải (0)
     // Ngã 3 nối vào bùng binh từ bên trái (Trên, Dưới, Phải)
        CustomJunction jMidEast = new CustomJunction(2500, 1750, 120, new double[]{270, 90, 0});
        Sixway jRoundabout = new Sixway(3500, 1750, 0); 

        // ================= 2. KHỞI TẠO CÁC NÚT PHỤ TẠO VÀNH ĐAI =================
        Corner cNW_N = new Corner(1000, 300, 0, 90);

        // KHOANH ĐỎ TRÊN CÙNG (3 nhánh: Trái 180, Dưới 90, Chéo phải 45)
        CustomJunction cNE_N = new CustomJunction(3500, 300, 120, new double[]{180, 90, 45});

        Corner cNW_W = new Corner(300, 1000, 0, 90);   
        
        // 2. Góc dưới - trái (cSW_W): Đường đi sang Phải (0) và đi Lên (270)
        // (Code cũ của bạn là 0, 90 nên nó bị bẻ cắm xuống đất)
        Corner cSW_W = new Corner(300, 2500, 0, 270);

        // KHOANH ĐỎ GIỮA (3 nhánh: Trái 180, Chéo lên 225, Chéo xuống bùng binh 133)
        CustomJunction cNE_E = new CustomJunction(4200, 1000, 120, new double[]{180, 225, 133}); 

        // KHOANH XANH (3 nhánh: Trái 180, Chéo lên bùng binh 227, Chéo xuống dưới 140)
        CustomJunction cSE_E = new CustomJunction(4200, 2500, 120, new double[]{180, 227, 140}); 

        Corner cSW_S = new Corner(1000, 3500, 270, 0);
        
        // KHOANH ĐỎ DƯỚI CÙNG (ĐẶC BIỆT CÓ 4 NHÁNH: Trái 180, Chéo ngã tư 243, Chéo bùng binh 286, Chéo xanh 320)
     // Sửa dòng cũ thành dòng này (Xóa góc 286 đi):
        CustomJunction cSE_S = new CustomJunction(3000, 3500, 120, new double[]{180, 243, 320});

        // Thêm tất cả vào danh sách (Không đổi)
        junctions.addAll(List.of(
            jNW, jNE, jSW, jSE, jMidEast, jRoundabout, 
            cNW_N, cNE_N, cNW_W, cSW_W, cNE_E, cSE_E, cSW_S, cSE_S));

        // ================= 3. NỐI ĐƯỜNG (ROAD SEGMENTS) =================
        roadSegments.add(RoadSegment.between(jNW, jNE));      
        roadSegments.add(RoadSegment.between(jSW, jSE));      
        roadSegments.add(RoadSegment.between(jNW, jSW));      
        roadSegments.add(RoadSegment.between(jNE, jMidEast)); 
        roadSegments.add(RoadSegment.between(jMidEast, jSE)); 

        // --- 3.2. VÀNH ĐAI BẮC (North Loop) ---
        roadSegments.add(RoadSegment.between(jNW, cNW_N));         
        roadSegments.add(RoadSegment.between(cNW_N, cNE_N));       
        roadSegments.add(RoadSegment.between(cNE_N, jRoundabout)); 

        // --- 3.3. VÀNH ĐAI TÂY (West Loop) ---
        roadSegments.add(RoadSegment.between(jNW, cNW_W));
        roadSegments.add(RoadSegment.between(cNW_W, cSW_W));
        roadSegments.add(RoadSegment.between(cSW_W, jSW));

        // --- 3.4. VÀNH ĐAI NAM (South Loop) ---
        roadSegments.add(RoadSegment.between(jSW, cSW_S));
        roadSegments.add(RoadSegment.between(cSW_S, cSE_S));       
        roadSegments.add(RoadSegment.between(cSE_S, jSE));         

        // --- 3.5. VÀNH ĐAI ĐÔNG (East Loop) ---
        roadSegments.add(RoadSegment.between(jNE, cNE_E));         
        roadSegments.add(RoadSegment.between(cNE_E, cNE_N));       
        roadSegments.add(RoadSegment.between(cNE_E, jRoundabout)); 
        roadSegments.add(RoadSegment.between(jRoundabout, cSE_E)); 
        roadSegments.add(RoadSegment.between(cSE_E, jSE));         
        roadSegments.add(RoadSegment.between(cSE_E, cSE_S));       

        // --- 3.6. CÁC TRỤC ĐÂM VÀO VÒNG XUYẾN (Inlets) ---
        roadSegments.add(RoadSegment.between(jNE, jRoundabout));
        roadSegments.add(RoadSegment.between(jMidEast, jRoundabout));
        roadSegments.add(RoadSegment.between(jSE, jRoundabout));
    }
    
    // ---------------------------------------------------------------
    /** Cập nhật đèn tất cả giao lộ (gọi mỗi giây từ Controller). */
    public void updateLights(long now) {
        if (now - lastLightUpdateTime >= 1_000_000_000L) {
            for (Junction j : junctions) {
                j.updateLights(); 
                if (j instanceof Crossroad) {
                    syncOpposite(j.getLights());
                }
            }
            lastLightUpdateTime = now;
        }
    }

    private void syncOpposite(List<TrafficLights> lights) {
        if (lights == null || lights.size() < 4) return;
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

    // GETTERS
    public List<Junction> getJunctions() { return junctions; }
    public List<RoadSegment> getRoadSegments() { return roadSegments; }
}