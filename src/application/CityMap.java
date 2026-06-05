// File: CityMap.java
package application;

import java.util.ArrayList;
import java.util.List;

public class CityMap {

    public static class Facility {
        public String name;
        public double x, y;
        public Junction from;
        public Junction to;
        public Facility(String name, double x, double y, Junction from, Junction to) {
            this.name = name; this.x = x; this.y = y; this.from = from; this.to = to;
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
        // 🔥 ĐÃ FIX: 10 ĐIỂM XUẤT PHÁT CHUẨN XÁC VÀ CÁCH NGÃ TƯ 1 ĐOẠN NGẮN
        // =====================================================================
        // 1. Khu Vui Chơi (jNE -> jNW)
        facilities.add(new Facility("Khu Vui Chơi", 1400, 1000, jNE, jNW));
        // 2. Khu Dân Cư 1 (jSE -> jSW)
        facilities.add(new Facility("Khu Dân Cư 1", 1400, 2500, jSE, jSW));
        // 3. Bệnh Viện (cNE_E -> jNE)
        facilities.add(new Facility("Bệnh Viện", 2900, 1000, cNE_E, jNE));
        // 4. Sở Cảnh Sát (cSE_S -> jSE)
        facilities.add(new Facility("Sở Cảnh Sát", 2700, 2900, cSE_S, jSE));
        // 5. Khu Công Nghiệp (cSE_E -> jRoundabout)
        facilities.add(new Facility("Khu Công Nghiệp", 3800, 2200, cSE_E, jRoundabout));
        
        facilities.add(new Facility("Sở Cứu Hỏa", 300, 1400, cSW_W, cNW_W));  // Mũi tên 6        
        facilities.add(new Facility("Khu Dân Cư 2", 300, 2100, cNW_W, cSW_W));  // Mũi tên 7
        facilities.add(new Facility("Khu Dân Cư 3", 1500, 300, cNE_N, cNW_N));  // Mũi tên 8
        facilities.add(new Facility("Khu Dân Cư 4", 1000, 3100, cSW_S, jSW));   // Mũi tên 9
        facilities.add(new Facility("Khu Dân Cư 5", 2500, 3500, cSW_S, cSE_S)); // Mũi tên 10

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
            if (Math.sqrt(Math.pow(x - j.getX(), 2) + Math.pow(y - j.getY(), 2)) < safeJuncDist) return false; 
        }
        for (RoadSegment seg : roadSegments) {
            double x1 = seg.getStartX(); double y1 = seg.getStartY();
            double x2 = seg.getEndX();   double y2 = seg.getEndY();
            double l2 = Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2);
            if (l2 == 0) continue;
            double t = Math.max(0, Math.min(1, ((x - x1) * (x2 - x1) + (y - y1) * (y2 - y1)) / l2));
            double projX = x1 + t * (x2 - x1); double projY = y1 + t * (y2 - y1);
            if (Math.sqrt(Math.pow(x - projX, 2) + Math.pow(y - projY, 2)) < safeRoadDist) return false; 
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