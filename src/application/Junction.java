package application;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;

public abstract class Junction {
    public double x, y; // Tọa độ trung tâm ngã rẽ
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
    public List<TrafficLights> lights = new ArrayList<>(); // Danh sách đèn tại ngã rẽ này

    public Junction(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // Mỗi loại ngã rẽ sẽ có cách vẽ và bố trí đèn khác nhau
    public abstract void draw(GraphicsContext gc, double scale);
    
    public List<TrafficLights> getLights() {
        return lights;
    }
}