// File: VehicleFactory.java
package application;

import java.util.List;
import java.util.Random;

public class VehicleFactory {
    private static final Random rand = new Random();
    
    private static long lastSpawnTime = 0;
    private static final long SPAWN_INTERVAL = 2_500_000_000L; // Rút ngắn còn 0.8s để thành phố đông đúc hơn
    
    public static void spawnVehicleIfTime(long now, List<Vehicles> vehicles, CityMap cityMap) {
        if (now - lastSpawnTime >= SPAWN_INTERVAL) {
            
            // Lấy danh sách đường
            List<RoadSegment> roads = cityMap.getRoadSegments();
            
            // Đảm bảo có đường mới spawn, và tối đa 40 xe để không giật
            if (vehicles.size() <= 40 && roads != null && !roads.isEmpty()) {
                Vehicles newVehicle = spawnOnRoad(roads, vehicles);
                if (newVehicle != null) {
                    vehicles.add(newVehicle);
                }
            }
            lastSpawnTime = now;
        }
    }
    /**
     * Hàm dùng cho nút bấm UI. Sinh ngẫu nhiên 1 xe lập tức.
     * Cần truyền thêm danh sách vehicles hiện tại để quét va chạm (tránh đẻ đè lên nhau).
     */
    public static Vehicles createRandomVehicle(CityMap cityMap, List<Vehicles> existingVehicles) {
        List<RoadSegment> roads = cityMap.getRoadSegments();
        
        if (roads != null && !roads.isEmpty()) {
            // Tái sử dụng lại đúng thuật toán sinh xe ngẫu nhiên bạn đã viết
            return spawnOnRoad(roads, existingVehicles);
        }
        return null;
    }

    /**
     * Thuật toán thả xe chính xác lên mặt nhựa đường
     */
    private static Vehicles spawnOnRoad(List<RoadSegment> roads, List<Vehicles> existingVehicles) {
        // 1. Chọn bừa 1 con đường trong thành phố
        RoadSegment seg = roads.get(rand.nextInt(roads.size()));

        // 2. Chọn chiều đi: A -> B hoặc B -> A
        boolean dir = rand.nextBoolean(); 
        Junction start = dir ? seg.getStartJunction() : seg.getEndJunction();
        Junction end = dir ? seg.getEndJunction() : seg.getStartJunction();

        // 3. Tính Vector hướng đi
        double dx = end.getX() - start.getX();
        double dy = end.getY() - start.getY();
        double length = Math.hypot(dx, dy);

        // Nếu đường quá ngắn thì thôi không thả xe
        if (length < 150) return null;

        // Vector chỉ phương (Unit Vector)
        double ux = dx / length; 
        double uy = dy / length; 

        // 4. Chọn 1 điểm NGẪU NHIÊN trên đường (cách 2 đầu ngã tư ít nhất 100px để không kẹt)
        double trim = 100; 
        if (length <= 2 * trim) return null; 

        double spawnDist = trim + rand.nextDouble() * (length - 2 * trim);

        // Tọa độ chiếu trên TIM ĐƯỜNG
        double baseX = start.getX() + ux * spawnDist;
        double baseY = start.getY() + uy * spawnDist;

        // 5. Tính Vector pháp tuyến (Vuông góc) để đẩy xe sang LÀN BÊN PHẢI
        // Trong hệ tọa độ màn hình (Y hướng xuống), vector (-uy, ux) chỉ về bên phải
        double nx = -uy; 
        double ny = ux;
        double laneOffset = seg.getWidth() / 4.0; // Đẩy ra 1/4 đường là vào giữa làn phải

        double startX = baseX + nx * laneOffset;
        double startY = baseY + ny * laneOffset;

        // 6. CHỐNG VA CHẠM: Quét xem chỗ này có xe nào đang đứng không
        for (Vehicles v : existingVehicles) {
            if (Math.hypot(v.x - startX, v.y - startY) < 70) {
                return null; // Chỗ này có xe rồi, hủy spawn để tránh đè nhau!
            }
        }
        
        // 7. Hoàn tất tạo xe
        double angle = Math.toDegrees(Math.atan2(dy, dx));
        int type = rand.nextInt(7);
        Vehicles v;
        
        if (type == 0) {
            v = new Car(startX, startY, new NormalDriver());
        } else if (type == 1) {
            v = new Ambulance(startX, startY, new PriorityDriver()); 
            v.isEmergency = true; 
        } else if (type == 2) {
            v = new Car(startX, startY, new AggressiveDriver());
        } else if (type == 3) {
            v = new Bus(startX, startY, new NormalDriver());
        } else if (type == 4) {
            // Xe máy đi bình thường (Kích thước nhỏ sẽ do class MotorBike định nghĩa)
            v = new MotorBike(startX, startY, new NormalDriver()); 
        } else if (type == 5) {
            // Xe cứu hỏa (Xe ưu tiên)
            v = new FireTruck(startX, startY, new PriorityDriver());
            v.isEmergency = true;
        } else {
            // Xe cảnh sát (Xe ưu tiên)
            v = new PoliceCar(startX, startY, new PriorityDriver());
            v.isEmergency = true;
        }

        v.setAngle(angle);
        v.setStartJunction(start); 
        v.setTargetJunction(end);  

        return v;
    }
}
