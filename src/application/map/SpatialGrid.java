package application.map;

import application.vehicle.Vehicles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lớp SpatialGrid: Thuật toán phân vùng không gian.
 * Chia bản đồ thành các ô vuông (Grid) để tối ưu hóa việc tìm kiếm xe xung quanh,
 * giúp thuật toán Radar giảm tải từ O(N^2) xuống mức cực kỳ nhẹ.
 */
public class SpatialGrid {
    private final int cellSize;
    // Map lưu trữ danh sách các xe có trong mỗi ô (Key là tọa độ ô: "x,y")
    private final Map<String, List<Vehicles>> grid = new HashMap<>();

    public SpatialGrid(int cellSize) {
        this.cellSize = cellSize;
    }

    /**
     * Dọn dẹp lưới cũ và xếp lại toàn bộ xe vào các ô tương ứng.
     * Hàm này được gọi 1 lần mỗi khung hình (frame) trước khi các xe bắt đầu quét radar.
     */
    public void clearAndPopulate(List<Vehicles> allVehicles) {
        // Xóa sạch danh sách xe của từng ô, không chỉ xóa entry Map
        for (List<Vehicles> cellVehicles : grid.values()) {
            cellVehicles.clear(); 
        }
        grid.clear(); 

        for (Vehicles v : allVehicles) {
            String cellId = getCellKey(v.x, v.y);
            grid.computeIfAbsent(cellId, k -> new ArrayList<>()).add(v);
        }
    }

    /**
     * Lấy danh sách TẤT CẢ các xe nằm trong ô hiện tại và 8 ô xung quanh (3x3).
     */
    public List<Vehicles> getNearbyVehicles(double x, double y) {
        List<Vehicles> nearby = new ArrayList<>();
        int cellX = (int) (x / cellSize);
        int cellY = (int) (y / cellSize);

        // Quét 9 ô (ô chứa xe và 8 ô hàng xóm)
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                String targetCell = (cellX + i) + "," + (cellY + j);
                List<Vehicles> cellVehicles = grid.get(targetCell);
                if (cellVehicles != null) {
                    nearby.addAll(cellVehicles);
                }
            }
        }
        return nearby;
    }

    // Hàm phụ trợ: Đổi tọa độ thực (x, y) thành ID của ô lưới
    private String getCellKey(double x, double y) {
        return (int)(x / cellSize) + "," + (int)(y / cellSize);
    }
}