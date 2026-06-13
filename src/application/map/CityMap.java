package application.map;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp CityMap đóng vai trò là Model chính trong hệ thống.
 * Chứa đựng toàn bộ cấu trúc hạ tầng: Nút giao (Junctions), Đường (RoadSegments), 
 * các công trình (Facilities) và vật thể trang trí (Decorations).
 */
public class CityMap {

    // Định nghĩa loại hình cơ sở hạ tầng để AI có thể phân biệt (ví dụ: cứu hỏa cần đường nhanh)
    public enum FacilityType {POLICE, HOSPITAL, FIRE_DEPT, RESIDENTIAL, INDUSTRY, PARK}

    /**
     * Đại diện cho một tòa nhà hoặc cơ sở trong thành phố.
     * Tự động tính toán điểm tiếp cận (iX, iY) gần nhất trên đường để xe rẽ vào.
     */
    public static class Facility {
        public String name;
        public FacilityType type; 
        public double bX, bY; // Tọa độ thực tế của tòa nhà
        public double iX, iY; // Tọa độ giao điểm trên đường chính
        public Junction from, to; // Đoạn đường cung cấp lối vào tòa nhà

        public Facility(String name, FacilityType type, double bX, double bY, Junction from, Junction to) {
            this.name = name; 
            this.type = type; 
            this.bX = bX; this.bY = bY; this.from = from; this.to = to;
            
            // Sử dụng hình chiếu Vector để tìm điểm iX, iY gần nhất trên đường thẳng nối from - to
            double dx = to.getX() - from.getX();
            double dy = to.getY() - from.getY();
            double lenSq = dx*dx + dy*dy;
            double t = ((bX - from.getX()) * dx + (bY - from.getY()) * dy) / lenSq;
            this.iX = from.getX() + t * dx;
            this.iY = from.getY() + t * dy;
        }
    }
    
    // Lưu trữ các danh sách thực thể trong bản đồ
    private final List<Junction>     junctions    = new ArrayList<>();
    private final List<RoadSegment>  roadSegments = new ArrayList<>();
    private final List<Decoration>   decorations  = new ArrayList<>();
    private final List<Facility>     facilities   = new ArrayList<>(); 

    // Dùng để kiểm soát nhịp đèn giao thông (tránh cập nhật đèn quá nhanh gây giật lag)
    private long lastLightUpdateTime = 0;

    public CityMap() {
        initMap();
    }

    /**
     * Hàm thiết lập toàn bộ bản đồ.
     * Bao gồm: Tạo nút giao, nối đường, đặt nhà cửa và trang trí cây xanh.
     */
    private void initMap() {
        // 1. KHỞI TẠO HẠ TẦNG (Nodes & Junctions)
        Crossroad jNW = addNode(new Crossroad(1000, 1000)); 
        Crossroad jSW = addNode(new Crossroad(1000, 2500)); 
        Junction jNE  = addJunction(2500, 1000, new double[]{0, 37, 90, 180});
        Junction jSE  = addJunction(2500, 2500, new double[]{0, 63, 180, 270, 323});
        Junction jMidEast = addJunction(2500, 1750, new double[]{0, 90, 270});
        
        // Vòng xuyến: Nút giao đặc biệt với bán kính lớn
        Junction jRoundabout = buildStandardRoundabout(3500, 1750, new double[]{47, 143, 180, 217, 270, 313}, 100);

        Corner cNW_W = addNode(new Corner(300, 1000, 0, 90));   
        Corner cSW_W = addNode(new Corner(300, 2500, 0, 270));
        Corner cNW_N = addNode(new Corner(1000, 300, 0, 90));
        Junction cNE_N = addJunction(3500, 300, new double[]{45, 90, 180});
        Junction cNE_E = addJunction(4200, 1000, new double[]{133, 180, 225}); 
        Junction cSE_E = addJunction(4200, 2500, new double[]{140, 180, 227}); 
        Corner cSW_S = addNode(new Corner(1000, 3500, 0, 270));
        Junction cSE_S = addJunction(3000, 3500, new double[]{180, 243, 320});

        // 2. KHỞI TẠO CÔNG TRÌNH (Tòa nhà)
        addLegacyBuilding("Sở Cứu Hỏa", FacilityType.FIRE_DEPT, 500, 1300, cSW_W, cNW_W);
        addLegacyBuilding("Khu Dân Cư 2", FacilityType.RESIDENTIAL, 100, 2200, cNW_W, cSW_W);
        addLegacyBuilding("Khu Dân Cư 3", FacilityType.RESIDENTIAL, 1500, 100, cNE_N, cNW_N);
        addLegacyBuilding("Khu Vui Chơi", FacilityType.PARK, 1500, 750, jNE, jNW);
        addLegacyBuilding("Khu Dân Cư 1", FacilityType.RESIDENTIAL, 1500, 2250, jSE, jSW);
        addLegacyBuilding("Khu Dân Cư 4", FacilityType.RESIDENTIAL, 1300, 3000, cSW_S, jSW);
        addLegacyBuilding("Khu Dân Cư 5", FacilityType.RESIDENTIAL, 2000, 3800, cSW_S, cSE_S);
        addLegacyBuilding("Sở Cảnh Sát", FacilityType.POLICE, 3100, 3200, cSE_S, jSE);
        addLegacyBuilding("Khu Công Nghiệp", FacilityType.INDUSTRY, 4000, 1950, cSE_E, jRoundabout);
        addLegacyBuilding("Bệnh Viện", FacilityType.HOSPITAL, 2800, 650, cNE_E, jNE);

        // 3. NỐI ĐƯỜNG (Road Connections)
        connectRoad(jNW, jNE, 120, 6, RoadSegment.class);      
        connectRoad(jSW, jSE, 120, 6, RoadSegment.class);      
        connectRoad(jNW, jSW, 120, 6, RoadSegment.class);      
        connectRoad(jNE, jMidEast, 120, 6, RoadSegment.class); 
        connectRoad(jMidEast, jSE, 120, 6, RoadSegment.class); 
        connectRoad(jNW, cNW_N, 120, 6, RoadSegment.class);          
        connectRoad(cNW_N, cNE_N, 120, 6, RoadSegment.class);        
        connectRoad(cNE_N, jRoundabout, 120, 6, RoadSegment.class); 
        connectRoad(jNW, cNW_W, 120, 6, RoadSegment.class);
        connectRoad(cNW_W, cSW_W, 120, 6, RoadSegment.class);
        connectRoad(cSW_W, jSW, 120, 6, RoadSegment.class);
        connectRoad(jSW, cSW_S, 120, 6, RoadSegment.class);
        connectRoad(cSW_S, cSE_S, 120, 6, RoadSegment.class);        
        connectRoad(cSE_S, jSE, 120, 6, RoadSegment.class);          
        connectRoad(jRoundabout, cSE_E, 120, 6, RoadSegment.class); 
        connectRoad(cSE_E, jSE, 120, 6, RoadSegment.class);          
        connectRoad(cSE_E, cSE_S, 120, 6, RoadSegment.class);        
        connectRoad(jNE, jRoundabout, 120, 6, RoadSegment.class);
        connectRoad(jMidEast, jRoundabout, 120, 6, RoadSegment.class);
        connectRoad(jSE, jRoundabout, 120, 6, RoadSegment.class);
        connectRoad(cNE_E, cNE_N, 120, 6, RoadSegment.class);
        
        // Đường nối từ jNE (Y=1000) đến cNE_E (Y=1000). Nên vùng cầu nằm quanh Y=1000.
        // Cấp khoảng đệm từ Y=900 đến Y=1100 để bao phủ toàn bộ bề ngang làn đường.
        buildOverpass(jNE, cNE_E, 120, 6, 2900, 3900, 900, 1100);

        // 4. TỰ ĐỘNG ĐẶT CÂY XANH DỌC ĐƯỜNG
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
        
        // Tạo các khối khu dân cư (Zone Building)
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
    
    /**
     * Thuật toán kiểm tra vị trí (x,y) có an toàn để xây dựng (tránh đè lên đường/nút giao).
     */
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
        // Kiểm tra khoảng cách với Junction
        for (Junction j : junctions) {
            if (Math.hypot(x - j.getX(), y - j.getY()) < safeJuncDist) return false; 
        }
        // Kiểm tra khoảng cách với RoadSegment
        for (RoadSegment seg : roadSegments) {
            double x1 = seg.getStartX(); double y1 = seg.getStartY();
            double x2 = seg.getEndX();   double y2 = seg.getEndY();
            double l2 = Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2);
            if (l2 == 0) continue;
            double t = Math.max(0, Math.min(1, ((x - x1) * (x2 - x1) + (y - y1) * (y2 - y1)) / l2));
            double projX = x1 + t * (x2 - x1); double projY = y1 + t * (y2 - y1);
            if (Math.hypot(x - projX, y - projY) < safeRoadDist) return false; 
        }
        
        // Kiểm tra khoảng cách với ngõ (Access Alleys)
        for (Facility f : facilities) {
            if (Math.hypot(x - f.bX, y - f.bY) < 160) return false; 
            
            double l2 = Math.pow(f.iX - f.bX, 2) + Math.pow(f.iY - f.bY, 2);
            if (l2 > 0) {
                double t = Math.max(0, Math.min(1, ((x - f.bX) * (f.iX - f.bX) + (y - f.bY) * (f.iY - f.bY)) / l2));
                double projX = f.bX + t * (f.iX - f.bX);
                double projY = f.bY + t * (f.iY - f.bY);
                if (Math.hypot(x - projX, y - projY) < 120) return false; 
            }
        }
        return true; 
    }
    
    // Cập nhật đèn giao thông theo thời gian thực (tránh update quá nhanh gây lag)
    public void updateLights(long now) {
        if (now - lastLightUpdateTime >= 1_000_000_000L) {
            for (Junction j : junctions) j.updateLights(); 
            lastLightUpdateTime = now;
        }
    }

    public void addFacilityExact(String name, FacilityType type, double bX, double bY, Junction from, Junction to) {
        facilities.add(new Facility(name, type, bX, bY, from, to));
    }
    
    // --- CÁC HÀM GETTER CƠ BẢN ---
    public List<Junction> getJunctions() { return junctions; }
    public List<RoadSegment> getRoadSegments() { return roadSegments; }
    public List<Decoration> getDecorations() { return decorations; }
    public List<Facility> getFacilities() { return facilities; } 

    // =====================================================================
    // CÁC HÀM HỖ TRỢ XÂY DỰNG BẢN ĐỒ (MAP BUILDERS)
    // =====================================================================

    // Đăng ký nút giao vào danh sách hệ thống
    public <T extends Junction> T addNode(T junction) {
        junctions.add(junction);
        return junction;
    }

    // Tạo nhanh một nút giao đa hướng
    public Junction addJunction(double x, double y, double[] angles) {
        return addNode(new CustomJunction(x, y, 120, angles));
    }

    // Tạo vòng xuyến với bán kính tuỳ chỉnh
    public Junction buildStandardRoundabout(double x, double y, double[] angles, double radius) {
        CustomJunction j = new CustomJunction(x, y, 120, angles);
        j.setForcedRoundabout(true); 
        j.setJunctionRadius(radius);
        return addNode(j);
    }

    // Nối đường và tự động đăng ký liên kết nhánh cho nút giao
    public void connectRoad(Junction j1, Junction j2, double width, int lanes, Class<? extends RoadSegment> type) {
        if (j1 == null || j2 == null) return;
        try {
            RoadSegment road = type.getConstructor(Junction.class, Junction.class, double.class, int.class)
                                   .newInstance(j1, j2, width, lanes);
            roadSegments.add(road);
            j1.registerArm(j2); 
            j2.registerArm(j1);
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Hàm tạo nhà CŨ (giữ tương thích map)
    public void addLegacyBuilding(String name, FacilityType type, double bX, double bY, Junction from, Junction to) {
        facilities.add(new Facility(name, type, bX, bY, from, to));
    }

    // Hàm tạo nhà MỚI (tự sinh ngõ ra đường chính)
    public void addBuildingWithAccess(String name, FacilityType type, Junction mainRoadJunction, double alleyLength) {
        double houseX = mainRoadJunction.getX() + alleyLength;
        double houseY = mainRoadJunction.getY() + alleyLength;
        Junction houseJ = addNode(new CustomJunction(houseX, houseY, 60, new double[]{0, 180}));
        connectRoad(mainRoadJunction, houseJ, 60, 2, RoadSegment.class);
        facilities.add(new Facility(name, type, houseX, houseY, houseJ, mainRoadJunction));
    }

    // Hàm xây cầu vượt nhận thêm minY và maxY để hỗ trợ xoay mọi hướng
    public void buildOverpass(Junction j1, Junction j2, double width, int lanes, double minX, double maxX, double minY, double maxY) {
        if (j1 == null || j2 == null) return;
        BridgeSegment bridge = new BridgeSegment(j1, j2, width, lanes, minX, maxX, minY, maxY);
        roadSegments.add(bridge);
        j1.registerArm(j2);
        j2.registerArm(j1);
    }
}