package application.map;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp trừu tượng Junction đại diện cho các nút giao thông trong hệ thống.
 * Chịu trách nhiệm quản lý tọa độ, cấu trúc nhánh (arms) và logic điều khiển đèn tín hiệu.
 */
public abstract class Junction {
    protected double x, y;             // Tọa độ tâm nút giao
    protected int armCount;            // Số lượng nhánh đường kết nối
    protected double startAngle;       // Góc bắt đầu tham chiếu
    protected double roadWidth;        // Độ rộng đường kết nối
    protected double junctionRadius;   // Bán kính vùng giao cắt (dùng để tính toán va chạm/AI)
    
    // Danh sách các cột đèn tín hiệu tại nút giao
    protected List<TrafficLights> lights = new ArrayList<>();
    protected boolean[] activeArms;    // Trạng thái các nhánh đường (đang hoạt động/bị chặn)
    
    // Các biến hỗ trợ Map Builder
    protected boolean forcedRoundabout = false; // Đánh dấu nút giao này là bùng binh
    protected String facilityName = null;       // Tên công trình gắn với nút (nếu có)
    
    // 🔥 BIẾN ĐIỀU KHIỂN ĐÈN (Master Clock)
    protected int masterTick = 0;       // Bộ đếm nhịp thời gian (tick)
    protected int[] lightPhases;        // Phân loại phe đèn (0: Ngang, 1: Dọc) để tránh xung đột

    /**
     * Constructor khởi tạo nút giao và tự động tạo các cột đèn tín hiệu ban đầu.
     */
    public Junction(double x, double y, int armCount, double startAngle, double roadWidth) {
        this.x = x;
        this.y = y;
        this.armCount = armCount;
        this.startAngle = startAngle;
        this.roadWidth = roadWidth;
        
        this.junctionRadius = roadWidth / 1.2; 
        this.activeArms = new boolean[armCount];
        
        for (int i = 0; i < armCount; i++) {
            this.activeArms[i] = true; 
            // Khởi tạo đèn tín hiệu với trạng thái đỏ mặc định
            this.lights.add(new TrafficLights(LightConstants.RED, new FullCountdownStrategy()));
        }
    }

    /**
     * Cập nhật trạng thái đèn giao thông theo thời gian thực (Master Clock).
     * Logic: Phân chia các nhánh đường thành Phe Ngang (0) và Phe Dọc (1),
     * luân phiên bật Xanh - Vàng - Đỏ theo chu kỳ 36 giây.
     */
    public void updateLights() {
        if (lights == null || lights.isEmpty()) return;

        // BƯỚC 1: Phân phe (Chạy một lần duy nhất lúc khởi tạo)
        if (lightPhases == null) {
            lightPhases = new int[armCount];
            double angleStep = 360.0 / armCount;
            
            for (int i = 0; i < armCount; i++) {
                double angleDeg = (this instanceof CustomJunction) ? 
                                   ((CustomJunction) this).getSpecificAngles()[i] : 
                                   (startAngle + i * angleStep);
                double a = (angleDeg % 360 + 360) % 360;

                // Quy tắc gộp phe: 
                // Nhánh nằm trong dải góc 90 độ xung quanh trục X (Ngang) vào Phe 0, còn lại Phe 1.
                boolean isHorizontal = (a >= 315 || a <= 45) || (a >= 135 && a <= 225);
                lightPhases[i] = isHorizontal ? 0 : 1; 
            }
        }

        // BƯỚC 2: Cập nhật đồng hồ vòng 36 giây (Chu kỳ ổn định)
        masterTick++;
        int cycle = (masterTick - 1) % 36; 

        for (int i = 0; i < lights.size(); i++) {
            TrafficLights light = lights.get(i);
            int phase = lightPhases[i]; 
            
            int targetState;
            int remainingSecs;

            // Xử lý luân phiên giữa Phe Ngang và Phe Dọc
            if (phase == 0) { // PHE 0: Ngang
                if (cycle < 15) { targetState = LightConstants.GREEN; remainingSecs = 15 - cycle; }
                else if (cycle < 18) { targetState = LightConstants.YELLOW; remainingSecs = 18 - cycle; }
                else { targetState = LightConstants.RED; remainingSecs = 36 - cycle; }
            } else { // PHE 1: Dọc
                if (cycle < 18) { targetState = LightConstants.RED; remainingSecs = 18 - cycle; }
                else if (cycle < 33) { targetState = LightConstants.GREEN; remainingSecs = 33 - cycle; }
                else { targetState = LightConstants.YELLOW; remainingSecs = 36 - cycle; }
            }

            // Đồng bộ màu đèn và số giây hiển thị
            light.setSyncedState(targetState, remainingSecs);
        }
    }

    // --- CÁC HÀM GETTER / SETTER VÀ HỖ TRỢ ---

    public void setForcedRoundabout(boolean isRoundabout) { this.forcedRoundabout = isRoundabout; }
    public boolean isForcedRoundabout() { return this.forcedRoundabout; }

    public void registerArm(Junction otherJunction) { /* Mở rộng logic đăng ký nhánh sau này */ }
    
    public void setFacilityName(String facilityName) { this.facilityName = facilityName; }
    public String getFacilityName() { return facilityName; }

    public void setJunctionRadius(double junctionRadius) { this.junctionRadius = junctionRadius; }

    /**
     * Nhận diện nút giao thông là bùng binh (Roundabout).
     * Điều kiện: >= 5 nhánh hoặc tên class chứa từ khóa "roundabout".
     */
    public boolean isRoundabout() {
        int realConnectedCount = 0;
        if (this.activeArms != null) {
            for (boolean active : this.activeArms) {
                if (active) realConnectedCount++;
            }
        }
        return realConnectedCount >= 5 || this.getClass().getSimpleName().toLowerCase().contains("roundabout");
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getArmCount() { return armCount; }
    public double getStartAngle() { return startAngle; }
    public double getRoadWidth() { return roadWidth; }
    public double getJunctionRadius() { return junctionRadius; }
    public List<TrafficLights> getLights() { return lights; }
    public boolean[] getActiveArms() { return activeArms; }
}