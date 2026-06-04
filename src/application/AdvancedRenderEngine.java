// File: AdvancedRenderEngine.java
package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdvancedRenderEngine extends BasicRenderEngine {

    private final Map<String, Image> spriteCache = new HashMap<>();

    public AdvancedRenderEngine(GraphicsContext gc) {
        super(gc); 

        String assetPath = "file:asset/";
        
        loadSprite("Car", assetPath + "Car.png");
        loadSprite("Bus", assetPath + "Bus.png");
        loadSprite("PoliceCar", assetPath + "Police.png"); 
        loadSprite("FireTruck", assetPath + "FireTruck.png");
        loadSprite("Ambulance", assetPath + "Ambulance.png");
        loadSprite("MotorBike", assetPath + "motorBike.png");
        
        loadSprite("Tree", assetPath + "Tree.png");
        loadSprite("Building1", assetPath + "Building1.png");
        loadSprite("Building2", assetPath + "Building2.png");
        loadSprite("Building3", assetPath + "Building3.png"); 
        loadSprite("RoundaboutAsset", assetPath + "Roundabout.png");
        
        try {
            Image grassImg = new Image(assetPath + "Grass.png");
            if (!grassImg.isError()) {
                this.backgroundPaint = new ImagePattern(grassImg, 0, 0, 150, 150, false);
            }

            Image roadImg = new Image(assetPath + "Asphalt.png");
            if (!roadImg.isError()) {
                this.roadPaint = new ImagePattern(roadImg, 0, 0, 100, 100, false);
            }
        } catch (Exception e) {
            System.out.println("❌ Không tìm thấy file ảnh vân môi trường!");
        }
    }

    private void loadSprite(String key, String path) {
        try {
            Image img = new Image(path);
            if (!img.isError()) {
                spriteCache.put(key, img);
            } else {
                System.out.println("❌ Lỗi load ảnh: " + path);
            }
        } catch (Exception e) {
            System.out.println("❌ Không tìm thấy tệp: " + path);
        }
    }

    @Override
    public void renderAll(CityMap cityMap, List<Vehicles> vehicles, Vehicles selectedVehicle) {
        clearScreen();       
        
        // 1. Vẽ nền cỏ
        gc.setFill(backgroundPaint);
        gc.fillRect(0, 0, 5000 * currentZoom, 4000 * currentZoom);

        // Vẽ đồ trang trí
        double scale = this.currentZoom;
        for (Decoration dec : cityMap.getDecorations()) {
            Image img = spriteCache.get(dec.getType());
            if (img != null) {
                gc.save();
                double size = 0;
                if (dec.getType().equals("Tree")) size = 120 * scale;          
                else if (dec.getType().contains("Building")) size = 180 * scale; 
                gc.translate(dec.getX() * scale, dec.getY() * scale);
                gc.drawImage(img, -size / 2, -size / 2, size, size);
                gc.restore();
            }
        }

        // Lấy đoạn đường chứa cầu vượt
        List<RoadSegment> overpassRoads = new ArrayList<>();
        if (cityMap.getRoadSegments() != null) {
            for (RoadSegment seg : cityMap.getRoadSegments()) {
                if (seg.getStartY() == 1000 && seg.getEndY() == 1000 && Math.min(seg.getStartX(), seg.getEndX()) >= 2500) {
                    overpassRoads.add(seg);
                }
            }
        }

        // Phân loại Xe: Chỉ xe ngang vào sát vùng giao cắt mới bay lên
        List<Vehicles> groundVehicles = new ArrayList<>();
        List<Vehicles> overpassVehicles = new ArrayList<>();
        for (Vehicles v : vehicles) {
            Junction start = v.getStartJunction();
            Junction end = v.getTargetJunction();
            boolean isHorizontalOverpassRoute = (start != null && end != null && start.getY() == 1000 && end.getY() == 1000 && Math.min(start.getX(), end.getX()) >= 2500);
            
            // 🔥 ĐÃ FIX
            if (isHorizontalOverpassRoute && v.x >= 3300 && v.x <= 3700) {
                overpassVehicles.add(v);
            } else {
                groundVehicles.add(v);
            }
        }

        // 2. VẼ TẦNG 1: Đường mặt đất + Ngã tư
        if (cityMap.getRoadSegments() != null) {
            for (RoadSegment seg : cityMap.getRoadSegments()) super.renderRoadSegment(seg, scale);
        }
        if (cityMap.getJunctions() != null) {
            for (Junction j : cityMap.getJunctions()) super.renderJunction(j, scale);
        }

        // 3. VẼ TẦNG 1: Xe mặt đất (nằm dưới gầm cầu & chờ đèn đỏ)
        renderVehicles(groundVehicles, selectedVehicle);

        // 4. VẼ TẦNG 2: "Bản vá" cầu vượt (Clipping Mask 400px)
        gc.save();
        gc.beginPath();
        gc.rect(3300 * scale, 0, 400 * scale, 4000 * scale);
        gc.clip();
        for (RoadSegment seg : overpassRoads) super.renderRoadSegment(seg, scale);
        gc.restore();

        // 5. VẼ TẦNG 2: Xe đi trên cầu
        renderVehicles(overpassVehicles, selectedVehicle);
    }

    @Override
    public void renderVehicles(List<Vehicles> vehicles, Vehicles selectedVehicle) {
        double scale = this.currentZoom; 
        for (Vehicles v : vehicles) {
            gc.save();
            
            double centerX = v.x * scale;
            double centerY = v.y * scale;

            gc.translate(centerX, centerY);
            gc.rotate(v.getAngle());
         // ========================================================
         // VÒNG XANH DƯƠNG CHO XE MỚI SPAWN
         // ========================================================
            if (v.isNewlySpawned()) {
                double alpha = (Math.sin(System.currentTimeMillis() / 100.0) + 1.0) / 2.0; 
                gc.setGlobalAlpha(alpha); 
                
                gc.setStroke(Color.CYAN); 
                gc.setLineWidth(3 * scale);
                double haloSize = Math.max(v.width, v.height) * scale + (15 * scale); 
                gc.strokeOval(-haloSize / 2, -haloSize / 2, haloSize, haloSize);
                
                gc.setGlobalAlpha(1.0); 
            }
         // ========================================================
         // VÒNG XANH LÁ CHO XE ĐANG CHỌN
         // ========================================================
         if (v == selectedVehicle) {
             double alpha = (Math.sin(System.currentTimeMillis() / 200.0) + 1.0) / 2.0;

             gc.setGlobalAlpha(alpha);
             gc.setStroke(Color.LIME);
             gc.setLineWidth(12 * scale);

             double haloSize = Math.max(v.width, v.height) * scale + 20;

             gc.strokeOval(-haloSize / 2, -haloSize / 2, haloSize, haloSize);
             gc.setGlobalAlpha(1.0);
         }
         
            double l = v.width * scale;  
            double w = v.height * scale; 

            // ========================================================
            // CHUẨN HÓA TÊN XE
            // ========================================================
            String vehicleType = v.getType(); 
            if (vehicleType == null) vehicleType = "Car";
            
            vehicleType = vehicleType.trim();
            String normalizedType = "Car"; 
            
            if (vehicleType.equalsIgnoreCase("car")) normalizedType = "Car";
            else if (vehicleType.equalsIgnoreCase("bus")) normalizedType = "Bus";
            else if (vehicleType.equalsIgnoreCase("policecar") || vehicleType.equalsIgnoreCase("police")) normalizedType = "PoliceCar";
            else if (vehicleType.equalsIgnoreCase("firetruck")) normalizedType = "FireTruck";
            else if (vehicleType.equalsIgnoreCase("ambulance")) normalizedType = "Ambulance";
            else if (vehicleType.equalsIgnoreCase("motorbike")) normalizedType = "MotorBike";
            else normalizedType = vehicleType;

            Image sprite = spriteCache.get(normalizedType);

            // ========================================================
            // VẼ XE
            // ========================================================
            if (sprite != null) {
                double enlarge = 1.8; 
                
                if (normalizedType.equals("Car") || normalizedType.equals("PoliceCar")) {
                    enlarge = 2.2; 
                } else if (normalizedType.equals("Bus")) {
                    enlarge = 2.0;
                }

                double drawL = l * enlarge;
                double drawW = w * enlarge;

                gc.drawImage(sprite, -drawL / 2, -drawW / 2, drawL, drawW);
                
            } else {
                if (normalizedType.equals("PoliceCar")) gc.setFill(Color.BLUE);
                else if (normalizedType.equals("FireTruck")) gc.setFill(Color.RED);
                else if (normalizedType.equals("Ambulance")) gc.setFill(Color.WHITE);
                else if (normalizedType.equals("Bus")) gc.setFill(Color.ORANGE);
                else gc.setFill(Color.DARKCYAN); 
                
                gc.fillRect(-l / 2, -w / 2, l, w);
            }

            // ========================================================
            // NHÁY ĐÈN ƯU TIÊN
            // ========================================================
            if (v.isEmergency) {
                if (normalizedType.equals("PoliceCar")) {
                    gc.setFill(System.currentTimeMillis() % 400 < 200 ? Color.RED : Color.BLUE);
                } else if (normalizedType.equals("FireTruck")) {
                    gc.setFill(System.currentTimeMillis() % 400 < 200 ? Color.RED : Color.YELLOW);
                } else if (normalizedType.equals("Ambulance")) {
                    gc.setFill(System.currentTimeMillis() % 400 < 200 ? Color.RED : Color.WHITE);
                }
                double lightSize = 5 * scale;
                gc.fillOval(-l/4, -w/4, lightSize, lightSize);
                gc.fillOval(-l/4, w/4 - lightSize, lightSize, lightSize); 
            }
            
            gc.restore(); // Khôi phục trạng thái để vẽ Text không bị xoay

            // ========================================================
            // 🔥 ĐÃ KHÔI PHỤC: VẼ NHÃN TÊN XE LÊN GRAPHIC MODE
            // ========================================================
            double textX = v.x * scale;
            double textY = (v.y * scale) - 12;

            gc.setFill(Color.WHITE);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(0.7);

            gc.setFont(javafx.scene.text.Font.font(30 * scale));

            String label = "#" + v.getVehicleId() + " " + v.getType();

            gc.strokeText(label, textX, textY);
            gc.fillText(label, textX, textY);
        }
    }
}