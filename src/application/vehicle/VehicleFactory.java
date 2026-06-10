// File: VehicleFactory.java
package application.vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import application.map.CityMap;

public class VehicleFactory {
    private static final Random rand = new Random();
    private static long lastSpawnTime = 0;
    private static final long SPAWN_INTERVAL = 2_000_000_000L; 
    
    public static void spawnVehicleIfTime(long now, List<Vehicles> vehicles, CityMap cityMap) {
        if (now - lastSpawnTime >= SPAWN_INTERVAL) {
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

    private static Vehicles spawnAtFacility(CityMap map, List<Vehicles> existingVehicles) {
        String[] vehicleTypes = {"Car", "Bus", "MotorBike", "PoliceCar", "Ambulance", "FireTruck", "Car"};
        String chosenType = vehicleTypes[rand.nextInt(vehicleTypes.length)];

        // 1. Lọc điểm xuất phát theo đúng loại xe
        List<CityMap.Facility> validFacilities = new ArrayList<>();
        if (map.getFacilities() != null) {
        	for (CityMap.Facility f : map.getFacilities()) {
                // 🔥 ĐÃ FIX: Dùng Enum thay vì soi tên String!
                if (chosenType.equals("PoliceCar")) {
                    if (f.type == CityMap.FacilityType.POLICE) validFacilities.add(f);
                }
                else if (chosenType.equals("Ambulance")) {
                    if (f.type == CityMap.FacilityType.HOSPITAL) validFacilities.add(f);
                }
                else if (chosenType.equals("FireTruck")) {
                    if (f.type == CityMap.FacilityType.FIRE_DEPT) validFacilities.add(f);
                }
                else {
                    // Xe dân sự đẻ ra ở khu Dân cư, Công nghiệp, Công viên
                    if (f.type == CityMap.FacilityType.RESIDENTIAL || f.type == CityMap.FacilityType.INDUSTRY || f.type == CityMap.FacilityType.PARK) {
                        validFacilities.add(f);
                    }
                }
            }
        }
        if (validFacilities.isEmpty()) return null;
        
        CityMap.Facility startPOI = validFacilities.get(rand.nextInt(validFacilities.size()));

        // 2. Tính Vector đường nhánh chui ra từ nhà
        double dx = startPOI.iX - startPOI.bX;
        double dy = startPOI.iY - startPOI.bY;
        double length = Math.hypot(dx, dy);
        if (length < 1.0) return null;
        
        double ux = dx / length; double uy = dy / length;
        double nx = -uy; double ny = ux;

        // 🔥 ĐÃ FIX: Đẩy xe tiến lên phía trước 25px để khỏi bị kẹt vào tường nhà
        double laneOffset = 30; // Đẩy sang làn phải
        double startX = startPOI.bX + ux * 25 + nx * laneOffset; 
        double startY = startPOI.bY + uy * 25 + ny * laneOffset;

        // Quét chống kẹt xe ở cổng
        for (Vehicles v : existingVehicles) {
            if (Math.hypot(v.x - startX, v.y - startY) < 80) return null; 
        }
        
        // Hướng xe quay thẳng ra phía đường chính
        double angle = Math.toDegrees(Math.atan2(dy, dx));
        Vehicles v;
        
        if (chosenType.equals("PoliceCar")) {
            v = new PoliceCar(startX, startY, new PriorityDriver()); v.isEmergency = true;
        } else if (chosenType.equals("Ambulance")) {
            v = new Ambulance(startX, startY, new PriorityDriver()); v.isEmergency = true;
        } else if (chosenType.equals("FireTruck")) {
            v = new FireTruck(startX, startY, new PriorityDriver()); v.isEmergency = true;
        } else if (chosenType.equals("Bus")) {
            v = new Bus(startX, startY, new NormalDriver());
        } else if (chosenType.equals("MotorBike")) {
            v = new MotorBike(startX, startY, new NormalDriver());
        } else {
            v = new Car(startX, startY, rand.nextBoolean() ? new NormalDriver() : new AggressiveDriver());
        }

        v.setAngle(angle);
        v.setStartJunction(startPOI.from); 
        v.setTargetJunction(startPOI.to);  
        
        // 🔥 BẬT CỜ BÁO HIỆU XE ĐANG TỪ TRONG CỔNG CHUI RA
        v.isEmerging = true;
        v.targetFacility = startPOI;
        
        return v;
    }
}