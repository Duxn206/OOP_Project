package application.vehicle;

import javafx.scene.paint.Color;

public enum VehicleConfig {
    // (TypeName, Length, Width, Speed, Color, Audio, SpriteEnlarge, isEmergency)
    CAR("Car", 32, 19, 3.0, Color.GREEN, "car_engine.wav", 1.7, false),
    BUS("Bus", 50, 19, 2.5, Color.ORANGE, "bus_engine.wav", 1.7, false),
    MOTORBIKE("MotorBike", 30, 19, 3.0, Color.YELLOW, "motorbike.wav", 1.7, false),
    POLICE("PoliceCar", 34, 19, 3.5, Color.DARKBLUE, "police.wav", 1.7, true),
    AMBULANCE("Ambulance", 38, 19, 3.5, Color.WHITE, "ambulance.wav", 1.7, true),
    FIRE_TRUCK("FireTruck", 45, 19, 3.5, Color.FIREBRICK, "firetruck.wav", 1.7, true);

    public final String typeName;
    public final int width;    // Chiều dài xe
    public final int height;   // Chiều rộng xe (Ngang làn đường)
    public final double baseSpeed;
    public final Color color;           
    public final String audioFile;      
    public final double spriteEnlarge;  // Hệ số phóng to ảnh
    public final boolean isEmergency;

    VehicleConfig(String typeName, int width, int height, double baseSpeed, Color color, String audioFile, double spriteEnlarge, boolean isEmergency) {
        this.typeName = typeName;
        this.width = width;
        this.height = height;
        this.baseSpeed = baseSpeed;
        this.color = color;
        this.audioFile = audioFile;
        this.spriteEnlarge = spriteEnlarge;
        this.isEmergency = isEmergency;
    }

    public static VehicleConfig fromString(String type) {
        for (VehicleConfig config : values()) {
            if (config.typeName.equals(type)) return config;
        }
        return CAR; 
    }
}