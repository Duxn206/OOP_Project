// File: AdvancedRenderEngine.java
package application.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import java.util.HashMap;
import java.util.Map;
import application.map.Decoration;
import application.map.CityMap;
import application.vehicle.Vehicles;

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

// 🔥 CHỈ CẦN GHI ĐÈ ĐÚNG PHẦN VẼ TRANG TRÍ MÀ LỚP CHA KHÔNG CÓ
    @Override
    protected void renderDecorations(CityMap cityMap, double scale) {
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
    }

@Override
    protected void drawVehicleBody(Vehicles v, double scale) {
        double l = v.width * scale;  
        double w = v.height * scale; 

        // Lấy thẳng tên chuẩn từ xe ("Car", "Bus", "PoliceCar"...)
        String vehicleType = v.getType() != null ? v.getType() : "Car";
        Image sprite = spriteCache.get(vehicleType);

        if (sprite != null) {
            double enlarge = 1.8; 
            if (vehicleType.equals("Car") || vehicleType.equals("PoliceCar")) enlarge = 2.2; 
            else if (vehicleType.equals("Bus")) enlarge = 2.0;
            
            double drawL = l * enlarge;
            double drawW = w * enlarge;
            gc.drawImage(sprite, -drawL / 2, -drawW / 2, drawL, drawW);
        } else {
            // Nếu mất ảnh, nhờ cha vẽ khối vuông đỡ!
            super.drawVehicleBody(v, scale);
        }
    }
}