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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox; 
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import java.util.List;

import application.vehicle.Vehicles;
import application.view.AdvancedRenderEngine;
import application.view.BasicRenderEngine;
import application.view.RenderEngine;

/**
 * Lớp điều khiển chính (Entry Point) của ứng dụng mô phỏng giao thông.
 * Nhiệm vụ: Khởi tạo các thành phần giao diện (UI), thiết lập Model-View-Controller,
 * và điều phối vòng lặp chạy mô phỏng (AnimationTimer).
 */
public class Main extends Application {

    // Hệ số Zoom mặc định; thay đổi sẽ làm Canvas phóng to/thu nhỏ tương ứng
    private double currentZoom = 0.45;
    
    // Engine hiển thị: Basic (vẽ 2D thuần) hoặc Advanced (vẽ hình ảnh/sprite)
    private RenderEngine currentRenderer;
    
    // Chế độ hiển thị đèn giao thông: 0-Đầy đủ, 1-Ẩn, 2-Chỉ hiển thị khi sắp hết thời gian
    private int lightMode = 0;

    // Lưu xe người dùng đang chọn để thực hiện thao tác (Đổi driver, Mute âm thanh)
    private Vehicles currentlySelectedVehicle = null;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Tải toàn bộ tài nguyên âm thanh trước khi giao diện hiện ra
            SoundManager.loadAllSounds();
            primaryStage.setTitle("Mô phỏng Giao thông Đô thị - Smart City");

            // Tạo khung vẽ Canvas với kích thước cố định (5000x4000)
            Canvas canvas = new Canvas(5000, 4000);
            GraphicsContext gc = canvas.getGraphicsContext2D();

            // Nhóm Canvas vào Group rồi đặt vào ScrollPane để hỗ trợ cuộn và kéo thả (Panning)
            Group root = new Group(canvas);
            ScrollPane scrollPane = new ScrollPane(root);
            scrollPane.setPannable(true);            
            scrollPane.setFitToWidth(false);
            scrollPane.setFitToHeight(false);
            scrollPane.setStyle("-fx-background: #1a2a1a;"); 

            // Khởi tạo các đối tượng Engine để chuyển đổi giữa Basic/Advanced
            BasicRenderEngine basicRenderer = new BasicRenderEngine(gc);
            AdvancedRenderEngine advancedRenderer = new AdvancedRenderEngine(gc);

            currentRenderer = basicRenderer;
            currentRenderer.setZoom(currentZoom);

            // TrafficController đảm nhận vai trò kết nối logic xe/đèn và engine vẽ
            TrafficController controller = new TrafficController(currentRenderer);
            
            // Danh sách hiển thị xe hiện có trong mô phỏng
            ListView<Vehicles> vehicleList = new ListView<>();
            
            // 🔥 XỬ LÝ SỰ KIỆN: Click vào ListView để chọn xe
            vehicleList.setOnMouseClicked(e -> {
                Vehicles clickedVehicle = vehicleList.getSelectionModel().getSelectedItem();
                if (clickedVehicle != null) {
                    // Logic chọn/bỏ chọn (Toggle): Bấm lần 2 vào cùng 1 xe sẽ bỏ chọn
                    if (clickedVehicle == currentlySelectedVehicle) {
                        currentlySelectedVehicle = null;
                        controller.selectVehicleByObject(null);
                        vehicleList.getSelectionModel().clearSelection();
                    } else {
                        currentlySelectedVehicle = clickedVehicle;
                        controller.selectVehicleByObject(clickedVehicle);
                    }
                }
                canvas.requestFocus(); // Trả tiêu điểm về Canvas để nhận phím tắt
            });

            // Định dạng hiển thị item trong ListView
            vehicleList.setPrefWidth(220);
            vehicleList.setPrefHeight(250);
            vehicleList.setCellFactory(lv -> new ListCell<Vehicles>() {
                @Override
                protected void updateItem(Vehicles item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        // Hiển thị trạng thái âm thanh và chế độ lái xe
                        String soundStatus = item.isMuted() ? "🔇 Muted" : "🔊 Playing";
                        setText(item.getDisplayName() 
                                + " | " + item.getDriverMode() 
                                + " | " + soundStatus);
                    }
                }
            });
            
            // 🔥 XỬ LÝ SỰ KIỆN: Click trực tiếp trên Canvas (bản đồ)
            canvas.setOnMouseClicked(event -> {
                double zoom = currentZoom; 
                double clickX = event.getX() / zoom;
                double clickY = event.getY() / zoom;

                // Hỏi Controller xem tại vị trí (x,y) này có xe không
                Vehicles closestVehicle = controller.getVehicleAt(clickX, clickY);

                if (closestVehicle != null) {
                    // Đồng bộ việc chọn xe giữa Canvas và ListView
                    if (closestVehicle == currentlySelectedVehicle) {
                        currentlySelectedVehicle = null;
                        controller.selectVehicleByObject(null);
                        vehicleList.getSelectionModel().clearSelection();
                    } else {
                        currentlySelectedVehicle = closestVehicle;
                        controller.selectVehicleByObject(closestVehicle);
                        vehicleList.getSelectionModel().select(closestVehicle);
                        vehicleList.scrollTo(closestVehicle); 
                    }
                } else {
                    currentlySelectedVehicle = null;
                    controller.selectVehicleByObject(null);
                    vehicleList.getSelectionModel().clearSelection();
                }
            });
            
            // ========================================================
            // THIẾT LẬP GIAO DIỆN (UI CONTROLS)
            // ========================================================
            Label hint = new Label("↑ / ↓ : Zoom  |  Giữ chuột giữa : Kéo thả (Pan)");
            hint.setStyle("-fx-text-fill: white; -fx-background-color: rgba(0, 0, 0, 0.7); -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px;");

            // Nút chuyển đổi Render Engine
            Button btnToggleRender = new Button("Chuyển sang Graphic Mode");
            btnToggleRender.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand;");
            btnToggleRender.setOnAction(e -> {
                if (btnToggleRender.getText().contains("Graphic")) {
                    btnToggleRender.setText("Chuyển về Basic Mode");
                    btnToggleRender.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand;");
                    currentRenderer = advancedRenderer;
                } else {
                    btnToggleRender.setText("Chuyển sang Graphic Mode");
                    btnToggleRender.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand;");
                    currentRenderer = basicRenderer;
                }
                currentRenderer.setZoom(currentZoom);
                controller.setRenderEngine(currentRenderer);
                canvas.requestFocus();
            });

            // Nút điều khiển chế độ hiển thị đèn
            Button btnToggleLight = new Button("Đèn: Đếm Số Đầy Đủ");
            btnToggleLight.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand;");
            btnToggleLight.setOnAction(e -> {
                lightMode = (lightMode + 1) % 3; 
                switch (lightMode) {
                    case 0: btnToggleLight.setText("Đèn: Đếm Số Đầy Đủ"); controller.changeLightDisplayMode(0); break;
                    case 1: btnToggleLight.setText("Đèn: Ẩn Số Giây"); controller.changeLightDisplayMode(1); break;
                    case 2: btnToggleLight.setText("Đèn: Chỉ Đếm Khi < 10s"); controller.changeLightDisplayMode(2); break;
                }
                canvas.requestFocus(); 
            });

            // Nút tạo xe (Spawn xe ngẫu nhiên)
            Button btnSpawn = new Button("Spawn Xe Mới");
            btnSpawn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand;");
            btnSpawn.setOnAction(e -> { controller.spawnRandomVehicle(); canvas.requestFocus(); });
            
            // Nút thay đổi chiến lược lái (Normal vs Aggressive)
            Button btnToggleDriver = new Button("Đổi Driver");
            btnToggleDriver.setStyle("-fx-background-color:#9b59b6; -fx-text-fill:white; -fx-font-weight:bold; -fx-padding:8 12; -fx-background-radius:6;");
            btnToggleDriver.setOnAction(e -> {
                if (currentlySelectedVehicle != null) {
                    currentlySelectedVehicle.toggleDrivingMode();
                    vehicleList.refresh();
                }
                canvas.requestFocus();
            });

            // Nút bật/tắt âm thanh (Mute/Unmute)
            Button btnToggleMute = new Button("Mute / Unmute");
            btnToggleMute.setStyle("-fx-background-color:#e67e22; -fx-text-fill:white; -fx-font-weight:bold; -fx-padding:8 12; -fx-background-radius:6; -fx-cursor:hand;");
            btnToggleMute.setOnAction(e -> {
                if (currentlySelectedVehicle != null) {
                    currentlySelectedVehicle.toggleMute();
                    vehicleList.refresh(); 
                }
            });

            // Bố cục các thành phần UI (VBox, HBox, StackPane)
            VBox uiContainer = new VBox(8, hint, btnToggleRender, btnToggleLight, btnSpawn);  
            uiContainer.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE); 

            javafx.scene.layout.HBox driverActionButtons = new javafx.scene.layout.HBox(10, btnToggleDriver, btnToggleMute);
            driverActionButtons.setAlignment(Pos.CENTER);

            VBox driverPanel = new VBox(8, vehicleList, driverActionButtons);
            driverPanel.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
                    
            StackPane overlay = new StackPane(scrollPane, uiContainer, driverPanel);
            StackPane.setAlignment(uiContainer, Pos.TOP_LEFT); 
            StackPane.setMargin(uiContainer, new Insets(15)); 
            StackPane.setAlignment(driverPanel, Pos.TOP_RIGHT);
            StackPane.setMargin(driverPanel, new Insets(15));
            
            Scene scene = new Scene(overlay, 1300, 900);
            scene.setFill(Color.web("#1a2a1a"));

            canvas.setFocusTraversable(true);
            canvas.requestFocus();
            
            // 🔥 SỰ KIỆN BÀN PHÍM/CUỘN: Điều khiển Zoom
            scene.setOnKeyPressed(e -> {
                switch (e.getCode()) {
                    case UP:   changeZoom(0.05); break;
                    case DOWN: changeZoom(-0.05); break;
                    default:   break;
                }
            });

            scene.addEventFilter(ScrollEvent.SCROLL, ev -> {
                if (ev.getDeltaY() > 0) changeZoom(0.05);
                else changeZoom(-0.05);
                ev.consume();
            });

            controller.startSimulation();
            
            // 🔥 VÒNG LẶP CẬP NHẬT UI (AnimationTimer)
            // Chạy theo khung hình (thường 60 FPS), đảm bảo mượt mà mà không giật lag
            final long[] lastUIRefresh = {0};
            new javafx.animation.AnimationTimer() {
                @Override
                public void handle(long now) {
                    List<Vehicles> currentVehicles = controller.getVehicles();
                    List<Vehicles> listItems = vehicleList.getItems();
                    
                    // Đồng bộ dữ liệu xe giữa Controller và ListView
                    boolean changed = (listItems.size() != currentVehicles.size());
                    if (!changed) {
                        for (int i = 0; i < currentVehicles.size(); i++) {
                            if (listItems.get(i) != currentVehicles.get(i)) { changed = true; break; }
                        }
                    }
                    if (changed) vehicleList.getItems().setAll(currentVehicles);
                    
                    // Highlight vệt sáng cho xe đang chọn
                    if (currentlySelectedVehicle != null && currentVehicles.contains(currentlySelectedVehicle)) {
                        if (vehicleList.getSelectionModel().getSelectedItem() != currentlySelectedVehicle) {
                            vehicleList.getSelectionModel().select(currentlySelectedVehicle);
                        }
                    }

                    // Tối ưu UI: Chỉ Refresh text hiển thị 4 lần/giây để tiết kiệm tài nguyên
                    if (now - lastUIRefresh[0] > 250_000_000L) {
                        vehicleList.refresh();
                        lastUIRefresh[0] = now;
                    }
                }
            }.start();
            
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm cập nhật zoom cho renderer hiện tại
    private void changeZoom(double delta) {
        currentZoom = Math.max(0.20, Math.min(currentZoom + delta, 2.50));
        if (currentRenderer != null) {
            currentRenderer.setZoom(currentZoom);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}