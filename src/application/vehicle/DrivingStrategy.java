package application.vehicle;

import application.map.CityMap;
import application.map.SpatialGrid;


public interface DrivingStrategy {

    /**
     * Phương thức chính để cập nhật hành vi của xe trong mỗi vòng lặp game.
     * * @param myCar        Đối tượng xe đang thực hiện hành vi.
     * @param cityMap      Bản đồ thành phố (cung cấp dữ liệu về đường, đèn, tòa nhà).
     * @param allVehicles  Danh sách tất cả các xe khác (dùng để tính toán va chạm, khoảng cách).
     */
    void updateBehavior(Vehicles myCar, CityMap cityMap, SpatialGrid grid);

    /**
     * Trả về tên của chiến thuật lái xe đang sử dụng.
     * Dùng để hiển thị trạng thái lên giao diện người dùng (UI).
     * * @return Chuỗi định danh chế độ lái (ví dụ: "NORMAL", "AGGRESSIVE").
     */
    String getModeName();
}