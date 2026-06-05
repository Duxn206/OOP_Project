// File: VehicleFactory.java
package application;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class VehicleFactory {
    private static final Random rand = new Random();
    private static long lastSpawnTime = 0;
    private static final long SPAWN_INTERVAL = 1_500_000_000L; 
    
    public static void spawnVehicleIfTime(long now, List<Vehicles> vehicles, CityMap cityMap) {
        if (now - lastSpawnTime >= SPAWN_INTERVAL) {
            if (vehicles.size() < 15 && cityMap.getRoadSegments() != null) {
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

        // Lọc điểm xuất phát theo đúng loại
     // 1. Lọc điểm xuất phát theo đúng loại xe
        List<CityMap.Facility> validFacilities = new ArrayList<>();
        if (map.getFacilities() != null) {
            for (CityMap.Facility f : map.getFacilities()) {
                if (chosenType.equals("PoliceCar")) {
                    if (f.name.contains("Cảnh Sát")) validFacilities.add(f);
                } 
                else if (chosenType.equals("Ambulance")) {
                    if (f.name.contains("Bệnh")) validFacilities.add(f);
                } 
                // 🔥 THÊM LỌC ĐỘC QUYỀN CHO XE CỨU HỎA
                else if (chosenType.equals("FireTruck")) {
                    if (f.name.contains("Cứu Hỏa")) validFacilities.add(f);
                } 
                else {
                    // Xe dân sự (Car, Bus, Motor) không được chui ra từ 3 trụ sở ưu tiên
                    if (!f.name.contains("Cảnh Sát") && !f.name.contains("Bệnh") && !f.name.contains("Cứu Hỏa")) {
                        validFacilities.add(f);
                    }
                }
            }
        }
        if (validFacilities.isEmpty()) return null;
        
        CityMap.Facility startPOI = validFacilities.get(rand.nextInt(validFacilities.size()));

        RoadSegment spawnRoad = null;
        for (RoadSegment r : map.getRoadSegments()) {
            if ((r.getStartJunction() == startPOI.from && r.getEndJunction() == startPOI.to) ||
                (r.getStartJunction() == startPOI.to && r.getEndJunction() == startPOI.from)) {
                spawnRoad = r;
                break;
            }
        }
        if (spawnRoad == null) return null;

        double dx = startPOI.to.getX() - startPOI.from.getX();
        double dy = startPOI.to.getY() - startPOI.from.getY();
        double length = Math.hypot(dx, dy);
        if (length < 1.0) return null;
        
        double ux = dx / length; double uy = dy / length;
        double nx = -uy; double ny = ux;

        double laneOffset = spawnRoad.getWidth() / 4.0;
        double startX = startPOI.x + nx * laneOffset;
        double startY = startPOI.y + ny * laneOffset;

        for (Vehicles v : existingVehicles) {
            if (Math.hypot(v.x - startX, v.y - startY) < 80) return null; 
        }
        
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
        
        return v;
    }
}