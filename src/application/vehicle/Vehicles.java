package application.vehicle;
import javafx.scene.media.AudioClip;
import java.util.List;

import application.map.CityMap;
import application.map.Junction; 
import application.SoundManager;

public abstract class Vehicles {
    // --- THUỘC TÍNH VẬT LÝ ---
    public double x, y;             // Tọa độ của xe 
    public int width, height;       // Kích thước xe
    public String type;             // Loại xe (VD: "Car", "Ambulance")
    public double speed;
    public double angle;            // Góc hướng di chuyển (Độ)
    public boolean isEmergency;     // Cờ đánh dấu xe ưu tiên
    private static int nextId = 1;
    private int vehicleId;
    private String driverMode;
    // --- BỘ NÃO ĐIỀU KHIỂN (STRATEGY PATTERN) ---
    public DrivingStrategy driverBrain; 
    public boolean isFinished = false; // Đã đến đích chưa?
    public boolean isParking = false;
    public int junctionsPassed = 0;    // Số ngã tư đã đi qua
    public int junctionLimit;          // Quota ngã tư được phép đi
    public boolean wasRendered = false;
    // --- THÔNG TIN ĐIỀU HƯỚNG ---
    protected String plannedRoute = "STRAIGHT"; // Hướng định rẽ: "LEFT", "RIGHT", "STRAIGHT"
    protected Junction targetJunction;          // Ngã rẽ mục tiêu phía trước
    protected boolean isInRoundabout = false;   // Trạng thái: đang trong vòng xuyến
    protected Junction startJunction;
 // --- THUỘC TÍNH MỚI CHO ÂM THANH ---
    protected boolean isMuted = true; // Mặc định tất cả xe BỊ TẮT ÂM lúc đầu
    protected AudioClip engineSound;
    public boolean isEmerging = false; // Đang từ đường nhánh chui ra
    public Object targetFacility = null; // Tòa nhà đang muốn rẽ vào
    // Hàm khởi tạo âm thanh (Gọi hàm này ở cuối Constructor của class Vehicles)
 // Thay thế hàm initEngineSound() cũ bằng hàm này
    private boolean selected = false;

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    // Thay thế hàm toggleMute() cũ bằng hàm an toàn này
    public void toggleMute() {
        this.isMuted = !this.isMuted;
        
        if (this.engineSound != null) {
            if (this.isMuted) {
                this.engineSound.stop(); // Dừng phát hoàn toàn
                System.out.println("-> [MUTE] Đã tắt tiếng xe: " + this.getDisplayName());
            } else {
                this.engineSound.play(); // Phát lại từ đầu hoặc tiếp tục
                System.out.println("-> [PLAY] Đã bật tiếng xe: " + this.getDisplayName());
            }
        }
    }
 // 🔥 THÊM HÀM NÀY VÀO CUỐI FILE VEHICLES.JAVA ĐỂ LẤY THỜI GIAN SINH XE
    public long getSpawnTime() {
        return this.spawnTime;
    }
    public boolean isMuted() {
        return isMuted;
    }

    // Hàm dọn dẹp âm thanh khi xe bị xóa khỏi simulation (Tránh tràn bộ nhớ và lỗi tiếng lặp)
    public void stopAllSounds() {
        if (engineSound != null && engineSound.isPlaying()) {
            engineSound.stop();
        }
    }
    // --- MỚI THÊM: Biến lưu thời gian xe được sinh ra ---
    private long spawnTime;

    /**
     * Constructor khởi tạo xe
     */
    public Vehicles(double x, double y, int width, int height, double speed, double angle, String type, DrivingStrategy driverBrain, boolean isEmergency) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.angle = angle;
        this.speed = speed;
        this.type = type;
        this.isEmergency = isEmergency;
        this.driverBrain = driverBrain;

        if (driverBrain instanceof AggressiveDriver) {
            driverMode = "Aggressive";
        }
        else if (driverBrain instanceof PriorityDriver) {
            driverMode = "Priority";
        }
        else {
            driverMode = "Normal";
        }
        // Xe sẽ đi từ 4 đến 10 ngã tư rồi biến mất
        this.junctionLimit = 4 + new java.util.Random().nextInt(7);
        
        // --- MỚI THÊM: Ghi chép lại thời điểm đẻ ra xe ---
        this.spawnTime = System.currentTimeMillis();
        this.vehicleId = nextId++;
        this.engineSound = SoundManager.getSound(type);
    }

    // --- MỚI THÊM: Hàm kiểm tra xe có phải là xe mới spawn (dưới 2 giây) không ---
    public boolean isNewlySpawned() {
        return (System.currentTimeMillis() - this.spawnTime) < 2000; 
    }

    public Junction getStartJunction() { return startJunction; }
    public void setStartJunction(Junction j) { this.startJunction = j; }
    
    /**
     * HÀM QUAN TRỌNG NHẤT CỦA STRATEGY PATTERN
     */
    public void updateBehavior(CityMap map, List<Vehicles> allVehicles) {
        if (this.driverBrain != null) {
            this.driverBrain.updateBehavior(this, map, allVehicles);
        }
    }

    /**
     * Di chuyển cơ bản dựa trên vận tốc và góc hướng (Toán học Vector)
     */
    public void move() {
        // Bí thuật: Scale toàn bộ vận tốc của thế giới xuống còn 20%
        double timeScale = 0.2; 
        
        this.x += (speed * timeScale) * Math.cos(Math.toRadians(angle));
        this.y += (speed * timeScale) * Math.sin(Math.toRadians(angle));
    }

    // ==========================================
    // GETTER & SETTER DÀNH CHO CÁC CLASS KHÁC
    // ==========================================

    public boolean isInRoundabout() { return isInRoundabout; }
    public void setInRoundabout(boolean isInRoundabout) { this.isInRoundabout = isInRoundabout; }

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

    public void setDriverType(DrivingStrategy moveType) {
        this.driverBrain = moveType;
    }

    public String getType() { return type; }
    
    // Lấy chiều dài
    public double getLength() { return this.height; }

    // Lấy chiều rộng
    public double getWidth() { return this.width; }
    public int getVehicleId() {
        return vehicleId;
    }
    public String getDisplayName() {
        return type + " #" + vehicleId;
    }
    public String getDriverMode() {

        if (driverBrain instanceof AggressiveDriver)
            return "AGGRESSIVE";

        if (driverBrain instanceof PriorityDriver)
            return "PRIORITY";

        return "NORMAL";
    }

    public void toggleDrivingMode() {

        // Xe ưu tiên không cho đổi
        if (isEmergency) {
            return;
        }

        // Normal -> Aggressive
        if (driverMode.equals("Normal")) {

            driverBrain = new AggressiveDriver();
            driverMode = "Aggressive";
        }

        // Aggressive -> Normal
        else if (driverMode.equals("Aggressive")) {

            driverBrain = new NormalDriver();
            driverMode = "Normal";
        }
    }
    
}