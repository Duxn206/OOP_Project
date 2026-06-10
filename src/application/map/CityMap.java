// File: CityMap.java
package application.map;

import java.util.ArrayList;
import java.util.List;

public class CityMap {

	// 🔥 1. Định nghĩa Enum quản lý phân loại tòa nhà
    public enum FacilityType {POLICE, HOSPITAL, FIRE_DEPT, RESIDENTIAL, INDUSTRY, PARK}

    // 🔥 2. Cập nhật class Facility
    public static class Facility {
        public String name;
        public FacilityType type; // Biến phân loại chuẩn
        public double bX, bY; 
        public double iX, iY; 
        public Junction from, to; 

        // Constructor mới bắt buộc phải truyền FacilityType
        public Facility(String name, FacilityType type, double bX, double bY, Junction from, Junction to) {
            this.name = name; 
            this.type = type; // Gán loại tòa nhà
            this.bX = bX; this.bY = bY; this.from = from; this.to = to;
            
            // Toán học Vector giữ nguyên
            double dx = to.getX() - from.getX();
            double dy = to.getY() - from.getY();
            double lenSq = dx*dx + dy*dy;
            double t = ((bX - from.getX()) * dx + (bY - from.getY()) * dy) / lenSq;
            this.iX = from.getX() + t * dx;
            this.iY = from.getY() + t * dy;
        }
    }
    
    private final List<Junction>     junctions    = new ArrayList<>();
    private final List<RoadSegment>  roadSegments = new ArrayList<>();
    private final List<Decoration>   decorations  = new ArrayList<>();
    private final List<Facility>     facilities   = new ArrayList<>(); 

    private long lastLightUpdateTime = 0;

    public CityMap() {
        initMap();
    }

    private void initMap() {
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
        facilities.add(new Facility("Sở Cứu Hỏa", FacilityType.FIRE_DEPT, 500, 1300, cSW_W, cNW_W));       // 1: Lên
        facilities.add(new Facility("Khu Dân Cư 2", FacilityType.RESIDENTIAL, 100, 2200, cNW_W, cSW_W));   // 2: Xuống

        // Đảo chiều (Đi từ Phải sang Trái) để nhà nằm ở lề phải
        facilities.add(new Facility("Khu Dân Cư 3", FacilityType.RESIDENTIAL, 1500, 100, cNE_N, cNW_N));   // 3: Trái
        facilities.add(new Facility("Khu Vui Chơi", FacilityType.PARK, 1500, 750, jNE, jNW));              // 4: Trái
        facilities.add(new Facility("Khu Dân Cư 1", FacilityType.RESIDENTIAL, 1500, 2250, jSE, jSW));      // 5: Trái

        // Đảo chiều (Đi từ Dưới lên Trên) để nhà nằm ở lề phải
        facilities.add(new Facility("Khu Dân Cư 4", FacilityType.RESIDENTIAL, 1300, 3000, cSW_S, jSW));    // 6: Lên
        facilities.add(new Facility("Khu Dân Cư 5", FacilityType.RESIDENTIAL, 2000, 3800, cSW_S, cSE_S));  // 7: Phải
        facilities.add(new Facility("Sở Cảnh Sát", FacilityType.POLICE, 3100, 3200, cSE_S, jSE));          // 8: Chéo lên

        // Đảo chiều (Đi từ Dưới lên Trên)
        facilities.add(new Facility("Khu Công Nghiệp", FacilityType.INDUSTRY, 4000, 1950, cSE_E, jRoundabout)); // 9: Chéo lên trái
        
        // Đã dời Bệnh viện về X=2800 (Sau cầu vượt, gần đèn giao thông jNE)
        facilities.add(new Facility("Bệnh Viện", FacilityType.HOSPITAL, 2800, 650, cNE_E, jNE));           // 10: Trái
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

        for (Junction j : junctions) {
            if (!(j instanceof Corner)) { 
                decorations.add(new Decoration(j.getX(), j.getY(), "RoundaboutAsset"));
            }
        }
        for (RoadSegment seg : roadSegments) {
            double x1 = seg.getStartX(); double y1 = seg.getStartY();
            double x2 = seg.getEndX();   double y2 = seg.getEndY();

            double len = Math.hypot(x2 - x1, y2 - y1);
            if (len < 100) continue; 
            double ux = (x2 - x1) / len; double uy = (y2 - y1) / len;
            double nx = -uy; double ny = ux;
            
            double sidewalkOffset = (seg.getWidth() / 2.0) + 40; 
            for (double d = 80; d < len - 80; d += 120) {
                double cx = x1 + ux * d; double cy = y1 + uy * d;
                double tX1 = cx + nx * sidewalkOffset; double tY1 = cy + ny * sidewalkOffset;
                double tX2 = cx - nx * sidewalkOffset; double tY2 = cy - ny * sidewalkOffset;

                if (isSafeLocation(tX1, tY1, 80, 120)) decorations.add(new Decoration(tX1, tY1, "Tree"));
                if (isSafeLocation(tX2, tY2, 80, 120)) decorations.add(new Decoration(tX2, tY2, "Tree"));
            }
        }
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
    
    private void buildZone(int startX, int endX, int startY, int endY, int step) {
        for (int bx = startX; bx <= endX; bx += step) {
            for (int by = startY; by <= endY; by += step) {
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

    private boolean isSafeLocation(double x, double y, double safeRoadDist, double safeJuncDist) {
        for (Junction j : junctions) {
            if (Math.hypot(x - j.getX(), y - j.getY()) < safeJuncDist) return false; 
        }
        for (RoadSegment seg : roadSegments) {
            double x1 = seg.getStartX(); double y1 = seg.getStartY();
            double x2 = seg.getEndX();   double y2 = seg.getEndY();
            double l2 = Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2);
            if (l2 == 0) continue;
            double t = Math.max(0, Math.min(1, ((x - x1) * (x2 - x1) + (y - y1) * (y2 - y1)) / l2));
            double projX = x1 + t * (x2 - x1); double projY = y1 + t * (y2 - y1);
            if (Math.hypot(x - projX, y - projY) < safeRoadDist) return false; 
        }
        
        // Càn quét: Quanh khu vực đường ngõ không được phép xây nhà
        for (Facility f : facilities) {
            if (Math.hypot(x - f.bX, y - f.bY) < 160) return false; // Dọn khoảng trống to trước cổng nhà
            
            double l2 = Math.pow(f.iX - f.bX, 2) + Math.pow(f.iY - f.bY, 2);
            if (l2 > 0) {
                double t = Math.max(0, Math.min(1, ((x - f.bX) * (f.iX - f.bX) + (y - f.bY) * (f.iY - f.bY)) / l2));
                double projX = f.bX + t * (f.iX - f.bX);
                double projY = f.bY + t * (f.iY - f.bY);
                if (Math.hypot(x - projX, y - projY) < 120) return false; // Không đè lên ngõ
            }
        }
        return true; 
    }
    
    public void updateLights(long now) {
        if (now - lastLightUpdateTime >= 1_000_000_000L) {
            for (Junction j : junctions) j.updateLights(); 
            lastLightUpdateTime = now;
        }
    }

    public List<Junction> getJunctions() { return junctions; }
    public List<RoadSegment> getRoadSegments() { return roadSegments; }
    public List<Decoration> getDecorations() { return decorations; }
    public List<Facility> getFacilities() { return facilities; } 
}