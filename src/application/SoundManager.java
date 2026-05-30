package application;

import javafx.scene.media.AudioClip;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    // Kho chứa sẵn các đối tượng âm thanh đã được nạp thành công
    private static final Map<String, AudioClip> soundMap = new HashMap<>();

    // Hàm này phải được gọi DUY NHẤT 1 LẦN khi vừa bật app
    public static void loadAllSounds() {
        System.out.println("=== BẮT ĐẦU NẠP TÀI NGUYÊN ÂM THANH CHUẨN ===");
        
        String[][] soundFiles = {
            {"Car", "car_engine.wav"},
            {"Bus", "bus_engine.wav"},
            {"MotorBike", "motorbike.wav"},
            {"Ambulance", "ambulance.wav"},
            {"FireTruck", "firetruck.wav"},
            {"PoliceCar", "police.wav"},
            {"Default", "generic_engine.wav"}
        };

        for (String[] pair : soundFiles) {
            String vehicleType = pair[0];
            String fileName = pair[1];
            
            try {
                // ĐƯỜNG DẪN CHUẨN: Vì thư mục resources đã là Source Folder, 
            	java.net.URL resource = SoundManager.class.getResource("/sounds/" + fileName);

                
                if (resource != null) {
                    // Chuyển URL thành chuỗi External Form để AudioClip nạp vào RAM
                    AudioClip clip = new AudioClip(resource.toExternalForm());
                    clip.setCycleCount(AudioClip.INDEFINITE);
                    
                    soundMap.put(vehicleType, clip);
                    System.out.println("-> Nạp thành công: " + vehicleType);
                } else {
                    System.out.println("-> [THẤT BẠI] Không tìm thấy file trong bộ cài: /sounds/" + fileName);
                }
            } catch (Exception e) {
                System.out.println("-> [LỖI] File " + fileName + " lỗi định dạng: " + e.getMessage());
            }
        }
        System.out.println("=== HOÀN TẤT NẠP ÂM THANH ===");
    }
 // Thêm hàm này vào cuối file SoundManager.java, trước dấu } đóng class
    public static AudioClip getSound(String vehicleType) {
        // Nếu tìm thấy loại xe thì trả về, không thì trả về âm thanh Default chống crash
        return soundMap.getOrDefault(vehicleType, soundMap.get("Default"));
    }    
}