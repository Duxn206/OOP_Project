package application;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setTitle("First Project _ Demo");

            // 1. Tạo Canvas để vẽ (Kích thước 1200x800 hoặc tùy bạn)
            Group root = new Group();
            Scene scene = new Scene(root, 1200, 800);
            Canvas canvas = new Canvas(1980, 1080);
            GraphicsContext gc = canvas.getGraphicsContext2D();
            root.getChildren().add(canvas);

            // 2. Khởi tạo bộ điều khiển giao thông
            TrafficController controller = new TrafficController(gc);

            // 3. Bắt đầu mô phỏng (Chạy vòng lặp AnimationTimer)
            controller.startSimulation();

            // 4. Xử lý sự kiện bàn phím (Nếu bạn muốn nhấn phím để Zoom)
            scene.setOnKeyPressed(e -> {
                switch (e.getCode()) {
                    case UP: // Nhấn mũi tên lên để Phóng to
                        // Bạn có thể gọi controller.getZoomManager().zoomIn();
                        break;
                    case DOWN: // Nhấn mũi tên xuống để Thu nhỏ
                        break;
                    default:
                        break;
                }
            });

            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}