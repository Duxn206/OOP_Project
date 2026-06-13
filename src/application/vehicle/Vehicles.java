package application.vehicle;

import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import application.map.CityMap;
import application.map.Junction; 
import application.map.SpatialGrid; 
import application.SoundManager;

/**
 * Lớp trừu tượng Vehicles: Khung mẫu cơ bản cho tất cả phương tiện.
 * Quản lý trạng thái vật lý, bộ não điều khiển (Strategy Pattern), 
 * và trình phát âm thanh riêng biệt cho từng đối tượng.
 */
public abstract class Vehicles {
    
    // --- THUỘC TÍNH VẬT LÝ ---
    public double x, y;               // Tọa độ hiện tại trên bản đồ
    public int width, height;         // Kích thước khung hình xe
    public String type;               // Loại xe ("Car", "Ambulance", v.v.)
    public double speed;              // Vận tốc hiện tại
    public double angle;              // Góc hướng di chuyển (Độ)
    public boolean isEmergency;       // Xe ưu tiên (Cứu thương, Cảnh sát...)
    public final VehicleConfig config;
    private static int nextId = 1;    // Biến tĩnh cấp ID tự động cho xe mới
    private int vehicleId;            // ID định danh duy nhất của xe
    
    // --- BỘ NÃO ĐIỀU KHIỂN (STRATEGY PATTERN) ---
    public DrivingStrategy driverBrain; // Chiến thuật lái xe (Normal, Aggressive, Priority)
    
    // --- TRẠNG THÁI VẬN HÀNH ---
    public boolean isFinished = false;      // Xe đã hoàn thành hành trình
    public boolean isParking = false;       // Xe đang thực hiện rẽ vào bãi đỗ
    public boolean wasRendered = false;     // Cờ kiểm tra hiển thị
    protected Junction targetJunction;      // Nút giao đích đến phía trước
    protected boolean isInRoundabout = false; // Đang trong bùng binh
    protected Junction startJunction;       // Nút giao xuất phát

    // --- ÂM THANH (MEDIA PLAYER) ---
    protected boolean isMuted = true;       // Mặc định xe im lặng khi mới khởi tạo
    public MediaPlayer engineSound;         // Trình phát âm thanh riêng cho mỗi xe
    public boolean isEmerging = false;      // Xe đang từ ngõ chui ra đường chính
    public Object targetFacility = null;    // Tòa nhà xe đang hướng tới
    
    private boolean selected = false;       // Xe có đang được người dùng chọn không?
    protected Color baseColor;              // Màu sắc hiển thị
    public int currentLane = 1; // Mặc định đi làn 1 (sát lề phải)
    public int maxLanes = 3;    // Số làn mỗi chiều
    public int stuckTicks=0; // Bộ đếm thời gian bị kẹt cứng
    // --- CÁC HÀM XỬ LÝ TRẠNG THÁI ---

    public boolean isSelected() { return selected; }
    public Color getBaseColor() { return this.baseColor; }
    public void setSelected(boolean selected) { this.selected = selected; }

    /**
     * Bật/Tắt tiếng động cơ của xe.
     * Sử dụng MediaPlayer để tạm dừng/phát âm thanh.
     */
    public void toggleMute() {
        this.isMuted = !this.isMuted;
        if (this.engineSound != null) {
            if (this.isMuted) {
                this.engineSound.pause();
                System.out.println("-> [MUTE] Đã tắt tiếng xe: " + this.getDisplayName());
            } else {
                this.engineSound.play();
                System.out.println("-> [PLAY] Đã bật tiếng xe: " + this.getDisplayName());
            }
        }
    }

    public long getSpawnTime() { return this.spawnTime; }
    public boolean isMuted() { return isMuted; }

    /**
     * Dọn dẹp âm thanh: Dừng máy phát nếu xe bị hủy khỏi simulation.
     */
    public void stopAllSounds() {
        if (engineSound != null && engineSound.getStatus() == javafx.scene.media.MediaPlayer.Status.PLAYING) {
            engineSound.stop();
            engineSound.dispose(); 
            engineSound = null;    // Cắt đứt tham chiếu
        }
    }

    private long spawnTime; // Thời điểm xe xuất hiện trên bản đồ

    /**
     * Constructor khởi tạo xe.
     */
    public Vehicles(double x, double y, VehicleConfig config, DrivingStrategy driverBrain) {
        this.x = x;
        this.y = y;
        this.config = config; // Gán config
        
        // Tự động rút trích thông số từ config ra
        this.type = config.typeName;
        this.width = config.width;
        this.height = config.height;
        this.speed = config.baseSpeed;
        this.isEmergency = config.isEmergency;
        this.driverBrain = driverBrain;

        this.spawnTime = System.currentTimeMillis();
        this.vehicleId = nextId++;
        // Cấp phát trình phát âm thanh từ SoundManager (mỗi xe 1 player riêng)
        this.engineSound = SoundManager.getMediaPlayer(type); 
    }

    /**
     * Kiểm tra xe mới được sinh ra dưới 2 giây.
     */
    public boolean isNewlySpawned() {
        return (System.currentTimeMillis() - this.spawnTime) < 2000; 
    }

    public Junction getStartJunction() { return startJunction; }
    public void setStartJunction(Junction j) { this.startJunction = j; }
    
    /**
     * Cập nhật hành vi: Gọi hàm từ driverBrain (DrivingStrategy) 
     * để xe tự quyết định hành động tiếp theo.
     */
    public void updateBehavior(CityMap map, SpatialGrid grid) {
        if (this.driverBrain != null) {
            this.driverBrain.updateBehavior(this, map, grid);
        }
    }

    /**
     * Tính toán tọa độ mới dựa trên vận tốc và góc lái.
     */
    public void move() {
        double timeScale = 0.2; // Hệ số làm chậm để mô phỏng mượt hơn
        
        this.x += (speed * timeScale) * Math.cos(Math.toRadians(angle));
        this.y += (speed * timeScale) * Math.sin(Math.toRadians(angle));
    }

    // --- CÁC HÀM GETTER & SETTER ---

    public boolean isInRoundabout() { return isInRoundabout; }
    public void setInRoundabout(boolean isInRoundabout) { this.isInRoundabout = isInRoundabout; }

    public Junction getTargetJunction() { return targetJunction; }
    public void setTargetJunction(Junction j) { this.targetJunction = j; }

    public void setSpeed(double speed) { this.speed = speed; }
    public double getSpeed() { return speed; }

    public void setAngle(double angle) { this.angle = angle; }
    public double getAngle() { return angle; }

    public double getX() { return x; }
    public double getY() { return y; }

    public void setDriverType(DrivingStrategy moveType) { this.driverBrain = moveType; }
    public String getType() { return type; }
    
    public double getLength() { return this.height; }
    public double getWidth() { return this.width; }
    public int getVehicleId() { return vehicleId; }
    
    public String getDisplayName() { return type + " #" + vehicleId; }

    /**
     * Lấy tên chiến thuật lái (Normal/Aggressive) từ driverBrain.
     */
    public String getDriverMode() { return driverBrain.getModeName(); }

    /**
     * Thay đổi chế độ lái (Chỉ áp dụng cho xe thường).
     */
    public void toggleDrivingMode() {
        if (isEmergency) return;
        
        if ("NORMAL".equals(this.getDriverMode())) {
            this.driverBrain = new AggressiveDriver();
        } else if ("AGGRESSIVE".equals(this.getDriverMode())) {
            this.driverBrain = new NormalDriver();
        }
    }

    /**
     * Kiểm tra xe có vượt ra ngoài phạm vi bản đồ không.
     */
    public boolean isOutOfBounds() {
        return this.x < -100 || this.y < -100 || this.x > 5100 || this.y > 4100;
    }
}