// File: EmergencyDriver.java
package application;

import java.util.List;

// Xe ưu tiên có "não" riêng, hung hăng hơn, lách liên tục và không dừng đèn đỏ
public class EmergencyDriver extends NormalDriver {
    @Override
    public void updateBehavior(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        // Tái sử dụng logic ôm cua, nhưng ép xe luôn cố gắng lách qua và duy trì tốc độ cao
        super.updateBehavior(v, cityMap, allVehicles);
        v.setSpeed(4.0); // Ép tốc độ cao
    }
    // Ở đây bạn có thể Override lại hàm checkTrafficRules để bỏ qua đèn đỏ
}