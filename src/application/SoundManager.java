package application;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    // Lưu trữ đối tượng đĩa Media gốc
    private static final Map<String, Media> soundMedia = new HashMap<>();

    public static void loadAllSounds() {
        String[][] soundFiles = {
            {"Car", "car_engine.wav"}, {"Bus", "bus_engine.wav"}, {"MotorBike", "motorbike.wav"},
            {"Ambulance", "ambulance.wav"}, {"FireTruck", "firetruck.wav"}, {"PoliceCar", "police.wav"},
            {"Default", "generic_engine.wav"}
        };
        for (String[] pair : soundFiles) {
            try {
                java.net.URL resource = SoundManager.class.getResource("/sounds/" + pair[1]);
                if (resource != null) {
                    // Đưa đĩa CD vào bộ nhớ
                    soundMedia.put(pair[0], new Media(resource.toExternalForm()));
                }
            } catch (Exception e) {}
        }
    }

    // 🔥 HÀM MỚI: Đúc cho mỗi xe một MediaPlayer riêng biệt, không ai đụng ai!
    public static MediaPlayer getMediaPlayer(String vehicleType) {
        Media media = soundMedia.getOrDefault(vehicleType, soundMedia.get("Default"));
        if (media != null) {
            MediaPlayer player = new MediaPlayer(media);
            player.setCycleCount(MediaPlayer.INDEFINITE); // Cho phát lặp đi lặp lại
            return player;
        }
        return null;
    }
}