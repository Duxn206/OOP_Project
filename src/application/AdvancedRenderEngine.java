// File: AdvancedRenderEngine.java
package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdvancedRenderEngine extends BasicRenderEngine {

    private final Map<String, Image> spriteCache = new HashMap<>();

    public AdvancedRenderEngine(GraphicsContext gc) {
        super(gc); 

        // ĐÃ SỬA: Đường dẫn tương đối chuẩn, gọn gàng, mang sang máy nào cũng chạy được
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
        renderMap(cityMap);  

        double scale = this.currentZoom;
        for (Decoration dec : cityMap.getDecorations()) {
            Image img = spriteCache.get(dec.getType());
            if (img != null) {
                gc.save();
                
                double size = 0;
                if (dec.getType().equals("Tree")) size = 120 * scale;          
                else if (dec.getType().contains("Building")) size = 180 * scale; 
                else if (dec.getType().equals("RoundaboutAsset")) size = 120 * scale;
                
                gc.translate(dec.getX() * scale, dec.getY() * scale);
                gc.drawImage(img, -size / 2, -size / 2, size, size);
                gc.restore();
            }
        }

        renderVehicles(vehicles,selectedVehicle); 
    }

    @Override
    public void renderVehicles(List<Vehicles> vehicles, Vehicles selectedVehicle) {
        double scale = this.currentZoom; 
        for (Vehicles v : vehicles) {
            gc.save();
            
            double centerX = (v.x + v.width / 2) * scale;
            double centerY = (v.y + v.height / 2) * scale;

            gc.translate(centerX, centerY);
            gc.rotate(v.getAngle());

            double l = v.width * scale;  
            double w = v.height * scale; 

            // ========================================================
            // 1. CHUẨN HÓA TÊN XE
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
            // 2. VẼ XE: ĐIỀU CHỈNH KÍCH THƯỚC PHÙ HỢP TỪNG ẢNH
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
            // 3. NHÁY ĐÈN ƯU TIÊN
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
            
            gc.restore();
        }
    }
}