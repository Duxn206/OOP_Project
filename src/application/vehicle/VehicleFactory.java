package application.vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import application.map.CityMap;

/**
 * VehicleFactory: Nhà máy sản xuất xe tự động.
 * Chịu trách nhiệm spawn (sinh) xe theo thời gian và gán các thuộc tính ban đầu.
 */
public class VehicleFactory {
    private static final Random rand = new Random();
    private static long lastSpawnTime = 0;
    // Khoảng cách thời gian giữa mỗi lần sinh xe (tính bằng nanosecond)
    private static final long SPAWN_INTERVAL = 2_000_000_000L; 
    
    // Kiểm tra xem đã đến lúc sinh xe mới chưa
    public static void spawnVehicleIfTime(long now, List<Vehicles> vehicles, CityMap cityMap) {
        if (now - lastSpawnTime >= SPAWN_INTERVAL) {
            // Giới hạn số lượng xe trên map để tránh quá tải (25 xe)
            if (vehicles.size() < 25 && cityMap.getRoadSegments() != null) {
                Vehicles newVehicle = spawnAtFacility(cityMap, vehicles);
                if (newVehicle != null) vehicles.add(newVehicle);
            }
            lastSpawnTime = now;
        }
    }

    public static Vehicles createRandomVehicle(CityMap cityMap, List<Vehicles> existingVehicles) {
        return spawnAtFacility(cityMap, existingVehicles);
    }

    /**
     * Logic chọn tòa nhà và đặt xe lên đường:
     * 1. Chọn loại xe dựa trên cấu hình.
     * 2. Tìm tòa nhà (Facility) tương ứng với loại xe đó (ví dụ: Xe cứu hỏa từ sở cứu hỏa).
     * 3. Tính toán toạ độ xuất phát (startX, startY) sao cho xe nằm gọn trong làn đường.
     */
    private static Vehicles spawnAtFacility(CityMap map, List<Vehicles> existingVehicles) {
        VehicleConfig[] allConfigs = VehicleConfig.values();
        VehicleConfig chosenConfig = allConfigs[rand.nextInt(allConfigs.length)];

        // Lọc các tòa nhà phù hợp với loại xe được chọn
        List<CityMap.Facility> validFacilities = new ArrayList<>();
        if (map.getFacilities() != null) {
            for (CityMap.Facility f : map.getFacilities()) {
                if (chosenConfig == VehicleConfig.POLICE && f.type == CityMap.FacilityType.POLICE) {
                    validFacilities.add(f);
                } 
                else if (chosenConfig == VehicleConfig.AMBULANCE && f.type == CityMap.FacilityType.HOSPITAL) {
                    validFacilities.add(f);
                } 
                else if (chosenConfig == VehicleConfig.FIRE_TRUCK && f.type == CityMap.FacilityType.FIRE_DEPT) {
                    validFacilities.add(f);
                } 
                else if (!chosenConfig.isEmergency) {
                    // Xe dân sự spawn từ các khu vực dân cư, công nghiệp, công viên
                    if (f.type == CityMap.FacilityType.RESIDENTIAL || f.type == CityMap.FacilityType.INDUSTRY || f.type == CityMap.FacilityType.PARK) {
                        validFacilities.add(f);
                    }
                }
            }
        }
        if (validFacilities.isEmpty()) return null;
        
        CityMap.Facility startPOI = validFacilities.get(rand.nextInt(validFacilities.size()));

        // Tính toán hướng (Vector) từ tòa nhà ra đường chính
        double dx = startPOI.iX - startPOI.bX;
        double dy = startPOI.iY - startPOI.bY;
        double length = Math.hypot(dx, dy);
        if (length < 1.0) return null;
        
        double ux = dx / length; double uy = dy / length; // Đơn vị hướng
        double nx = -uy; double ny = ux; // Đơn vị vuông góc (dùng để căn làn)

        // 🔥 TOÁN HỌC CĂN LÀN:
        // Làn 2 là làn giữa, tính offset so với tim đường để xe không đè vạch
        int chosenLane = 2;
        double laneWidth = startPOI.from.getRoadWidth() / 6.0; 
        double laneOffset = (chosenLane - 0.5) * laneWidth; 
        
        // forwardOffset: Khoảng cách tịnh tiến từ tâm tòa nhà ra ngoài làn đường
        double forwardOffset = 40; 
        double startX = startPOI.bX + ux * forwardOffset + nx * laneOffset; 
        double startY = startPOI.bY + uy * forwardOffset + ny * laneOffset;

        // Tránh spawn xe đè lên nhau (kiểm tra khoảng cách với các xe đã có)
        for (Vehicles v : existingVehicles) {
            if (Math.hypot(v.x - startX, v.y - startY) < 80) return null; 
        }
        
        double angle = Math.toDegrees(Math.atan2(dy, dx));
        Vehicles v;
        
        // Khởi tạo xe với bộ não (Strategy) tương ứng
        if (chosenConfig.isEmergency) {
            // Xe ưu tiên luôn mang bộ não PriorityDriver (lách, ưu tiên, tốc độ cao)
            if (chosenConfig == VehicleConfig.POLICE) {
                v = new PoliceCar(startX, startY, new PriorityDriver());
            } else if (chosenConfig == VehicleConfig.AMBULANCE) {
                v = new Ambulance(startX, startY, new PriorityDriver());
            } else {
                v = new FireTruck(startX, startY, new PriorityDriver());
            }
        } else {
            // Xe dân sự có xác suất ngẫu nhiên giữa Normal hoặc Aggressive
            DrivingStrategy strategy = rand.nextBoolean() ? new NormalDriver() : new AggressiveDriver();
            if (chosenConfig == VehicleConfig.BUS) {
                v = new Bus(startX, startY, strategy);
            } else if (chosenConfig == VehicleConfig.MOTORBIKE) {
                v = new MotorBike(startX, startY, strategy);
            } else {
                v = new Car(startX, startY, strategy);
            }
        }

        // Thiết lập các thuộc tính định hướng cho xe mới sinh
        v.setAngle(angle);
        v.setStartJunction(startPOI.from); 
        v.setTargetJunction(startPOI.to);  
        
        v.currentLane = chosenLane; // Mặc định tất cả đều vào Làn 2
        v.isEmerging = true;        // Đánh dấu xe đang trong trạng thái nhập làn
        v.targetFacility = startPOI;
        
        return v;
    }
}