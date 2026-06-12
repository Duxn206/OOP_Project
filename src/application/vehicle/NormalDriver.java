package application.vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import application.map.CityMap;
import application.map.Corner;
import application.map.CustomJunction;
import application.map.Junction;
import application.map.LightConstants;
import application.map.RoadSegment;
import application.map.TrafficLights;
import application.map.BridgeSegment;
import application.map.SpatialGrid; 

// 🚗 NormalDriver: Chiến lược lái xe "bình thường" cho các phương tiện
// - Điều khiển hành vi xe: giữ làn, rẽ, dừng đèn đỏ, tránh chướng ngại vật, đỗ xe, nhập làn...
public class NormalDriver implements DrivingStrategy {
    protected Random rand = new Random();

    // 🔍 Lấy đoạn đường hiện tại mà xe đang đi giữa 2 junction
    protected RoadSegment getCurrentRoad(Vehicles v, CityMap map) {
        Junction start = v.getStartJunction();
        Junction end = v.getTargetJunction();
        if (start == null || end == null) return null;
        for (RoadSegment seg : map.getRoadSegments()) {
            if ((seg.getStartJunction() == start && seg.getEndJunction() == end) ||
                (seg.getStartJunction() == end && seg.getEndJunction() == start)) {
                return seg;
            }
        }
        return null;
    }

    // 🌉 Kiểm tra xe có đang ở trên cầu vượt (BridgeSegment) không
    protected boolean isVehicleOnOverpass(Vehicles v, CityMap map) {
        return getCurrentRoad(v, map) instanceof BridgeSegment;
    }

    // 🧠 Hàm chính: cập nhật hành vi của xe mỗi vòng lặp
    @Override
    public void updateBehavior(Vehicles v, CityMap cityMap, SpatialGrid grid) {
        if (v.getTargetJunction() == null || v.isFinished) return;
        
        // 🚗 Trường hợp xe đang đi vào bãi đỗ
        if (v.isParking) {
            CityMap.Facility f = (CityMap.Facility) v.targetFacility;
            // Tính toán vector hướng vào ngõ đỗ
            double dxNgo = f.iX - f.bX; double dyNgo = f.iY - f.bY;
            double lenNgo = Math.hypot(dxNgo, dyNgo);
            double ux = dxNgo / lenNgo; double uy = dyNgo / lenNgo;
            double nx = -uy; double ny = ux;

            // Vị trí đỗ xe mục tiêu
            double parkX = f.bX - nx * 30; double parkY = f.bY - ny * 30;

            // Nếu xe đã gần vị trí đỗ -> kết thúc hành trình
            if (Math.hypot(v.x - parkX, v.y - parkY) < 45) {
                v.isFinished = true; v.x = -9999; v.y = -9999; return;
            }

            // Kiểm tra chướng ngại vật trong ngõ
            List<Vehicles> nearbyVehicles = grid.getNearbyVehicles(v.x, v.y);
            boolean obstacleInAlley = checkObstacleAhead(v, nearbyVehicles, 35, 12.0, cityMap, false);

            if (obstacleInAlley) {
                v.setSpeed(Math.max(0.0, v.getSpeed() - 0.5)); 
            } else {
                // Điều chỉnh hướng đi vào ngõ
                double turnX = f.iX - nx * 30; double turnY = f.iY - ny * 30;
                double progressIntoAlley = ((v.x - turnX) * (-ux) + (v.y - turnY) * (-uy));

                if (progressIntoAlley < 0 && Math.hypot(v.x - turnX, v.y - turnY) > 50) {
                    keepOnTrack(v, cityMap);
                    v.setSpeed(Math.max(v.getSpeed() - 0.02, 1.5)); 
                } else {
                    double targetAngle = Math.toDegrees(Math.atan2(parkY - v.y, parkX - v.x));
                    smoothSteering(v, targetAngle, 0.15); 
                    v.setSpeed(Math.max(v.getSpeed() - 0.05, 1.0)); 
                }
            }
            // Cập nhật vị trí xe theo góc lái và tốc độ
            v.x += Math.cos(Math.toRadians(v.getAngle())) * (v.getSpeed() * 0.2);
            v.y += Math.sin(Math.toRadians(v.getAngle())) * (v.getSpeed() * 0.2);
            return;
        }

        // 🚗 Trường hợp xe đang nhập làn từ ngõ ra đường chính
        if (v.isEmerging) {
            CityMap.Facility f = (CityMap.Facility) v.targetFacility;
            // Tính toán vector hướng ra đường chính
            double dxNgo = f.iX - f.bX; double dyNgo = f.iY - f.bY;
            double lenNgo = Math.hypot(dxNgo, dyNgo);
            double ux = dxNgo / lenNgo; double uy = dyNgo / lenNgo;
            double nx = -uy; double ny = ux;
            
            double exitX = f.iX + nx * 30; double exitY = f.iY + ny * 30;

            // Tính toán hướng đường chính
            double dxM = f.to.getX() - f.from.getX(); double dyM = f.to.getY() - f.from.getY();
            double lenM = Math.hypot(dxM, dyM);
            double mx = dxM / lenM; double my = dyM / lenM;
            double mnx = -my; double mny = mx;
            
            double laneOffset = (2 - 0.5) * (f.from.getRoadWidth() / 6.0);
            double targetX = f.iX + mnx * laneOffset + mx * 80;
            double targetY = f.iY + mny * laneOffset + my * 80;

            // Kiểm tra xe đã nhập làn thành công chưa
            double dotMain = (v.x - exitX) * mx + (v.y - exitY) * my;
            double distToMainLine = Math.abs((v.x - f.from.getX()) * mnx + (v.y - f.from.getY()) * mny);

            if (dotMain > 30 && distToMainLine <= laneOffset + 15) {
                v.isEmerging = false; 
            } else {
                // Điều chỉnh góc lái khi nhập làn
                double distToExit = Math.hypot(v.x - exitX, v.y - exitY);
                if (distToExit > 60) {
                    double alleyAngle = Math.toDegrees(Math.atan2(dyNgo, dxNgo));
                    smoothSteering(v, alleyAngle, 0.4);
                } else {
                    double targetAngle = Math.toDegrees(Math.atan2(targetY - v.y, targetX - v.x));
                    smoothSteering(v, targetAngle, 0.12); 
                }
                v.setSpeed(Math.min(v.getSpeed() + 0.05, 3.5)); 
                
                // Kiểm tra chướng ngại vật khi nhập làn
                List<Vehicles> nearbyVehicles = grid.getNearbyVehicles(v.x, v.y);
                if (checkObstacleAhead(v, nearbyVehicles, 45, 12, cityMap, false)) {
                    v.setSpeed(Math.max(0.0, v.getSpeed() - 0.5)); 
                } else {
                    v.setSpeed(Math.min(v.getSpeed() + 0.1, 1.8)); 
                }
                
                // Cập nhật vị trí xe
                v.x += Math.cos(Math.toRadians(v.getAngle())) * (v.getSpeed() * 0.2);
                v.y += Math.sin(Math.toRadians(v.getAngle())) * (v.getSpeed() * 0.2);
                return; 
            }
        }

        // ⏱ Sau 15 giây kể từ khi spawn, xe sẽ tìm bãi đỗ gần nhất
        if (System.currentTimeMillis() - v.getSpawnTime() >= 15000) {
            for (CityMap.Facility f : cityMap.getFacilities()) {
                if (v.getTargetJunction() == f.to) {
                    if (Math.hypot(v.x - f.iX, v.y - f.iY) < 70) {
                        double dx = f.to.getX() - f.from.getX();
                        double dy = f.to.getY() - f.from.getY();
                        if ((f.iX - v.x) * dx + (f.iY - v.y) * dy > 0) {
                            v.isParking = true;
                            v.targetFacility = f;
                            break;
                        }
                    }
                }
            }
        }
        
        // 🚦 Các xử lý chung: giữ làn, chọn đường, xử lý giao thông
        keepOnTrack(v, cityMap);
        handleCommonRouting(v, cityMap); 
        handleTrafficAndTrafficJams(v, cityMap, grid);
    }

    // 🚦 Điều hướng chung: xử lý khi xe đến gần junction
    protected void handleCommonRouting(Vehicles v, CityMap cityMap) {
        Junction target = v.getTargetJunction();
        // Tính khoảng cách từ xe đến junction mục tiêu
        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());
        // Bán kính kích hoạt: lớn hơn nếu junction là vòng xuyến
        double triggerRadius = target.isRoundabout() ? (target.getJunctionRadius() * 1.4) : (target.getJunctionRadius() * 0.8);
        if (distToTarget < triggerRadius) {
            // Chọn đường tiếp theo khi đến junction
            pickNextRoad(v, cityMap);
            // Nếu junction hiện tại là vòng xuyến -> đánh dấu xe đang trong roundabout
            if (v.getStartJunction().isRoundabout()) v.setInRoundabout(true);
            // Reset lane về lane giữa (2)
            v.currentLane = 2; 
        }
    }

    // 🚗 Giữ xe đi đúng làn đường
    protected void keepOnTrack(Vehicles v, CityMap map) { 
        Junction start = v.getStartJunction();
        Junction end = v.getTargetJunction();
        if (start == null || end == null) return;

        // 🌀 Nếu xe đang trong vòng xuyến
        if (v.isInRoundabout()) {
            Junction roundabout = start; 
            double centerX = roundabout.getX(); double centerY = roundabout.getY();
            double radius = roundabout.getJunctionRadius() * 0.85; 
            double currentAngle = Math.atan2(v.y - centerY, v.x - centerX);
            double exitAngle = Math.atan2(end.getY() - centerY, end.getX() - centerX);
            
            // Nếu xe gần lối ra -> thoát khỏi roundabout
            if (Math.hypot(v.x - (centerX + radius * Math.cos(exitAngle - 0.3)), v.y - (centerY + radius * Math.sin(exitAngle - 0.3))) < 45) {
                v.setInRoundabout(false); 
            } else {
                // Tính tốc độ góc dựa trên tốc độ xe
                double angularSpeed = (v.getSpeed() * 1.0) / radius; 
                currentAngle -= angularSpeed; 
                
                // Vị trí lý tưởng trên vòng tròn
                double idealX = centerX + radius * Math.cos(currentAngle);
                double idealY = centerY + radius * Math.sin(currentAngle);
                v.x += (idealX - v.x) * 0.18; v.y += (idealY - v.y) * 0.18;
                
                // Điều chỉnh góc lái theo hướng di chuyển vòng tròn
                double targetAngle = Math.toDegrees(currentAngle) - 90;
                smoothSteering(v, targetAngle, 0.25); 
                return; 
            }
        }

        // 🚗 Nếu xe đi trên đường thẳng
        double dx = end.getX() - start.getX(); double dy = end.getY() - start.getY();
        double length = Math.hypot(dx, dy);
        if (length < 1.0) return;
        double ux = dx / length; double uy = dy / length;
        double nx = -uy; double ny = ux;
        double progress = (v.x - start.getX()) * ux + (v.y - start.getY()) * uy;

        int lanesPerSide = 3; 
        v.currentLane = Math.max(1, Math.min(v.currentLane, lanesPerSide));

        // Tính toán offset theo làn đường
        double laneWidth = start.getRoadWidth() / (lanesPerSide * 2.0); 
        double laneOffset = (v.currentLane - 0.5) * laneWidth; 
        
        // Nếu sắp vào vòng xuyến -> điều chỉnh offset để bo cong
        if (end.isRoundabout()) {
            double distToJunc = length - progress;
            if (distToJunc < 180 && distToJunc > 0) {
                double curveFactor = (180 - distToJunc) / 180.0; 
                laneOffset += curveFactor * (end.getJunctionRadius() * 0.7); 
            }
        }
        
        // Vị trí lý tưởng trên làn
        double idealX = start.getX() + ux * progress + nx * laneOffset;
        double idealY = start.getY() + uy * progress + ny * laneOffset;
        
        // 🔥 Nâng cấp độ bám đường: hút mạnh hơn về đúng làn
        v.x += (idealX - v.x) * 0.18; 
        v.y += (idealY - v.y) * 0.18;
        
        // Điều chỉnh góc lái theo hướng đường
        double targetRoadAngle = Math.toDegrees(Math.atan2(dy, dx));
        smoothSteering(v, targetRoadAngle, 0.2);
    }

    // 🎯 Hàm làm mượt góc lái: tránh đổi góc quá gắt
    protected void smoothSteering(Vehicles v, double targetAngle, double lerpFactor) {
        double current = v.getAngle();
        double diff = targetAngle - current;
        while (diff < -180) diff += 360;
        while (diff > 180) diff -= 360;
        v.setAngle(current + diff * lerpFactor);
    }

    // 🚦 Xác định đèn giao thông đúng cho hướng xe đi vào junction
    protected TrafficLights getCorrectTrafficLight(Vehicles v, Junction junction) {
        if (junction == null || junction.getLights() == null || junction.getLights().isEmpty()) return null;
        Junction start = v.getStartJunction();
        double roadAngleDeg = (start != null) 
            ? Math.toDegrees(Math.atan2(start.getY() - junction.getY(), start.getX() - junction.getX()))
            : v.getAngle() + 180;
        roadAngleDeg = (roadAngleDeg % 360 + 360) % 360;
        int armCount = junction.getArmCount();
        double angleStep = 360.0 / armCount;
        int bestArmIndex = 0; double minDiff = 360;

        // Tìm arm gần nhất với hướng xe
        for (int i = 0; i < armCount; i++) {
            double armAngle = (junction instanceof CustomJunction) 
                ? ((CustomJunction) junction).getSpecificAngles()[i] : junction.getStartAngle() + i * angleStep;
            armAngle = (armAngle % 360 + 360) % 360;
            double diff = Math.abs(armAngle - roadAngleDeg);
            if (diff > 180) diff = 360 - diff;
            if (diff < minDiff) { minDiff = diff; bestArmIndex = i; }
        }
        if (bestArmIndex < junction.getLights().size()) return junction.getLights().get(bestArmIndex);
        return junction.getLights().get(0);
    }


    // 🚧 Kiểm tra có chướng ngại vật phía trước xe hay không
    protected boolean checkObstacleAhead(Vehicles v, List<Vehicles> nearbyVehicles, double lookAhead, double radius, CityMap map, boolean mustBeEmergency) {
        // Vector hướng di chuyển của xe
        double vxNormal = Math.cos(Math.toRadians(v.getAngle()));
        double vyNormal = Math.sin(Math.toRadians(v.getAngle()));
        // Kiểm tra xe có đang ở cầu vượt không
        boolean vOnOverpass = isVehicleOnOverpass(v, map);

        // Khoảng cách từ xe đến junction mục tiêu
        Junction targetJunc = v.getTargetJunction();
        double myDistToJunc = (targetJunc != null) ? Math.hypot(v.x - targetJunc.getX(), v.y - targetJunc.getY()) : 9999;

        // Duyệt qua tất cả xe gần đó
        for (Vehicles other : nearbyVehicles) {
            // Bỏ qua chính nó hoặc xe không cùng tầng cầu vượt
            if (v == other || vOnOverpass != isVehicleOnOverpass(other, map)) continue;
            // Nếu chỉ xét xe ưu tiên (emergency) mà xe kia không phải emergency -> bỏ qua
            if (mustBeEmergency && !other.isEmergency) continue;
            // Nếu xe mình không emerging mà xe kia emerging -> bỏ qua
            if (!v.isEmerging && other.isEmerging) continue; 

            // Tính vector khoảng cách tới xe khác
            double dx = other.x - v.x; double dy = other.y - v.y;
            double dist = Math.hypot(dx, dy);
            // Chênh lệch góc giữa 2 xe
            double angleDiff = Math.abs(v.getAngle() - other.getAngle());
            angleDiff = Math.min(angleDiff, 360 - angleDiff);

            // Nếu xe kia đi ngược hướng (>120°) và cách xa -> bỏ qua
            if (angleDiff > 120 && dist > 18) continue; 

            // Tính khoảng cách phía trước và lệch ngang
            double aheadDist = dx * vxNormal + dy * vyNormal;
            double sideDist = dx * -vyNormal + dy * vxNormal; 

            // Nếu xe kia quá gần (<24) và nằm trong bán kính -> coi là chướng ngại vật
            if (dist < 24 && Math.abs(sideDist) < radius) {
                // Ưu tiên xe có ID nhỏ hơn (tránh deadlock)
                if (v.getVehicleId() < other.getVehicleId()) continue; 
                else return true; 
            }

            // Nếu cả 2 xe cùng hướng tới cùng junction
            if (targetJunc != null && targetJunc == other.getTargetJunction() && angleDiff > 25) {
                // Nếu xe kia là emergency còn mình không phải -> nhường đường
                if (!v.isEmergency && other.isEmergency) {
                    if (dist < lookAhead + 60) return true; 
                } 
                // Nếu mình là emergency còn xe kia không phải -> bỏ qua
                else if (v.isEmergency && !other.isEmergency) {
                    continue; 
                }

                // So sánh khoảng cách tới junction
                double otherDistToJunc = Math.hypot(other.x - targetJunc.getX(), other.y - targetJunc.getY());
                if (myDistToJunc > otherDistToJunc + 5) {
                    if (dist < lookAhead + 20) return true; 
                } 
                else if (Math.abs(myDistToJunc - otherDistToJunc) <= 5) {
                    if (v.getVehicleId() > other.getVehicleId() && dist < lookAhead + 20) return true;
                }
                continue; 
            }

            // Nếu xe kia nằm phía trước trong phạm vi lookAhead
            if (aheadDist > -10 && aheadDist < lookAhead + other.width / 2.0) {
                if (Math.abs(sideDist) < radius) {
                    return true; 
                }
            }
        }
        return false;
    }

    // 🚗 Tìm làn để vượt (lane 1 bên trái, lane 3 bên phải, lane 2 là giữa)
    protected int findOvertakeLane(Vehicles v, List<Vehicles> nearbyVehicles) {
        boolean lane1Clear = true; 
        boolean lane3Clear = true; 

        double vxNormal = Math.cos(Math.toRadians(v.getAngle()));
        double vyNormal = Math.sin(Math.toRadians(v.getAngle()));

        for (Vehicles other : nearbyVehicles) {
            if (other == v) continue;
            
            double angleDiff = Math.abs(v.getAngle() - other.getAngle());
            angleDiff = Math.min(angleDiff, 360 - angleDiff);
            if (angleDiff > 90) continue;

            double dx = other.x - v.x; double dy = other.y - v.y;
            double aheadDist = dx * vxNormal + dy * vyNormal;
            double sideDist = dx * -vyNormal + dy * vxNormal;

            // Nếu có xe trong phạm vi trước mặt -> kiểm tra làn
            if (aheadDist > -40 && aheadDist < 150) {
                if (sideDist < -8 && sideDist > -35) lane1Clear = false; // Xe chắn làn trái
                if (sideDist > 8 && sideDist < 35) lane3Clear = false;  // Xe chắn làn phải
            }
        }
        if (lane1Clear) return 1;
        if (lane3Clear) return 3;
        return 2; // Nếu cả 2 đều không trống -> giữ lane giữa
    }

    // 🚗 Kiểm tra có thể quay lại làn giữa (lane 2) hay không
    protected boolean canReturnToLane2(Vehicles v, List<Vehicles> nearbyVehicles) {
        double vxNormal = Math.cos(Math.toRadians(v.getAngle()));
        double vyNormal = Math.sin(Math.toRadians(v.getAngle()));

        for (Vehicles other : nearbyVehicles) {
            if (other == v) continue;
            
            double angleDiff = Math.abs(v.getAngle() - other.getAngle());
            angleDiff = Math.min(angleDiff, 360 - angleDiff);
            if (angleDiff > 90) continue;

            double dx = other.x - v.x; double dy = other.y - v.y;
            double aheadDist = dx * vxNormal + dy * vyNormal;
            double sideDist = dx * -vyNormal + dy * vxNormal;

            // Nếu có xe gần trong phạm vi -> không thể quay lại lane 2
            if (aheadDist > -45 && aheadDist < 120 && Math.abs(sideDist) < 30) {
                return false;
            }
        }
        return true;
    }

    // 🚦 Xử lý giao thông và kẹt xe
    protected void handleTrafficAndTrafficJams(Vehicles v, CityMap cityMap, SpatialGrid grid) {
        Junction target = v.getTargetJunction();
        double distToTarget = Math.hypot(v.x - target.getX(), v.y - target.getY());

        // Nếu gần junction -> kiểm tra đèn đỏ
        if (distToTarget < target.getJunctionRadius() + 100 && distToTarget > target.getJunctionRadius() && !v.isInRoundabout()) {
            if (!(target instanceof Corner)) {
                TrafficLights light = getCorrectTrafficLight(v, target);
                if (light != null && light.getCurrentState() == LightConstants.RED && !v.isEmergency) {
                    applyRedLightBrake(v); 
                    return; 
                }
            }
        }

        // Lấy danh sách xe gần đó
        List<Vehicles> nearbyVehicles = grid.getNearbyVehicles(v.x, v.y);
        
        // 1. Radar xa để phát hiện cần vượt
        double laneScanRange = (v.isEmerging || v.isParking) ? 25 : getLookAheadDistance(); 
        boolean needToOvertake = checkObstacleAhead(v, nearbyVehicles, laneScanRange, 8.0, cityMap, false);
        boolean emergencyAhead = checkObstacleAhead(v, nearbyVehicles, laneScanRange, 8.0, cityMap, true);
        
        // 2. Radar gần để phanh động
        double brakeRange = (v.isEmerging || v.isParking) ? 20.0 : (30.0 + v.getSpeed() * 3.0); 
        double criticalRange = 16.0;
        
        boolean obstacleToBrake = checkObstacleAhead(v, nearbyVehicles, brakeRange, 8.0, cityMap, false);
        boolean criticalBrake = checkObstacleAhead(v, nearbyVehicles, criticalRange, 8.0, cityMap, false);
        
        // Điều chỉnh làn và tốc độ
        adjustLane(v, needToOvertake, emergencyAhead, nearbyVehicles);
        adjustSpeed(v, obstacleToBrake, criticalBrake);
    }

    // 🚦 Phanh khi gặp đèn đỏ
    protected void applyRedLightBrake(Vehicles v) { v.setSpeed(0); }

    // 📡 Khoảng cách radar mặc định
    protected double getLookAheadDistance() { return 65; }
   
    // 🚗 Điều chỉnh làn đường cho xe
    // Hiện tại mặc định luôn đặt xe về lane 2 (làn giữa).
    // Trong tương lai có thể mở rộng logic để xử lý vượt xe hoặc nhường đường cho xe ưu tiên.
    protected void adjustLane(Vehicles v, boolean needToOvertake, boolean emergencyAhead, List<Vehicles> nearbyVehicles) {
        v.currentLane = 2; 
    }

    // 🚦 Điều chỉnh tốc độ xe dựa trên tình huống giao thông
    protected void adjustSpeed(Vehicles v, boolean obstacleAhead, boolean criticalBrake) {
        if (criticalBrake) {
            // Nếu có chướng ngại vật cực kỳ gần -> phanh mạnh
            v.setSpeed(Math.max(0.0, v.getSpeed() - 0.8));
        } else if (obstacleAhead) {
            // Nếu có chướng ngại vật phía trước trong phạm vi -> giảm tốc nhẹ
            v.setSpeed(Math.max(0.0, v.getSpeed() - 0.25));
        } else {
            // ⚡ "Quán tính tốc độ" khi đổi driver
            if (v.getSpeed() < v.config.baseSpeed) {
                // Nếu xe đang chạy chậm hơn tốc độ chuẩn -> tăng ga từ từ
                v.setSpeed(v.getSpeed() + 0.1); 
            } else if (v.getSpeed() > v.config.baseSpeed) {
                // Nếu xe đang chạy nhanh hơn tốc độ chuẩn (do dư âm của chế độ Aggressive) -> rà phanh từ từ
                v.setSpeed(Math.max(v.config.baseSpeed, v.getSpeed() - 0.15)); 
            }
        }
    }

    // 🛣 Chọn đường tiếp theo khi xe đến junction
    protected void pickNextRoad(Vehicles v, CityMap map) {
        Junction current = v.getTargetJunction();
        List<Junction> nextOptions = new ArrayList<>();
        
        // Tìm các junction tiếp theo từ junction hiện tại (tránh quay lại junction vừa đi)
        for (RoadSegment seg : map.getRoadSegments()) {
            if (seg.getStartJunction() == current && seg.getEndJunction() != v.getStartJunction()) 
                nextOptions.add(seg.getEndJunction());
            else if (seg.getEndJunction() == current && seg.getStartJunction() != v.getStartJunction()) 
                nextOptions.add(seg.getStartJunction());
        }

        // Nếu không tìm thấy -> cho phép quay lại bất kỳ junction nào
        if (nextOptions.isEmpty()) {
            for (RoadSegment seg : map.getRoadSegments()) {
                if (seg.getStartJunction() == current) nextOptions.add(seg.getEndJunction());
                else if (seg.getEndJunction() == current) nextOptions.add(seg.getStartJunction());
            }
        }

        // Nếu có lựa chọn -> chọn ngẫu nhiên một junction tiếp theo
        if (!nextOptions.isEmpty()) {
            Junction next = nextOptions.get(rand.nextInt(nextOptions.size()));
            v.setStartJunction(current); 
            v.setTargetJunction(next);
        } else {
            // Nếu không còn đường đi -> kết thúc hành trình
            v.isFinished = true;
            v.x = -999999;
            v.y = -999999;
        }
    }

    // 🏷 Trả về tên chế độ lái hiện tại
    public String getModeName() { return "NORMAL"; }
}
