package application;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.util.HashMap;
import java.util.Map;
import application.vehicle.VehicleConfig;
/**
 * Lớp SoundManager đóng vai trò là "Kho lưu trữ âm thanh" trung tâm.
 * Nó đảm bảo rằng các file âm thanh chỉ được tải vào bộ nhớ 1 lần (Singleton pattern cho Media),
 * sau đó được chia sẻ cho các đối tượng xe.
 */
public class SoundManager {
    
    // Map lưu trữ đối tượng Media gốc 
    private static final Map<String, Media> soundMedia = new HashMap<>();

    /**
     * Tải toàn bộ file âm thanh từ thư mục tài nguyên (/sounds/) vào bộ nhớ.
     */
public static void loadAllSounds() {
    // Duyệt qua tất cả các loại xe có trong VehicleConfig
    for (VehicleConfig vc : VehicleConfig.values()) {
        try {
            java.net.URL resource = SoundManager.class.getResource("/sounds/" + vc.audioFile);
            if (resource != null) {
                // Tạo Media và gán key là typeName của xe
                soundMedia.put(vc.typeName, new Media(resource.toExternalForm()));
            }
        } catch (Exception e) {
            System.out.println("❌ Lỗi âm thanh xe: " + vc.typeName);
        }
    }
    
    // Tải thêm file âm thanh mặc định (nếu cần)
    try {
        java.net.URL defRes = SoundManager.class.getResource("/sounds/generic_engine.wav");
        if (defRes != null) soundMedia.put("Default", new Media(defRes.toExternalForm()));
    } catch (Exception e) {}
}

    public static MediaPlayer getMediaPlayer(String vehicleType) {
        // Tìm Media gốc đã load; nếu không có thì dùng file mặc định
        Media media = soundMedia.getOrDefault(vehicleType, soundMedia.get("Default"));
        
        if (media != null) {
            // Tạo một trình phát riêng biệt cho xe
            MediaPlayer player = new MediaPlayer(media);
            
            // Thiết lập chế độ phát lặp vô tận (động cơ xe chạy liên tục)
            player.setCycleCount(MediaPlayer.INDEFINITE); 
            
            return player;
        }
        return null; // Trả về null nếu hệ thống không có file âm thanh nào
    }
}