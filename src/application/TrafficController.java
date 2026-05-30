package application;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;

public class TrafficController {
    private CityMap cityMap;package application;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;

public class TrafficController {
    private CityMap cityMap;
    private List<Vehicles> vehicles;
    private RenderEngine renderer; // Interface xử lý đồ họa
    private Vehicles selectedVehicle;
    // Tọa độ tâm bản đồ dùng để tính toán giới hạn xóa xe
    private final double CENTER_X = 960;
    private final double CENTER_Y = 540;

    /**
     * Khởi tạo Controller.
     * Vẫn nhận GraphicsContext từ JavaFX (ví dụ từ Main), nhưng ngay lập tức
     * truyền nó cho BasicRenderEngine để đảm bảo tách biệt MVC.
     */
    public TrafficController(GraphicsContext gc) {
        this.renderer = new BasicRenderEngine(gc); 
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
    }

    /**
     * Có thể tạo thêm Constructor thứ 2 nếu sau này muốn truyền hẳn
     * RenderEngine từ ngoài vào (ví dụ khi muốn switch sang SpriteRenderEngine).
     */
    public TrafficController(RenderEngine renderer) {
        this.renderer = renderer;
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
    }
 // Thêm hàm này vào TrafficController.java
 // Thêm hàm này vào TrafficController.java
    public void spawnRandomVehicle() {
        // Truyền cả cityMap và danh sách vehicles hiện tại vào
        Vehicles newVehicle = VehicleFactory.createRandomVehicle(cityMap, vehicles); 
        
        // Thêm xe mới vào danh sách quản lý hiện tại
        if (newVehicle != null) {
            this.vehicles.add(newVehicle);
        } else {
            System.out.println("Không thể spawn xe lúc này (đường quá chật hoặc không hợp lệ).");
        }
    }

    /**
     * Vòng lặp chính của mô phỏng (Game Loop).
     */
    public void startSimulation() {
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                // 1. Cập nhật trạng thái bản đồ (ví dụ: đếm ngược đèn giao thông)
                cityMap.updateLights(now);

                // 2. Nhờ Factory kiểm tra thời gian và sinh xe tự động
                VehicleFactory.spawnVehicleIfTime(now, vehicles, cityMap);

                // 3. Cập nhật logic: Xóa xe cũ, di chuyển xe hiện tại
                updateLogic();

                // 4. Gọi Renderer để vẽ toàn bộ (Map + Xe) lên màn hình
                renderer.renderAll(cityMap, vehicles);
            }
        }.start();
    }

    /**
     * Hàm xử lý dọn dẹp bộ nhớ và kích hoạt hành vi của xe.
     */
    private void updateLogic() {

        vehicles.removeIf(v -> {

            boolean remove =
                    v.isFinished
                    || v.x < -100
                    || v.y < -100
                    || v.x > 5100
                    || v.y > 4100;

            if (remove) {
                System.out.println(
                        "REMOVE: "
                        + v.getDisplayName());
            }

            return remove;
        });

        for (Vehicles v : vehicles) {
            v.updateBehavior(cityMap, vehicles);
            v.move();
        }
    }
 // Thêm hàm này vào TrafficController
    public void changeLightDisplayMode(int mode) {
        // mode: 0 (Đếm Full), 1 (Không đếm), 2 (Chỉ đếm 10s)
        LightDisplayStrategy newStrategy;
        
        if (mode == 0) {
            newStrategy = new FullCountdownStrategy();
        } else if (mode == 1) {
            newStrategy = new NoCountdownStrategy();
        } else {
            newStrategy = new TenSecondsStrategy();
        }

        // Lặp qua tất cả ngã tư và áp dụng chiến thuật mới cho đèn
        for (Junction j : cityMap.getJunctions()) {
            if (j.getLights() != null) {
                for (TrafficLights light : j.getLights()) {
                    light.setDisplayStrategy(newStrategy);
                }
            }
        }
    }
    /**
     * Hàm phụ trợ tính khoảng cách từ xe đến tâm bản đồ.
     */
    private double calculateDistanceToCenter(Vehicles v) {
        return Math.sqrt(Math.pow(v.x - CENTER_X, 2) + Math.pow(v.y - CENTER_Y, 2));
    }

    // --- GETTERS & SETTERS --- //

    public CityMap getCityMap() {
        return cityMap;
    }

    public List<Vehicles> getVehicles() {
        return vehicles;
    }
    public Vehicles getSelectedVehicle() {
        return selectedVehicle;
    }
    public void selectVehicle(double mouseX, double mouseY) {

        selectedVehicle = null;

        for (Vehicles v : vehicles) {

            double dist = Math.hypot(
                    mouseX - v.getX(),
                    mouseY - v.getY());

            // vùng click quanh xe
            if (dist < 2000) {
                selectedVehicle = v;
                break;
            }
        }
    }
    public void toggleSelectedVehicleMode() {

        if (selectedVehicle != null) {

            selectedVehicle.toggleDrivingMode();

            System.out.println(
                selectedVehicle.getType()
                + " -> "
                + selectedVehicle.getDriverMode()
            );
        }
    }
    /**
     * Hàm này rất hữu ích cho yêu cầu "Hai chế độ hiển thị GUI" của bạn.
     * Bấm 1 nút trên giao diện, gọi hàm này truyền vào SpriteRenderEngine là đồ họa tự đổi.
     */
    public void setRenderEngine(RenderEngine newRenderer) {
        this.renderer = newRenderer;
    }
   
}
    private List<Vehicles> vehicles;
    private RenderEngine renderer; // Interface xử lý đồ họa
    
    // Tọa độ tâm bản đồ dùng để tính toán giới hạn xóa xe
    private final double CENTER_X = 960;
    private final double CENTER_Y = 540;

    /**
     * Khởi tạo Controller.
     * Vẫn nhận GraphicsContext từ JavaFX (ví dụ từ Main), nhưng ngay lập tức
     * truyền nó cho BasicRenderEngine để đảm bảo tách biệt MVC.
     */
    public TrafficController(GraphicsContext gc) {
        this.renderer = new BasicRenderEngine(gc); 
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
    }

    /**
     * Có thể tạo thêm Constructor thứ 2 nếu sau này muốn truyền hẳn
     * RenderEngine từ ngoài vào (ví dụ khi muốn switch sang SpriteRenderEngine).
     */
    public TrafficController(RenderEngine renderer) {
        this.renderer = renderer;
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
    }
 // Thêm hàm này vào TrafficController.java
 // Thêm hàm này vào TrafficController.java
    public void spawnRandomVehicle() {
        // Truyền cả cityMap và danh sách vehicles hiện tại vào
        Vehicles newVehicle = VehicleFactory.createRandomVehicle(cityMap, vehicles); 
        
        // Thêm xe mới vào danh sách quản lý hiện tại
        if (newVehicle != null) {
            this.vehicles.add(newVehicle);
        } else {
            System.out.println("Không thể spawn xe lúc này (đường quá chật hoặc không hợp lệ).");
        }
    }

    /**
     * Vòng lặp chính của mô phỏng (Game Loop).
     */
    public void startSimulation() {
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                // 1. Cập nhật trạng thái bản đồ (ví dụ: đếm ngược đèn giao thông)
                cityMap.updateLights(now);

                // 2. Nhờ Factory kiểm tra thời gian và sinh xe tự động
                VehicleFactory.spawnVehicleIfTime(now, vehicles, cityMap);

                // 3. Cập nhật logic: Xóa xe cũ, di chuyển xe hiện tại
                updateLogic();

                // 4. Gọi Renderer để vẽ toàn bộ (Map + Xe) lên màn hình
                renderer.renderAll(cityMap, vehicles);
            }
        }.start();
    }

    /**
     * Hàm xử lý dọn dẹp bộ nhớ và kích hoạt hành vi của xe.
     */
    private void updateLogic() {
        // Xóa xe nếu nó bay ra khỏi bản đồ 5000x4000
    	vehicles.removeIf(v -> v.isFinished || v.x < -100 || v.y < -100 || v.x > 5100 || v.y > 4100);

        for (Vehicles v : vehicles) {
            v.updateBehavior(cityMap, vehicles); 
            v.move(); 
        }
    }
 // Thêm hàm này vào TrafficController
    public void changeLightDisplayMode(int mode) {
        // mode: 0 (Đếm Full), 1 (Không đếm), 2 (Chỉ đếm 10s)
        LightDisplayStrategy newStrategy;
        
        if (mode == 0) {
            newStrategy = new FullCountdownStrategy();
        } else if (mode == 1) {
            newStrategy = new NoCountdownStrategy();
        } else {
            newStrategy = new TenSecondsStrategy();
        }

        // Lặp qua tất cả ngã tư và áp dụng chiến thuật mới cho đèn
        for (Junction j : cityMap.getJunctions()) {
            if (j.getLights() != null) {
                for (TrafficLights light : j.getLights()) {
                    light.setDisplayStrategy(newStrategy);
                }
            }
        }
    }
    /**
     * Hàm phụ trợ tính khoảng cách từ xe đến tâm bản đồ.
     */
    private double calculateDistanceToCenter(Vehicles v) {
        return Math.sqrt(Math.pow(v.x - CENTER_X, 2) + Math.pow(v.y - CENTER_Y, 2));
    }

    // --- GETTERS & SETTERS --- //

    public CityMap getCityMap() {
        return cityMap;
    }

    public List<Vehicles> getVehicles() {
        return vehicles;
    }

    /**
     * Hàm này rất hữu ích cho yêu cầu "Hai chế độ hiển thị GUI" của bạn.
     * Bấm 1 nút trên giao diện, gọi hàm này truyền vào SpriteRenderEngine là đồ họa tự đổi.
     */
    public void setRenderEngine(RenderEngine newRenderer) {
        this.renderer = newRenderer;
    }
   
}
