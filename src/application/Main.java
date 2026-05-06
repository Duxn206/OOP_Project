package application;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setTitle("Mô phỏng Giao thông – Bản đồ liên thông");

            // Canvas đủ lớn để chứa toàn bộ bản đồ ở mức zoom cao nhất
            Canvas canvas = new Canvas(5000, 4000);
            GraphicsContext gc = canvas.getGraphicsContext2D();

            Group root = new Group(canvas);
            ScrollPane scrollPane = new ScrollPane(root);
            scrollPane.setPannable(true);           // kéo chuột giữa để pan
            scrollPane.setFitToWidth(false);
            scrollPane.setFitToHeight(false);
            scrollPane.setStyle("-fx-background: #1a2a1a;"); // viền xanh lá tối

            // Nhãn hướng dẫn (↑↓ zoom, chuột giữa pan)
            Label hint = new Label("↑ / ↓  –  Zoom in/out      Giữ chuột giữa  –  Pan");
            hint.setStyle("-fx-text-fill: #ecf0f1; -fx-background-color: rgba(0,0,0,0.5);"
                    + "-fx-padding: 4 10; -fx-font-size: 13;");

            StackPane overlay = new StackPane(scrollPane, hint);
            StackPane.setAlignment(hint, javafx.geometry.Pos.BOTTOM_CENTER);

            Scene scene = new Scene(overlay, 1300, 900);
            scene.setFill(Color.web("#1a2a1a"));

            // Khởi tạo controller (nó tự tạo CityMap bên trong)
            TrafficController controller = new TrafficController(gc);

            // Bắt phím ↑↓ để zoom
            canvas.setFocusTraversable(true);
            canvas.requestFocus();
            scene.setOnKeyPressed(e -> {
                double z = controller.getCityMap().getZoom();
                switch (e.getCode()) {
                    case UP:   controller.getCityMap().setZoom(z + 0.05); break;
                    case DOWN: controller.getCityMap().setZoom(z - 0.05); break;
                    default:   break;
                }
            });

            // Cuộn chuột cũng zoom được (tiện hơn)
            scene.addEventFilter(ScrollEvent.SCROLL, ev -> {
                double z = controller.getCityMap().getZoom();
                if (ev.getDeltaY() > 0) controller.getCityMap().setZoom(z + 0.05);
                else                    controller.getCityMap().setZoom(z - 0.05);
                ev.consume();
            });

            controller.startSimulation();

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
