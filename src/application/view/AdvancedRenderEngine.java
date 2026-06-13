package application.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import java.util.HashMap;
import java.util.Map;
import application.map.Decoration;
import application.map.CityMap;
import application.vehicle.Vehicles;

/**
 * Lớp AdvancedRenderEngine: Công cụ vẽ đồ họa nâng cao.
 * Sử dụng bộ nhớ đệm (Sprite Cache) để lưu trữ hình ảnh và ghi đè phương thức vẽ
 * của BasicRenderEngine nhằm thay thế hình khối (rectangles) bằng ảnh thực tế (sprites).
 */
public class AdvancedRenderEngine extends BasicRenderEngine {

    // Bộ nhớ đệm lưu trữ hình ảnh (Sprite Cache) để tránh việc load lại ảnh liên tục từ ổ cứng
    private final Map<String, Image> spriteCache = new HashMap<>();

    /**
     * Khởi tạo Engine nâng cao: Load toàn bộ tài nguyên hình ảnh (textures & sprites)
     * từ thư mục /asset/.
     */
    public AdvancedRenderEngine(GraphicsContext gc) {
        super(gc); 

        String assetPath = "file:asset/";
        
        // Tải các ảnh phương tiện (Xe, Xe bus, Xe cứu thương...)
        loadSprite("Car", assetPath + "Car.png");
        loadSprite("Bus", assetPath + "Bus.png");
        loadSprite("PoliceCar", assetPath + "Police.png"); 
        loadSprite("FireTruck", assetPath + "FireTruck.png");
        loadSprite("Ambulance", assetPath + "Ambulance.png");
        loadSprite("MotorBike", assetPath + "motorBike.png");
        
        // Tải ảnh trang trí môi trường
        loadSprite("Tree", assetPath + "Tree.png");
        loadSprite("Building1", assetPath + "Building1.png");
        loadSprite("Building2", assetPath + "Building2.png");
        loadSprite("Building3", assetPath + "Building3.png"); 
        loadSprite("RoundaboutAsset", assetPath + "Roundabout.png");
        
        // Cấu hình nền (Grass) và mặt đường (Asphalt) bằng ImagePattern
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

    /**
     * Phương thức helper giúp load hình ảnh an toàn, kiểm tra lỗi trước khi đưa vào cache.
     */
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

    /**
     * Ghi đè phương thức vẽ vật thể trang trí (Cây, Tòa nhà) bằng hình ảnh thực tế.
     * Tự động điều chỉnh kích thước (scale) theo độ zoom của bản đồ.
     */
    @Override
    protected void renderDecorations(CityMap cityMap, double scale) {
        for (Decoration dec : cityMap.getDecorations()) {
            Image img = spriteCache.get(dec.getType());
            if (img != null) {
                gc.save(); // Lưu trạng thái đồ họa để không làm ảnh hưởng các lệnh vẽ sau
                double size = 0;
                // Định nghĩa kích thước hiển thị dựa trên loại vật thể
                if (dec.getType().equals("Tree")) size = 120 * scale;          
                else if (dec.getType().contains("Building")) size = 180 * scale; 
                
                gc.translate(dec.getX() * scale, dec.getY() * scale);
                gc.drawImage(img, -size / 2, -size / 2, size, size);
                gc.restore(); // Khôi phục trạng thái đồ họa
            }
        }
    }

    /**
     * Ghi đè phương thức vẽ thân xe.
     * Sử dụng ảnh sprite thay vì khối hình chữ nhật của BasicRenderEngine.
     * Nếu không tìm thấy ảnh, gọi `super.drawVehicleBody` để vẽ khối fallback.
     */
    @Override
    protected void drawVehicleBody(Vehicles v, double scale) {
        double l = v.width * scale;
        double w = v.height * scale;
        
        String vehicleType = v.getType() != null ? v.getType() : "Car";
        Image sprite = spriteCache.get(vehicleType);
        
        if (sprite != null) {
            //  Lấy hệ số phóng to (enlarge) chuẩn từ VehicleConfig
            double enlarge = v.config.spriteEnlarge; 
            
            double drawL = l * enlarge;
            double drawW = w * enlarge;
            gc.drawImage(sprite, -drawL / 2, -drawW / 2, drawL, drawW);
        } else {
            super.drawVehicleBody(v, scale);
        }
    }
}