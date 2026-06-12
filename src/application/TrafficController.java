package application;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;

import application.map.CityMap;
import application.map.FullCountdownStrategy;
import application.map.Junction;
import application.map.LightDisplayStrategy;
import application.map.NoCountdownStrategy;
import application.map.TenSecondsStrategy;
import application.map.TrafficLights;
import application.vehicle.VehicleFactory;
import application.vehicle.Vehicles;
import application.view.BasicRenderEngine;
import application.view.RenderEngine;

/**
 * Controller trong mô hình MVC: Đóng vai trò là "Bộ não trung tâm".
 * Quản lý vòng đời xe, điều khiển bản đồ, đèn giao thông và kết nối với Engine hiển thị.
 */
public class TrafficController {
    private CityMap cityMap;             // Dữ liệu mô hình (Model) về giao thông
    private List<Vehicles> vehicles;     // Danh sách các xe đang lưu thông
    private RenderEngine renderer;       // Interface vẽ (View)
    private Vehicles selectedVehicle;    // Xe đang được người dùng highlight
    private application.map.SpatialGrid grid = new application.map.SpatialGrid(200);

    /**
     * Constructor 1: Khởi tạo với GraphicsContext.
     * Tự tạo mặc định BasicRenderEngine để đảm bảo chương trình luôn có view.
     */
    public TrafficController(GraphicsContext gc) {
        this.renderer = new BasicRenderEngine(gc); 
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
    }

    /**
     * Constructor 2: Nhận trực tiếp đối tượng RenderEngine.
     * Linh hoạt cho phép chuyển đổi giữa các loại Engine (Basic vs Advanced) từ bên ngoài.
     */
    public TrafficController(RenderEngine renderer) {
        this.renderer = renderer;
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
    }

    /**
     * Yêu cầu Factory khởi tạo xe mới và đưa vào hệ thống.
     * Kiểm tra tính hợp lệ của vị trí trước khi thêm vào danh sách xe quản lý.
     */
    public void spawnRandomVehicle() {
        Vehicles newVehicle = VehicleFactory.createRandomVehicle(cityMap, vehicles); 
        
        if (newVehicle != null) {
            this.vehicles.add(newVehicle);
        } else {
        }
    }

    /**
     * Khởi động vòng lặp game (Game Loop) bằng AnimationTimer.
     * Tốc độ chạy mặc định khớp với tốc độ làm tươi màn hình (thường là 60fps).
     */
    public void startSimulation() {
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                // 1. Cập nhật nhịp đèn giao thông theo thời gian hiện tại
                cityMap.updateLights(now);

                // 2. Yêu cầu Factory kiểm tra xem đã đến lúc đẻ xe tự động chưa
                VehicleFactory.spawnVehicleIfTime(now, vehicles, cityMap);

                // 3. Xử lý logic di chuyển và dọn dẹp các xe đã đến đích
                updateLogic();

                // 4. Gọi Engine vẽ toàn bộ bản đồ và xe lên Canvas
                renderer.renderAll(cityMap, vehicles, selectedVehicle);
            }
        }.start();
    }

    /**
     * Hàm nội bộ xử lý logic cập nhật:
     * - Dọn dẹp xe ra khỏi bộ nhớ (dùng removeIf).
     * - Kích hoạt bộ não (DriverBrain) của từng xe.
     * - Cập nhật tọa độ di chuyển.
     */
    private void updateLogic() {
        // Dọn dẹp (Cleanup): Loại bỏ các xe đã xong nhiệm vụ hoặc đi ra ngoài map
    	vehicles.removeIf(v -> {
            boolean remove = v.isFinished || v.isOutOfBounds();
            if (remove) {
                v.stopAllSounds(); 
                System.out.println("REMOVE: " + v.getDisplayName());
            }
            return remove;
        });

        //  Nạp toàn bộ xe vào lưới TRƯỚC khi xử lý logic AI
        grid.clearAndPopulate(vehicles);

        // Cập nhật hành vi: Truyền grid vào thay vì vehicles
        for (Vehicles v : vehicles) {
            v.updateBehavior(cityMap, grid); // Đổi vehicles thành grid
            v.move();
        }
    }

    /**
     * Chọn xe: Cập nhật cờ chọn (selected) cho xe, đồng thời bỏ chọn các xe khác.
     */
    public void selectVehicleByObject(Vehicles v) {
        for (Vehicles vehicle : vehicles) {
            vehicle.setSelected(false);
        }
        selectedVehicle = v;
        if (v != null) {
            v.setSelected(true);
        }
    }

    /**
     * Thay đổi chiến thuật hiển thị thời gian của đèn giao thông (Strategy Pattern).
     * Áp dụng chiến lược mới cho toàn bộ đèn trên bản đồ.
     */
    public void changeLightDisplayMode(int mode) {
        LightDisplayStrategy newStrategy;
        
        if (mode == 0) {
            newStrategy = new FullCountdownStrategy(); // Hiển thị số đầy đủ
        } else if (mode == 1) {
            newStrategy = new NoCountdownStrategy();   // Ẩn số
        } else {
            newStrategy = new TenSecondsStrategy();    // Chỉ đếm khi dưới 10s
        }

        // Cập nhật chiến lược hiển thị cho tất cả đèn tại các giao lộ
        for (Junction j : cityMap.getJunctions()) {
            if (j.getLights() != null) {
                for (TrafficLights light : j.getLights()) {
                    light.setDisplayStrategy(newStrategy);
                }
            }
        }
    }

    // --- CÁC HÀM GETTER / SETTER ĐỂ UI GIAO TIẾP VỚI CONTROLLER ---

    public CityMap getCityMap() { return cityMap; }
    public List<Vehicles> getVehicles() { return vehicles; }
    public Vehicles getSelectedVehicle() { return selectedVehicle; }

    /**
     * Tìm xe gần nhất tại tọa độ click chuột (bán kính quét 60px).
     * Hỗ trợ việc người dùng click chọn xe trên màn hình đồ họa.
     */
    public Vehicles getVehicleAt(double mouseX, double mouseY) {
        Vehicles closest = null;
        double minDistance = 60; 
        for (Vehicles v : vehicles) {
            double dist = Math.hypot(v.getX() - mouseX, v.getY() - mouseY);
            if (dist < minDistance) {
                minDistance = dist;
                closest = v;
            }
        }
        return closest;
    }

    /**
     * Đảo ngược chế độ lái xe (Normal <-> Aggressive) của xe được chọn.
     */
    public void toggleSelectedVehicleMode() {
        if (selectedVehicle != null) {
            selectedVehicle.toggleDrivingMode();
            System.out.println(selectedVehicle.getType() + " -> " + selectedVehicle.getDriverMode());
        }
    }

    /**
     * Thay đổi bộ render (cơ chế vẽ) khi đang chạy.
     * Giúp thay đổi giao diện từ 2D đơn giản sang Graphics 3D/Sprite mà không cần khởi động lại.
     */
    public void setRenderEngine(RenderEngine newRenderer) {
        this.renderer = newRenderer;
    }
}