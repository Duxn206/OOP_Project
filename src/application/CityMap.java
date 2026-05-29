// File: CityMap.java
package application;

import java.util.ArrayList;
import java.util.List;

public class CityMap {

    private final List<Junction>     junctions    = new ArrayList<>();
    private final List<RoadSegment>  roadSegments = new ArrayList<>();
    private final List<Decoration>   decorations  = new ArrayList<>();

    private long lastLightUpdateTime = 0;

    public CityMap() {
        initMap();
    }

    private void initMap() {
        // =====================================================================
        // 1. KHỞI TẠO CÁC NÚT GIAO CHÍNH & PHỤ
        // =====================================================================
        Crossroad jNW = new Crossroad(1000, 1000); 
        Crossroad jSW = new Crossroad(1000, 2500); 
        
        CustomJunction jNE = new CustomJunction(2500, 1000, 120, new double[]{0, 37, 90, 180});
        CustomJunction jSE = new CustomJunction(2500, 2500, 120, new double[]{0, 63, 180, 270, 323});
        CustomJunction jMidEast = new CustomJunction(2500, 1750, 120, new double[]{0, 90, 270});
        
        CustomJunction jRoundabout = new CustomJunction(3500, 1750, 120, new double[]{47, 143, 180, 217, 270, 313});
        jRoundabout.setJunctionRadius(100); 

        Corner cNW_W = new Corner(300, 1000, 0, 90);   
        Corner cSW_W = new Corner(300, 2500, 0, 270);
        Corner cNW_N = new Corner(1000, 300, 0, 90);
        CustomJunction cNE_N = new CustomJunction(3500, 300, 120, new double[]{45, 90, 180});
        CustomJunction cNE_E = new CustomJunction(4200, 1000, 120, new double[]{133, 180, 225}); 
        CustomJunction cSE_E = new CustomJunction(4200, 2500, 120, new double[]{140, 180, 227}); 
        Corner cSW_S = new Corner(1000, 3500, 0, 270);
        CustomJunction cSE_S = new CustomJunction(3000, 3500, 120, new double[]{180, 243, 320});

        junctions.addAll(List.of(
            jNW, jNE, jSW, jSE, jMidEast, jRoundabout, 
            cNW_N, cNE_N, cNW_W, cSW_W, cNE_E, cSE_E, cSW_S, cSE_S
        ));

        // =====================================================================
        // 2. NỐI ĐƯỜNG LIÊN KẾT
        // =====================================================================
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
        roadSegments.add(RoadSegment.between(cSW_S, cSE_S));       
        roadSegments.add(RoadSegment.between(cSE_S, jSE));         
        roadSegments.add(RoadSegment.between(jNE, cNE_E));         
        roadSegments.add(RoadSegment.between(cNE_E, cNE_N));       
        roadSegments.add(RoadSegment.between(cNE_E, jRoundabout)); 
        roadSegments.add(RoadSegment.between(jRoundabout, cSE_E)); 
        roadSegments.add(RoadSegment.between(cSE_E, jSE));         
        roadSegments.add(RoadSegment.between(cSE_E, cSE_S));       
        roadSegments.add(RoadSegment.between(jNE, jRoundabout));
        roadSegments.add(RoadSegment.between(jMidEast, jRoundabout));
        roadSegments.add(RoadSegment.between(jSE, jRoundabout));

        // =====================================================================
        // 3. RẢI VẬT TRANG TRÍ (ĐÃ THÊM BỘ LỌC CHỐNG ĐÈ ĐƯỜNG)
        // =====================================================================
        
        // 3.1. Đặt biển bùng binh
        for (Junction j : junctions) {
            if (!(j instanceof Corner)) { 
                decorations.add(new Decoration(j.getX(), j.getY(), "RoundaboutAsset"));
            }
        }

        // 3.2. Trồng cây 2 bên đường (Tránh mọc đè vào ngã tư)
        for (RoadSegment seg : roadSegments) {
            double x1 = seg.getStartX(); double y1 = seg.getStartY();
            double x2 = seg.getEndX();   double y2 = seg.getEndY();

            double len = Math.hypot(x2 - x1, y2 - y1);
            if (len < 100) continue; 

            double ux = (x2 - x1) / len;
            double uy = (y2 - y1) / len;
            double nx = -uy;
            double ny = ux;
            
            double sidewalkOffset = (seg.getWidth() / 2.0) + 40; 

            for (double d = 80; d < len - 80; d += 120) {
                double cx = x1 + ux * d;
                double cy = y1 + uy * d;
                
                double tX1 = cx + nx * sidewalkOffset;
                double tY1 = cy + ny * sidewalkOffset;
                double tX2 = cx - nx * sidewalkOffset;
                double tY2 = cy - ny * sidewalkOffset;

                // Chỉ cắm cây nếu tọa độ đó an toàn (cách tâm đường 80px, cách ngã tư 120px)
                if (isSafeLocation(tX1, tY1, 80, 120)) {
                    decorations.add(new Decoration(tX1, tY1, "Tree"));
                }
                if (isSafeLocation(tX2, tY2, 80, 120)) {
                    decorations.add(new Decoration(tX2, tY2, "Tree"));
                }
            }
        }

        // 3.3. Quy hoạch nhà cửa (Tránh mọc đè vào đường chéo)
        buildZone(1300, 2200, 1300, 2200, 250); 
        buildZone(1300, 2200, 500, 750, 250);   
        buildZone(1300, 2200, 2750, 3250, 250); 
        buildZone(2800, 3200, 500, 750, 250);   
        buildZone(2800, 3200, 2750, 3250, 250); 
        buildZone(550, 750, 1300, 2300, 250);   
        buildZone(50, 150, 1100, 2400, 200);    
        buildZone(1200, 3300, 50, 150, 250);    
        buildZone(1200, 2800, 3750, 3850, 250); 
        buildZone(4500, 4800, 1100, 2400, 250);
    }
    
    // =====================================================================
    // 4. CÁC HÀM TIỆN ÍCH QUY HOẠCH & XỬ LÝ VA CHẠM
    // =====================================================================
    
    private void buildZone(int startX, int endX, int startY, int endY, int step) {
        for (int bx = startX; bx <= endX; bx += step) {
            for (int by = startY; by <= endY; by += step) {
                // Kiểm tra khoảng cách an toàn: Cách trục đường 110px, cách ngã tư 150px
                if (isSafeLocation(bx, by, 110, 150)) {
                    int rand = (int) (Math.random() * 3);
                    String bType = "Building1";
                    if (rand == 1) bType = "Building2";
                    if (rand == 2) bType = "Building3";
                    
                    decorations.add(new Decoration(bx, by, bType));
                }
            }
        }
    }

    /**
     * Thuật toán kiểm tra tọa độ an toàn: Đảm bảo điểm (x,y) không đè lên đường hay ngã tư.
     */
    private boolean isSafeLocation(double x, double y, double safeRoadDist, double safeJuncDist) {
        // 1. Quét va chạm với các ngã tư (Junctions)
        for (Junction j : junctions) {
            double dx = x - j.getX();
            double dy = y - j.getY();
            if (Math.sqrt(dx * dx + dy * dy) < safeJuncDist) {
                return false; 
            }
        }

        // 2. Quét va chạm với các đoạn đường (RoadSegments) bằng chiếu vector
        for (RoadSegment seg : roadSegments) {
            double x1 = seg.getStartX(); double y1 = seg.getStartY();
            double x2 = seg.getEndX();   double y2 = seg.getEndY();

            double l2 = Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2);
            if (l2 == 0) continue;

            // Tính điểm hình chiếu của vật thể lên trục đường
            double t = Math.max(0, Math.min(1, ((x - x1) * (x2 - x1) + (y - y1) * (y2 - y1)) / l2));
            double projX = x1 + t * (x2 - x1);
            double projY = y1 + t * (y2 - y1);

            // Tính khoảng cách từ vật thể đến trục đường
            double distanceToRoadAxis = Math.sqrt(Math.pow(x - projX, 2) + Math.pow(y - projY, 2));
            
            if (distanceToRoadAxis < safeRoadDist) {
                return false; 
            }
        }
        return true; 
    }
    
    // =====================================================================
    // 5. HỆ THỐNG ĐÈN GIAO THÔNG (GIỮ NGUYÊN BẢN)
    // =====================================================================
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
        while (dst.getCurrentState() != src.getCurrentState()) {
            dst.switchColor();
        }
    }

    private void invertState(TrafficLights src, TrafficLights dst) {
        int target = (src.getCurrentState() == LightConstants.GREEN)
                ? LightConstants.RED : LightConstants.GREEN;
        while (dst.getCurrentState() != target) {
            dst.switchColor();
        }
    }

    // =====================================================================
    // 6. GETTERS
    // =====================================================================
    public List<Junction> getJunctions() { return junctions; }
    public List<RoadSegment> getRoadSegments() { return roadSegments; }
    public List<Decoration> getDecorations() { return decorations; }
}