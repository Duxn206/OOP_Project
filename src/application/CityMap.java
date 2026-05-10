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
        
        Crossroad cNE_E = new Crossroad(4200, 1000); 
        Crossroad cSE_E = new Crossroad(4200, 2500); 

        junctions.addAll(List.of(
            jNW, jNE, jSW, jSE, jMidEast, jRoundabout, 
            cNW_N, cNE_N, cNW_W, cSW_W, cSW_S, cSE_S_Mid, cSE_S_Right,
            cNE_E, cSE_E
        ));

        // ================= 3. NỐI ĐƯỜNG (ROAD SEGMENTS) =================
        roadSegments.add(RoadSegment.between(jNW, jNE));      
        roadSegments.add(RoadSegment.between(jSW, jSE));      
        roadSegments.add(RoadSegment.between(jNW, jSW));      
        roadSegments.add(RoadSegment.between(jNE, jMidEast)); 
        roadSegments.add(RoadSegment.between(jMidEast, jSE)); 

        roadSegments.add(RoadSegment.between(jNW, cNW_N));         
        roadSegments.add(RoadSegment.between(cNW_N, cNE_N));       
        roadSegments.add(RoadSegment.between(cNE_N, jRoundabout)); 

        roadSegments.add(RoadSegment.between(jNW, cNW_W));
        roadSegments.add(RoadSegment.between(cNW_W, cSW_W));
        roadSegments.add(RoadSegment.between(cSW_W, jSW));

        roadSegments.add(RoadSegment.between(jSW, cSW_S));
        roadSegments.add(RoadSegment.between(jSE, cSE_S_Mid));
        roadSegments.add(RoadSegment.between(cSW_S, cSE_S_Mid));
        roadSegments.add(RoadSegment.between(cSE_S_Mid, cSE_S_Right));
        roadSegments.add(RoadSegment.between(cSE_S_Right, jRoundabout));

        roadSegments.add(RoadSegment.between(jNE, cNE_E));         
        roadSegments.add(RoadSegment.between(cNE_E, cNE_N));       
        roadSegments.add(RoadSegment.between(cNE_E, jRoundabout)); 
        roadSegments.add(RoadSegment.between(jRoundabout, cSE_E)); 
        roadSegments.add(RoadSegment.between(cSE_E, jSE));         
        roadSegments.add(RoadSegment.between(cSE_E, cSE_S_Right)); 

        roadSegments.add(RoadSegment.between(jNE, jRoundabout));
        roadSegments.add(RoadSegment.between(jMidEast, jRoundabout));
        roadSegments.add(RoadSegment.between(jSE, jRoundabout));
    }
    
    // ---------------------------------------------------------------
    /** Cập nhật đèn tất cả giao lộ (gọi mỗi giây từ Controller). */
    public void updateLights(long now) {
        // Chỉ cập nhật khi đã trôi qua 1 giây (1 tỷ nanoseconds)
        if (now - lastLightUpdateTime >= 1_000_000_000L) {
            for (Junction j : junctions) {
                // Nhờ Junction tự cập nhật các đèn của nó
                j.updateLights(); 
                
                // Đồng bộ pha đèn nếu là ngã tư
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

    // ---------------------------------------------------------------
    // GETTERS CHUẨN: Dành cho View đọc dữ liệu để vẽ
    public List<Junction> getJunctions() { return junctions; }
    public List<RoadSegment> getRoadSegments() { return roadSegments; }
}