package application.vehicle;

import application.map.CityMap;
import application.map.SpatialGrid;

// Xe ưu tiên có "não" riêng, hung hăng hơn, lách liên tục và không dừng đèn đỏ
public class EmergencyDriver extends NormalDriver {
    @Override
    public void updateBehavior(Vehicles v, CityMap cityMap, SpatialGrid grid) { // Đã sửa tham số
        // Tái sử dụng logic ôm cua, nhưng ép xe luôn cố gắng lách qua và duy trì tốc độ cao
        super.updateBehavior(v, cityMap, grid);
        v.setSpeed(4.0); // Ép tốc độ cao
    }
}