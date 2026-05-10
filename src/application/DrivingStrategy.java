// Đổi tên file thành DrivingStrategy.java
package application;

import java.util.List;

public interface DrivingStrategy {
    void updateBehavior(Vehicles myCar, CityMap cityMap, List<Vehicles> allVehicles);
}