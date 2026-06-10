// Đổi tên file thành DrivingStrategy.java
package application.vehicle;

import java.util.List;

import application.map.CityMap;

public interface DrivingStrategy {
    void updateBehavior(Vehicles myCar, CityMap cityMap, List<Vehicles> allVehicles);
    String getModeName(); // 🔥 Thêm dòng này
}