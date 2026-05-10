package application;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import java.util.ArrayList;
import java.util.List;
<<<<<<< HEAD
=======
import java.util.Random;
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466

public class TrafficController {
    private CityMap cityMap;
    private List<Vehicles> vehicles;
<<<<<<< HEAD
    private RenderEngine renderer; // Interface xử lý đồ họa
    
    // Tọa độ tâm bản đồ dùng để tính toán giới hạn xóa xe
    private final double CENTER_X = 960;
    private final double CENTER_Y = 540;

    /**
     * Khởi tạo Controller.
     * Vẫn nhận GraphicsContext từ JavaFX (ví dụ từ Main), nhưng ngay lập tức
     * truyền nó cho BasicRenderEngine để đảm bảo tách biệt MVC.
     */
    public TrafficController(GraphicsContext gc) {
        this.renderer = new BasicRenderEngine(gc); 
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
    }

    /**
     * Có thể tạo thêm Constructor thứ 2 nếu sau này muốn truyền hẳn
     * RenderEngine từ ngoài vào (ví dụ khi muốn switch sang SpriteRenderEngine).
     */
    public TrafficController(RenderEngine renderer) {
        this.renderer = renderer;
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
    }

    /**
     * Vòng lặp chính của mô phỏng (Game Loop).
     */
    public void startSimulation() {
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                // 1. Cập nhật trạng thái bản đồ (ví dụ: đếm ngược đèn giao thông)
                cityMap.updateLights(now);

                // 2. Nhờ Factory kiểm tra thời gian và sinh xe tự động
                VehicleFactory.spawnVehicleIfTime(now, vehicles, cityMap);

                // 3. Cập nhật logic: Xóa xe cũ, di chuyển xe hiện tại
                updateLogic();

                // 4. Gọi Renderer để vẽ toàn bộ (Map + Xe) lên màn hình
                renderer.renderAll(cityMap, vehicles);
            }
        }.start();
    }

    private void updateLogic() {
        vehicles.removeIf(v -> v.isFinished || v.x < -100 || v.y < -100 || v.x > 5100 || v.y > 4100);

        for (Vehicles v : vehicles) {
            v.updateBehavior(cityMap, vehicles); 
=======
    private GraphicsContext gc;
    private Random rand = new Random();
    
    private long lastSpawnTime = 0;
    private final long SPAWN_INTERVAL = 1_200_000_000L; // Khoảng 1.2s ra 1 xe

    // Tọa độ tâm Ngã 5 mới cho màn hình 1920x1080
    private final double CENTER_X = 3500; // Khớp với jRoundabout trong CityMap
    private final double CENTER_Y = 1750;

    public TrafficController(GraphicsContext gc) {
        this.gc = gc;
        this.cityMap = new CityMap();
        this.vehicles = new ArrayList<>();
        // Trong CityMap, nhớ đặt FiveWay tại (960, 540)
    }

    private void spawnRandomVehicle() {
        if (vehicles.size() > 35) return;

        // 1. Lấy danh sách các đoạn đường thực tế từ CityMap
        List<RoadSegment> segments = cityMap.getRoadSegments();
        if (segments.isEmpty()) return;

        // 2. Chọn ngẫu nhiên 1 con đường để xe xuất hiện
        RoadSegment startRoad = segments.get(rand.nextInt(segments.size()));
        
        // 3. Đặt xe tại điểm đầu của con đường đó (Junction A)
        double startX = startRoad.getJunctionA().getX();
        double startY = startRoad.getJunctionA().getY();

        // 4. Khởi tạo loại xe
        Vehicles v;
        int type = rand.nextInt(3);
        if (type == 0) v = new Car(startX, startY, new NormalDriver());
        else if (type == 1) v = new Ambulance(startX, startY);
        else v = new Bus(startX, startY, new NormalDriver());

    }
    private void keepOnTrack(Vehicles v) { // Thêm kiểu dữ liệu 'Vehicles' vào đây
        // 1. Xác định trục đường mà xe đang đi (dựa trên góc xuất phát của nó)
        // Giả sử xe đi từ 5 hướng về tâm (960, 540)
        double roadAngleRad = Math.toRadians(v.getAngle());
        
        // 2. Tính Vector hướng chuẩn của con đường
        double dirX = Math.cos(roadAngleRad);
        double dirY = Math.sin(roadAngleRad);

        // 3. Logic "Nam châm": Kéo xe về làn đường nếu không có vật cản
        // Chúng ta sẽ kéo xe về phía Lane Offset (cách tim đường 35px)
        // Để đơn giản, nếu xe không trong trạng thái phanh/lách, ta trả nó về quỹ đạo
        if (v.getSpeed() > 3.0) { // Chỉ kéo về khi xe đang chạy ổn định
            // Tùy theo hướng, ta ép tọa độ X hoặc Y dần về đúng làn
            // Đây là bản đơn giản cho các nhánh ngang/dọc:
            if (v.getAngle() == 0 || v.getAngle() == 180) {
                double targetY = 540 + (v.getAngle() == 0 ? 35 : -35);
                v.y += (targetY - v.y) * 0.05; // Kéo từ từ 5% mỗi khung hình
            }
        }
    }
    private void update() {
        // 1. Xóa xe ở biên (dùng cẩn thận để không xóa xe vừa spawn)
        vehicles.removeIf(v -> calculateDistanceToCenter(v) > 1500);

        for (Vehicles v : vehicles) {
            v.updateBehavior();
            
            // Gọi hàm đã sửa tên tham số
            keepOnTrack(v); 
            
            checkTrafficRules(v);
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
            v.move(); 
        }
    }

<<<<<<< HEAD
    /**
     * Hàm phụ trợ tính khoảng cách từ xe đến tâm bản đồ.
     */
    private double calculateDistanceToCenter(Vehicles v) {
        return Math.sqrt(Math.pow(v.x - CENTER_X, 2) + Math.pow(v.y - CENTER_Y, 2));
    }

    // --- GETTERS & SETTERS --- //

    public CityMap getCityMap() {
        return cityMap;
    }

    public List<Vehicles> getVehicles() {
        return vehicles;
    }

    /**
     * Hàm này rất hữu ích cho yêu cầu "Hai chế độ hiển thị GUI" của bạn.
     * Bấm 1 nút trên giao diện, gọi hàm này truyền vào SpriteRenderEngine là đồ họa tự đổi.
     */
    public void setRenderEngine(RenderEngine newRenderer) {
        this.renderer = newRenderer;
    }
=======
    private void render() {
        // Xóa sạch khung hình cũ
        gc.clearRect(0, 0, 1920, 1080); 
        
        // Bước 1: Vẽ bản đồ (Nằm dưới)
        cityMap.render(gc);
        
        // Bước 2: Vẽ tất cả xe (Nằm trên)
        for (Vehicles v : vehicles) {
            v.draw(gc, false, 1.0); 
        }
    }
    private double calculateDistanceToCenter(Vehicles v) {
        return Math.sqrt(Math.pow(v.x - CENTER_X, 2) + Math.pow(v.y - CENTER_Y, 2));
    }
    // Hàm lách (Để riêng ra ngoài)
 // Sửa hàm lách trong TrafficController.java
    private void láchQuaVatCan(Vehicles v, Vehicles obstacle) {
        double lateralForce = 0.8; // Tăng lực lách lên một chút
        double rad = Math.toRadians(v.getAngle());
        
        // Tính Vector vuông góc với hướng đi (Vector Pháp tuyến)
        // Chúng ta sẽ lách sang bên TRÁI của vật cản để tạo thói quen giao thông
        double nx = -Math.sin(rad); 
        double ny = Math.cos(rad);

        // Áp dụng lực lách
        v.x += nx * lateralForce;
        v.y += ny * lateralForce;
        
        // Nhẹ nhàng xoay đầu xe theo hướng lách để nhìn chân thực
        v.setAngle(v.getAngle() + 1.0); // Quay đầu nhẹ sang trái
    }
	private boolean isAhead(Vehicles v, Vehicles other) {
		double rad = Math.toRadians(v.getAngle());
		double dirX = Math.cos(rad);
		double dirY = Math.sin(rad);

		double diffX = other.x - v.x;
		double diffY = other.y - v.y;

		// Tích vô hướng (Dot Product)
		double dot = diffX * dirX + diffY * dirY;
    
		// dot > 0 là phía trước, dist < 120 để giới hạn tầm mắt
		return dot > 0; 
	}
	private double calculateDistance(Vehicles v, Object obj) {
	    double x2, y2;
	    if (obj instanceof Junction) {
	        x2 = ((Junction) obj).getX();
	        y2 = ((Junction) obj).getY();
	    } else {
	        x2 = ((Vehicles) obj).x;
	        y2 = ((Vehicles) obj).y;
	    }
	    return Math.sqrt(Math.pow(v.x - x2, 2) + Math.pow(v.y - y2, 2));
	}
	private void checkTrafficRules(Vehicles v) {
        // --- 1. LOGIC ĐIỀU HƯỚNG TRONG BÙNG BINH (NEW) ---
        for (Junction j : cityMap.getJunctions()) {
            // Chỉ áp dụng logic này nếu Junction là bùng binh (ví dụ check qua name)
            if (!(j instanceof FiveWay)) continue; // FiveWay của chúng ta là bùng binh

            double dist = calculateDistance(v, j);
            double roundaboutRadius = 180; // Bán kính đường tròn bùng binh (từ CityMap)
            double islandRadius = 80;     // Bán kính đảo cỏ ở giữa (từ CityMap)

            // Kiểm tra xem xe đã đi vào vùng vòng xuyến chưa
            if (dist < roundaboutRadius + 30) { 
                v.setInRoundabout(true);
            } else {
                v.setInRoundabout(false);
            }

            // Nếu xe ở trong vùng vòng xuyến và sắp chạm đảo cỏ
            if (v.isInRoundabout() && dist < islandRadius + 40) {
                // Tính toán Vector vuông góc với tâm để ép xe cua tròn
                double dx = v.x - j.getX();
                double dy = v.y - j.getY();
                
                // Vector vuông góc (tiếp tuyến với đường tròn)
                double tx = -dy; 
                double ty = dx;

                // Tính toán góc tiếp tuyến
                double tangentAngle = Math.toDegrees(Math.atan2(ty, tx));
                
                // Ép xe quay theo góc tiếp tuyến này
                v.setAngle(tangentAngle);
                
                // Giảm tốc độ để cua mượt hơn
                v.setSpeed(Math.max(v.getSpeed() * 0.9, 1.8)); 
                
                // Quan trọng: Không check né xe khác khi đang cua gấp để tránh xe bị giật
                // (Có thể thêm né xe trong bùng binh sau, nhưng ưu tiên cua trước)
                return; 
            }
        }
        Vehicles target = null;
        double minSafeDist = 150; // Tầm nhìn xa hơn một chút

        for (Vehicles other : vehicles) {
            if (v == other) continue;
            double d = calculateDistance(v, other);
            
            if (d < minSafeDist && isAhead(v, other)) {
                // ƯU TIÊN 1: Nếu xe phía trước là xe ưu tiên (Ambulance) -> Phải phanh lại ngay
                if (other.isEmergency) {
                    v.setSpeed(0); 
                    return;
                }
                
                // ƯU TIÊN 2: Nếu xe MÌNH là xe thường, nhưng phía sau có xe ưu tiên đang hú còi
                // (Phần này nâng cao, tạm thời tập trung vào việc né xe phía trước)

                if (target == null || d < minSafeDist) {
                    target = other;
                    minSafeDist = d;
                }
            }
        }

        if (target != null) {
            // Nếu xe mình là xe ưu tiên -> Lách quyết liệt để vượt
            if (v.isEmergency) {
                láchQuaVatCan(v, target);
                v.setSpeed(3.0); // Duy trì tốc độ cao khi lách
            } 
            // Nếu xe thường gặp xe thường -> Phanh giữ khoảng cách để chống kẹt
            else {
                if (minSafeDist < 60) {
                    v.setSpeed(0); // Khoảng cách quá gần -> Dừng hẳn để không dính chùm
                } else {
                    // Giảm tốc theo xe phía trước (bám đuôi an toàn)
                    v.setSpeed(target.getSpeed() * 0.9); 
                }
                
                // Nếu bị dừng quá lâu (kẹt xe), thử lách nhẹ để tìm đường thoát
                if (v.getSpeed() < 0.5) {
                    láchQuaVatCan(v, target);
                }
            }
        } else {
            // Đường trống thì tăng tốc về tốc độ chuẩn
            if (v.getSpeed() < 4.0) v.setSpeed(v.getSpeed() + 0.1);
        }
        // --- 2. CHECK ĐÈN GIAO THÔNG (Dữ nguyên logic cũ của bạn) ---
        for (Junction j : cityMap.getJunctions()) {
            double dist = calculateDistance(v, j);
            if (!v.isInRoundabout() && dist < 300 && dist > 50) { // Chỉ check đèn khi ở NGOÀI
                // Giả sử mỗi nhánh có 1 đèn riêng
                int roadIndex = (int)(v.getAngle() / 72) % 5;
                TrafficLights light = j.getLights().get(roadIndex);

                if (!v.isEmergency && light.getCurrentState() == LightConstants.RED && dist < 200) {
                    v.setSpeed(0);
                    return; 
                }
            }
        }
        if (target != null) {
            // Nếu sắp đâm và không thể phanh kịp -> LÁCH
            if (v.isEmergency || v.getSpeed() > 2.5 || minSafeDist < 60) {
                láchQuaVatCan(v, target);
                // Giảm tốc khi lách để nhìn chân thực
                v.setSpeed(Math.max(v.getSpeed() * 0.95, 2.0));
            } else {
                if (minSafeDist < 40) v.setSpeed(0); // Phanh gấp
                else v.setSpeed(target.getSpeed() * 0.85); // Bám đuôi
            }
        } else {
            // Không có vật cản và ở ngoài bùng binh thì tăng tốc dần đều
            if (!v.isInRoundabout() && v.getSpeed() < 4.0) v.setSpeed(v.getSpeed() + 0.1);
        }
    }
    public void startSimulation() {
        new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                // 1. Cập nhật trạng thái đèn giao thông mỗi 1 giây
                if (now - lastUpdate >= 1_000_000_000) {
                    cityMap.updateLights();
                    lastUpdate = now;
                }

                // 2. Tự động sinh xe mới sau mỗi khoảng thời gian SPAWN_INTERVAL
                if (now - lastSpawnTime >= SPAWN_INTERVAL) {
                    spawnRandomVehicle();
                    lastSpawnTime = now;
                }

                // 3. Xử lý logic di chuyển, né nhau, luật lệ
                update();

                // 4. Xóa màn hình và vẽ lại toàn cảnh
                render();
            }
        }.start();
    }
    public CityMap getCityMap() {
        return cityMap;
    }
>>>>>>> e0b8d2c7cfa59c11bfb3bb5e63792ee324e73466
}