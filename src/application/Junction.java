// File: Junction.java
package application;

import java.util.ArrayList;
import java.util.List;

public abstract class Junction {
    protected double x;
    protected double y;
    protected int armCount;          // Số nhánh (3, 4, 5, 6)
    protected double startAngle;     // Góc bắt đầu
    protected double roadWidth;      // Chiều rộng đường
    protected double junctionRadius; // Bán kính giao lộ (Dùng để trim RoadSegment)
    
    protected List<TrafficLights> lights = new ArrayList<>();
    protected boolean[] activeArms;

    public Junction(double x, double y, int armCount, double startAngle, double roadWidth) {
        this.x = x;
        this.y = y;
        this.armCount = armCount;
        this.startAngle = startAngle;
        this.roadWidth = roadWidth;
        
        // Bán kính vùng lõi của giao lộ (Để nối RoadSegment không bị đâm xuyên)
        this.junctionRadius = roadWidth / 1.2; 
        
        this.activeArms = new boolean[armCount];
        for (int i = 0; i < armCount; i++) {
            this.activeArms[i] = true; // Mặc định bật tất cả các nhánh
            // Thêm đèn giao thông cho từng nhánh (Áp dụng Strategy đếm ngược)
            this.lights.add(new TrafficLights(12, 3, 10, LightConstants.RED, new FullCountdownStrategy()));
        }
    }

    public void updateLights() {
        for (TrafficLights light : lights) {
            light.tick();
        }
    }
    public void setJunctionRadius(double junctionRadius) {
        this.junctionRadius = junctionRadius;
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