package application;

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
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.angle = angle;
        this.driverBrain = driverBrain;
        this.speed = speed;
        this.type = type;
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
}