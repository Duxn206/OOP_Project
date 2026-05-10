package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {

    // Biến quản lý Camera (Zoom) ở View
    private double currentZoom = 0.45;

    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setTitle("Mô phỏng Giao thông Đô thị - Smart City");

            // Canvas đủ lớn để chứa toàn bộ bản đồ
            Canvas canvas = new Canvas(5000, 4000);
            GraphicsContext gc = canvas.getGraphicsContext2D();

            Group root = new Group(canvas);
            ScrollPane scrollPane = new ScrollPane(root);
            scrollPane.setPannable(true);           // kéo chuột giữa để pan
            scrollPane.setFitToWidth(false);
            scrollPane.setFitToHeight(false);
            scrollPane.setStyle("-fx-background: #1a2a1a;"); 

            // ========================================================
            // KHỞI TẠO MVC (Model - View - Controller)
            // ========================================================
            // 1. Tạo View (Engine vẽ hình)
            BasicRenderEngine basicRenderer = new BasicRenderEngine(gc);
            basicRenderer.setZoom(currentZoom);

            // 2. Tạo Controller (Điều phối game, truyền View vào)
            TrafficController controller = new TrafficController(basicRenderer);

            // ========================================================
            // GIAO DIỆN NÚT BẤM (UI CONTROLS)
            // ========================================================
            Label hint = new Label("↑ / ↓ : Zoom  |  Giữ chuột giữa : Kéo thả (Pan)");
            hint.setStyle("-fx-text-fill: #ecf0f1; -fx-background-color: rgba(0,0,0,0.6); -fx-padding: 6 12; -fx-font-size: 14; -fx-background-radius: 5;");

            // Nút bấm thực hiện yêu cầu "Đổi 2 chế độ hiển thị" của đề bài
            Button btnToggleRender = new Button("Chuyển sang Graphic Mode");
            btnToggleRender.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 5; cursor: hand;");
            
            btnToggleRender.setOnAction(e -> {
                if (btnToggleRender.getText().contains("Graphic")) {
                    btnToggleRender.setText("Chuyển về Basic Mode");
                    btnToggleRender.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 5; cursor: hand;");
                    
                    // TODO: Sau này bạn tạo SpriteRenderEngine thì gỡ comment dòng dưới:
                    // controller.setRenderEngine(new SpriteRenderEngine(gc));
                    
                } else {
                    btnToggleRender.setText("Chuyển sang Graphic Mode");
                    btnToggleRender.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 5; cursor: hand;");
                    
                    // Chuyển lại về chế độ vẽ hình hộp
                    controller.setRenderEngine(basicRenderer);
                }
            });

            // Gói nhãn và nút bấm vào HBox
            HBox topPanel = new HBox(20, hint, btnToggleRender);
            topPanel.setAlignment(Pos.CENTER_LEFT); // Căn trái nội dung bên trong HBox
            
            // Không set padding ở HBox nữa để tránh bị phình to, chuyển padding sang StackPane Margin
            
            StackPane overlay = new StackPane(scrollPane, topPanel);
            
            // Đưa toàn bộ thanh UI lên góc TRÊN CÙNG BÊN TRÁI
            StackPane.setAlignment(topPanel, Pos.TOP_LEFT); 
            // Thêm Margin để UI cách mép màn hình 20 pixel cho đẹp mắt
            StackPane.setMargin(topPanel, new Insets(20));

            Scene scene = new Scene(overlay, 1300, 900);
            scene.setFill(Color.web("#1a2a1a"));

            // ========================================================
            // XỬ LÝ SỰ KIỆN ZOOM (Truyền lệnh cho RenderEngine)
            // ========================================================
            canvas.setFocusTraversable(true);
            canvas.requestFocus();
            
            // Zoom bằng phím mũi tên
            scene.setOnKeyPressed(e -> {
                switch (e.getCode()) {
                    case UP:   changeZoom(basicRenderer, 0.05); break;
                    case DOWN: changeZoom(basicRenderer, -0.05); break;
                    default:   break;
                }
            });

            // Zoom bằng con lăn chuột
            scene.addEventFilter(ScrollEvent.SCROLL, ev -> {
                if (ev.getDeltaY() > 0) changeZoom(basicRenderer, 0.05);
                else                    changeZoom(basicRenderer, -0.05);
                ev.consume();
            });

            // Bắt đầu vòng lặp Game
            controller.startSimulation();

            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Hàm tính toán giới hạn Zoom và gửi thông số cho Renderer
     */
    private void changeZoom(BasicRenderEngine renderer, double delta) {
        currentZoom = Math.max(0.20, Math.min(currentZoom + delta, 2.50));
        renderer.setZoom(currentZoom);
    }

    public static void main(String[] args) {
        launch(args);
    }
}