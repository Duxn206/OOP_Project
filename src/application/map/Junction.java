// File: Junction.java
package application.map;

import java.util.ArrayList;
import java.util.List;

public abstract class Junction {
    protected double x;
    protected double y;
    protected int armCount;          
    protected double startAngle;     
    protected double roadWidth;      
    protected double junctionRadius; 
    
    protected List<TrafficLights> lights = new ArrayList<>();
    protected boolean[] activeArms;

    // 🔥 CÁC BIẾN QUẢN LÝ MASTER CLOCK CHO NGÃ TƯ
    protected int masterTick = 0;
    protected int[] lightPhases; // Lưu trữ Phe của từng đèn (0: Ngang, 1: Dọc)
 // 🔥 THÊM ĐOẠN NÀY VÀO CUỐI FILE JUNCTION.JAVA
    protected String facilityName = null;

    public String getFacilityName() { return facilityName; }
    public void setFacilityName(String facilityName) { this.facilityName = facilityName; }
    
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
            // Khởi tạo cơ bản, Lệnh ép màu thực tế sẽ do bộ đếm dưới đây quản lý
            this.lights.add(new TrafficLights(LightConstants.RED, new FullCountdownStrategy()));
        }
    }

    public void updateLights() {
        if (lights == null || lights.isEmpty()) return;

        // =================================================================
        // 🔥 BƯỚC 1: QUY HOẠCH GÓC & PHÂN PHE (Chỉ chạy đúng 1 lần đầu tiên)
        // =================================================================
        if (lightPhases == null) {
            lightPhases = new int[armCount];
            double angleStep = 360.0 / armCount;
            
            for (int i = 0; i < armCount; i++) {
                // An toàn tuyệt đối: Ở nhịp tick này, CustomJunction đã tạo xong hoàn toàn!
                double angleDeg = (this instanceof CustomJunction) ? ((CustomJunction) this).getSpecificAngles()[i] : (startAngle + i * angleStep);
                double a = (angleDeg % 360 + 360) % 360;

                // Quy tắc gộp phe đỉnh cao:
                // Trục Đông-Tây (Ngang) lấy góc từ -45° đến 45°, và từ 135° đến 225°.
                // Đèn nào lọt vào vùng này (dù lệch nhau) đều bị tóm chung vào Phe 0. Các góc còn lại vào Phe 1.
                boolean isHorizontal = (a >= 315 || a <= 45) || (a >= 135 && a <= 225);
                lightPhases[i] = isHorizontal ? 0 : 1; 
            }
        }

        // =================================================================
        // 🔥 BƯỚC 2: BỘ ĐẾM THỜI GIAN VÒNG TRÒN (Tránh trôi nhịp)
        // =================================================================
        masterTick++;
        
        // Chu kỳ tổng = 15s (Xanh) + 3s (Vàng) + 18s (Đỏ) = 36s.
        // Dùng (masterTick - 1) để nhịp đầu tiên (tick=1) sẽ rơi vào giây số 15 của đồng hồ.
        int cycle = (masterTick - 1) % 36; 

        for (int i = 0; i < lights.size(); i++) {
            TrafficLights light = lights.get(i);
            int phase = lightPhases[i]; // Đèn này thuộc Phe 0 (Ngang) hay Phe 1 (Dọc)?
            
            int targetState;
            int remainingSecs;

            if (phase == 0) {
                // PHE 0 (NGANG): Chạy trước (Xanh -> Vàng -> Đỏ)
                if (cycle < 15) {
                    targetState = LightConstants.GREEN;
                    remainingSecs = 15 - cycle;
                } else if (cycle < 18) {
                    targetState = LightConstants.YELLOW;
                    remainingSecs = 18 - cycle;
                } else {
                    targetState = LightConstants.RED;
                    remainingSecs = 36 - cycle;
                }
            } else {
                // PHE 1 (DỌC): Phải đứng chờ Phe 0 chạy xong (Đỏ -> Xanh -> Vàng)
                if (cycle < 18) {
                    targetState = LightConstants.RED;
                    remainingSecs = 18 - cycle;
                } else if (cycle < 33) {
                    targetState = LightConstants.GREEN;
                    remainingSecs = 33 - cycle; 
                } else {
                    targetState = LightConstants.YELLOW;
                    remainingSecs = 36 - cycle;
                }
            }

            // Ép đèn hiển thị đúng màu và đúng số giây tuyệt đối!
            light.setSyncedState(targetState, remainingSecs);
        }
    }

    public void setJunctionRadius(double junctionRadius) { this.junctionRadius = junctionRadius; }
 // 🔥 Ép Ngã tư tự nhận biết mình có phải là bùng binh không
    public boolean isRoundabout() {
        int realConnectedCount = 0;
        if (this.activeArms != null) {
            for (boolean active : this.activeArms) {
                if (active) realConnectedCount++;
            }
        }
        return realConnectedCount >= 5 || this.getClass().getSimpleName().toLowerCase().contains("roundabout");
    }
    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public int getArmCount() { return armCount; }
    public double getStartAngle() { return startAngle; }
    public double getRoadWidth() { return roadWidth; }
    public double getJunctionRadius() { return junctionRadius; }
    public List<TrafficLights> getLights() { return lights; }
    public boolean[] getActiveArms() { return activeArms; }
}