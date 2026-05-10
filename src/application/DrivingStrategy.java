<<<<<<< HEAD
// Đổi tên file thành DrivingStrategy.java
package application;

import java.util.List;

public interface DrivingStrategy {
    void updateBehavior(Vehicles myCar, CityMap cityMap, List<Vehicles> allVehicles);
=======
package application;

public interface DrivingStrategy {
    void compute(Vehicles v);
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
}