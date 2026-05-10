package application;

<<<<<<< HEAD
import java.util.List; // Thêm thư viện List để truyền danh sách xe

public abstract class Vehicles {
    // --- THUỘC TÍNH VẬT LÝ ---
    public double x, y;             // Tọa độ của xe 
    public int width, height;       // Kích thước xe
    public String type;             // Loại xe (VD: "Car", "Ambulance")
    public double speed;
    public double angle;            // Góc hướng di chuyển (Độ)
    public boolean isEmergency;     // Cờ đánh dấu xe ưu tiên

    // --- BỘ NÃO ĐIỀU KHIỂN (STRATEGY PATTERN) ---
    public DrivingStrategy driverBrain; 
    
    // --- THÔNG TIN ĐIỀU HƯỚNG ---
    protected String plannedRoute = "STRAIGHT"; // Hướng định rẽ: "LEFT", "RIGHT", "STRAIGHT"
    protected Junction targetJunction;        // Ngã rẽ mục tiêu phía trước
    protected boolean isInRoundabout = false; // Trạng thái: đang trong vòng xuyến

    /**
     * Constructor khởi tạo xe
     */
    public Vehicles(double x, double y, int width, int height, double speed, double angle, String type, DrivingStrategy driverBrain, boolean isEmergency) {
=======
import javafx.scene.canvas.GraphicsContext;

public abstract class Vehicles {
    public double x, y;             
    public int width, height;       
    public String type;             
    public DrivingStrategy driverBrain; 
    public double speed;
    public double angle;            
    
    // Thêm khai báo biến này để hàm getter bên dưới không bị lỗi
    protected boolean isEmergency; 

    protected String plannedRoute = "STRAIGHT"; 
    protected Junction targetJunction;          
    protected boolean isInRoundabout = false;   

    protected CityMap cityMap;
    protected TrafficController controller;

    public Vehicles(double x, double y, int width, int height, double speed, double angle,
                    String type, DrivingStrategy driverBrain, boolean isEmergency) {
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.angle = angle;
        this.driverBrain = driverBrain;
        this.speed = speed;
        this.type = type;
<<<<<<< HEAD
        this.isEmergency = isEmergency;
        // Đặt ở cuối hàm khởi tạo (Constructor) của Vehicles:
        // Xe sẽ đi từ 4 đến 10 ngã tư rồi biến mất
        this.junctionLimit = 4 + new java.util.Random().nextInt(7);
    }

    /**
     * HÀM QUAN TRỌNG NHẤT CỦA STRATEGY PATTERN
     * Thay vì abstract, hàm này giao toàn quyền quyết định cho driverBrain.
     */
    public void updateBehavior(CityMap map, List<Vehicles> allVehicles) {
        if (this.driverBrain != null) {
            // Xe tự đưa bản thân (this), bản đồ và các xe khác cho "Não" xử lý
            this.driverBrain.updateBehavior(this, map, allVehicles);
        }
    }

    /**
     * Di chuyển cơ bản dựa trên vận tốc và góc hướng (Toán học Vector)
     * Hàm này được gọi sau khi driverBrain đã tính toán xong tốc độ và góc mới.
     */
    public void move() {
        double timeScale = 0.2;
        this.x += speed * Math.cos(Math.toRadians(angle));
        this.y += speed * Math.sin(Math.toRadians(angle));
    }

    // ==========================================
    // GETTER & SETTER DÀNH CHO CÁC CLASS KHÁC
    // ==========================================

    public boolean isInRoundabout() { return isInRoundabout; }
    public void setInRoundabout(boolean isInRoundabout) { this.isInRoundabout = isInRoundabout; }
=======
        this.isEmergency = isEmergency; // Gán giá trị từ constructor
    }

    // --- CÁC HÀM BỔ SUNG ĐỂ SỬA LỖI CHO AGRESSIVEDRIVER ---

    /**
     * Kiểm tra xem xe này có phải xe ưu tiên không.
     * AgressiveDriver sẽ dùng hàm này để quyết định có nên vượt hay không.
     */
    public boolean isPriority() {
        return isEmergency || type.equals("Ambulance") || type.equals("PoliceCar") || type.equals("FireTruck");
    }

    /**
     * Kiểm tra khả năng chuyển làn.
     * Tạm thời trả về true, bạn có thể thêm logic kiểm tra vạch kẻ đường sau.
     */
    public boolean canChangeLane() {
        // Ví dụ: Không được chuyển làn khi đang ở trong vòng xuyến
        return !isInRoundabout;
    }
    public void changeLane() {
        // Logic dịch chuyển tọa độ xe sang làn bên cạnh 
        double rad = Math.toRadians(this.angle + 90);
        this.x += Math.cos(rad) * 15; 
        this.y += Math.sin(rad) * 15;
    }
    // --- GETTER / SETTER ---

    public boolean isEmergency() { return isEmergency; }

    public boolean isInRoundabout() { return isInRoundabout; }
    public void setInRoundabout(boolean inRoundabout) { this.isInRoundabout = inRoundabout; }
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466

    public String getPlannedRoute() { return plannedRoute; }
    public void setPlannedRoute(String route) { this.plannedRoute = route; }

    public Junction getTargetJunction() { return targetJunction; }
    public void setTargetJunction(Junction j) { this.targetJunction = j; }

    public void setSpeed(double speed) { this.speed = speed; }
    public double getSpeed() { return speed; }

    public void setAngle(double angle) { this.angle = angle; }
    public double getAngle() { return angle; }

    public double getX() { return x; }
    public double getY() { return y; }

<<<<<<< HEAD
    public void setDriverType(DrivingStrategy moveType) {
        this.driverBrain = moveType;
    }

    public String getType() { return type; }
    protected Junction startJunction; // Thêm biến này

    public Junction getStartJunction() { return startJunction; }
    public void setStartJunction(Junction j) { this.startJunction = j; }
    // Thêm 3 biến này vào Vehicles
    public boolean isFinished = false; // Đã đến đích chưa?
    public int junctionsPassed = 0;    // Số ngã tư đã đi qua
    public int junctionLimit;          // Quota ngã tư được phép đi
=======
    public void setDriverBrain(DrivingStrategy brain) { this.driverBrain = brain; }
    public DrivingStrategy getDriverBrain() { return driverBrain; }

    public String getType() { return type; }

    public void setCityMap(CityMap map) { this.cityMap = map; }
    public CityMap getCityMap() { return cityMap; }

    public void setController(TrafficController ctrl) { this.controller = ctrl; }
    public TrafficController getController() { return controller; }
    

    // --- LOGIC DI CHUYỂN ---

    public void move() {
        this.x += speed * Math.cos(Math.toRadians(angle));
        this.y += speed * Math.sin(Math.toRadians(angle));
    }

    public Vehicles getFrontVehicle() {
        // Bạn sẽ cần lặp qua danh sách controller.getVehicles() 
        // để tìm xe có cùng hướng và khoảng cách gần nhất.
        return null; 
    }

    public double getDistanceTo(Vehicles other) {
        if (other == null) return Double.MAX_VALUE;
        return Math.hypot(this.x - other.x, this.y - other.y);
    }

    // Abstract methods
    public abstract void updateBehavior();
    public abstract void draw(GraphicsContext gc, boolean isGraphicMode, double zoomScale);
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
}