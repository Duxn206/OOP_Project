package application;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NormalDriver implements DrivingStrategy {
    private Random rand = new Random();

    @Override
    public void updateBehavior(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        if (v.getTargetJunction() == null) return;

        keepOnTrack(v);
        handleIntersectionAndLogic(v, cityMap, allVehicles);
    }

    // Luôn giữ đầu xe hướng về giao lộ mục tiêu
    protected void keepOnTrack(Vehicles v) {
        Junction start = v.getStartJunction();
        Junction end = v.getTargetJunction();
        if (start == null || end == null) return;

        double dx = end.getX() - start.getX();
        double dy = end.getY() - start.getY();
        v.setAngle(Math.toDegrees(Math.atan2(dy, dx)));
    }

    protected void handleIntersectionAndLogic(Vehicles v, CityMap cityMap, List<Vehicles> allVehicles) {
        Junction target = v.getTargetJunction();
        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());

        // 1. CHUYỂN HƯỚNG KHI ĐẾN GIAO LỘ
        // Nếu xe chạy vào đến gần tâm giao lộ -> Bắt nó chọn đường rẽ tiếp theo
        if (distToTarget < target.getJunctionRadius() * 0.8) {
            pickNextRoad(v, cityMap);
            return;
        }

        // 2. DỪNG ĐÈN ĐỎ
        // Nếu cách giao lộ một khoảng (vùng trước vạch dừng) và không phải góc cua
        if (distToTarget < target.getJunctionRadius() + 100 && distToTarget > target.getJunctionRadius()) {
            if (!(target instanceof Corner)) {
                // Lấy bừa 1 đèn trong giao lộ ra check (Trong thực tế cần check đèn của đúng nhánh xe đang đi)
                if (target.getLights() != null && !target.getLights().isEmpty()) {
                    TrafficLights light = target.getLights().get(0); // Tạm lấy đèn 0
                    if (light.getCurrentState() == LightConstants.RED && !v.isEmergency) {
                        v.setSpeed(0);
                        return; // Phanh lại chờ đèn
                    }
                }
            }
        }

        // 3. NÉ XE PHÍA TRƯỚC (Giữ nguyên logic của bạn)
        Vehicles obstacle = null;
        double minSafeDist = 120;
        for (Vehicles other : allVehicles) {
            if (v == other) continue;
            double d = Math.hypot(v.x - other.x, v.y - other.y);
            if (d < minSafeDist && isAhead(v, other)) {
                obstacle = other;
                minSafeDist = d;
            }
        }

        if (obstacle != null) {
            if (obstacle.isEmergency) { v.setSpeed(0); return; } // Nhường cứu thương
            if (minSafeDist < 50) v.setSpeed(0); // Dừng để không đâm đít
            else v.setSpeed(obstacle.getSpeed() * 0.8); // Giảm tốc đi theo
        } else {
            // Tăng tốc dần lên max (ví dụ: 3.5)
            if (v.getSpeed() < 3.5) v.setSpeed(v.getSpeed() + 0.1);
        }
    }

    // Thuật toán bốc thăm đường đi tiếp theo khi đến ngã tư
    public void pickNextRoad(Vehicles v, CityMap map) {
        Junction current = v.getTargetJunction();
        List<Junction> nextOptions = new ArrayList<>();
        
        // Tìm tất cả các con đường nối với ngã tư hiện tại
        for (RoadSegment seg : map.getRoadSegments()) {
            // Loại bỏ đường mà xe vừa đi ra để tránh tình trạng xe "quay đầu 180 độ"
            if (seg.getStartJunction() == current && seg.getEndJunction() != v.getStartJunction()) {
                nextOptions.add(seg.getEndJunction());
            } else if (seg.getEndJunction() == current && seg.getStartJunction() != v.getStartJunction()) {
                nextOptions.add(seg.getStartJunction());
            }
        }
        
        if (!nextOptions.isEmpty()) {
            Junction next = nextOptions.get(rand.nextInt(nextOptions.size()));
            v.setStartJunction(current);
            v.setTargetJunction(next);
            
            // Xoay xe và dịch chuyển nó sang làn bên phải của đường mới
            double dx = next.getX() - current.getX();
            double dy = next.getY() - current.getY();
            double angle = Math.toDegrees(Math.atan2(dy, dx));
            v.setAngle(angle);
            
            double rad = Math.toRadians(angle);
            double laneOffset = current.getRoadWidth() / 4.0;
            // Ép xe văng ra khỏi tâm giao lộ và đi vào đúng làn
            v.x = current.getX() + Math.cos(rad) * current.getJunctionRadius() + Math.cos(rad + Math.PI/2) * laneOffset;
            v.y = current.getY() + Math.sin(rad) * current.getJunctionRadius() + Math.sin(rad + Math.PI/2) * laneOffset;
            
        } else {
            v.setSpeed(0); // Đi vào đường cụt thì dừng lại
        }
    }

    protected boolean isAhead(Vehicles v, Vehicles other) {
        double rad = Math.toRadians(v.getAngle());
        double dot = (other.x - v.x) * Math.cos(rad) + (other.y - v.y) * Math.sin(rad);
        return dot > 0;
    }
}