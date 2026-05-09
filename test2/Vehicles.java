package application;

import javafx.scene.canvas.GraphicsContext;

public abstract class Vehicles {
    public double x, y;             // Tọa độ của xe 
    public int width, height;       // Kích thước xe
    public String type;             // Loại xe
    public DrivingStrategy driverBrain; // Đổi tên thành driverBrain cho đúng nghĩa bộ não
    public double speed;
    public double angle;            // Góc (để điều chỉnh hướng rẽ)
    public boolean isEmergency;     // Kiểm tra xe ưu tiên
    
    // --- PHẦN THÊM MỚI ---
    protected String plannedRoute = "STRAIGHT"; // Hướng định rẽ: "LEFT", "RIGHT", "STRAIGHT"
    protected Junction targetJunction;        // Ngã rẽ mục tiêu phía trướca
    protected boolean isInRoundabout = false; // Trạng thái: đang trong vòng xuyến

    // Getter và Setter
    public boolean isInRoundabout() { return isInRoundabout; }
    public void setInRoundabout(boolean isInRoundabout) { this.isInRoundabout = isInRoundabout; }
    // ----------------------

    public Vehicles(double x, double y, int width, int height, double speed, double angle, String type, DrivingStrategy driverBrain, boolean isEmergency) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.angle = angle;
        this.driverBrain = driverBrain;
        this.speed = speed;
        this.type = type;
        this.isEmergency = isEmergency;
    }

    // Các Getter và Setter cần thiết cho bộ não (Strategy) truy cập
    public String getPlannedRoute() { return plannedRoute; }
    public void setPlannedRoute(String route) { this.plannedRoute = route; }

    public Junction getTargetJunction() { return targetJunction; }
    public void setTargetJunction(Junction j) { this.targetJunction = j; }

    public void setSpeed(double speed) { this.speed = speed; }
    public void setAngle(double angle) { this.angle = angle; }
    public double getAngle() { return angle; }
    public double getX() { return x; }
    public double getY() { return y; }

    public void setDriverType(DrivingStrategy moveType) {
        this.driverBrain = moveType;
    }

    public String getType() { return type; }
    public double getSpeed() { return speed; }

    public void move() {
        // Di chuyển dựa trên vận tốc và góc hướng
        this.x += speed * Math.cos(Math.toRadians(angle));
        this.y += speed * Math.sin(Math.toRadians(angle));
    }

    public abstract void updateBehavior();
    public abstract void draw(GraphicsContext gc, boolean isGraphicMode, double zoomScale);
}