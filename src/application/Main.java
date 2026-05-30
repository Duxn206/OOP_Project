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
public class Main extends Application {

    // Biến quản lý Camera (Zoom) ở View
    private double currentZoom = 0.45;
    
    // Biến lưu trữ Engine đang được sử dụng hiện tại
    private RenderEngine currentRenderer;
    
    // Biến lưu trạng thái của đèn giao thông (0 = Full, 1 = Ẩn, 2 = 10s)
    private int lightMode = 0;

    @Override
    public void start(Stage primaryStage) {
        try {
        	SoundManager.loadAllSounds();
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
            BasicRenderEngine basicRenderer = new BasicRenderEngine(gc);
            AdvancedRenderEngine advancedRenderer = new AdvancedRenderEngine(gc);

            currentRenderer = basicRenderer;
            currentRenderer.setZoom(currentZoom);

            TrafficController controller = new TrafficController(currentRenderer);
            ListView<Vehicles> vehicleList = new ListView<>();
            vehicleList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {

                controller.selectVehicleByObject(newV);

                canvas.requestFocus();
            });

            vehicleList.setPrefWidth(220);
            vehicleList.setPrefHeight(250);
            vehicleList.setCellFactory(lv ->  new ListCell<Vehicles>() {

        @Override
        protected void updateItem(
                Vehicles item,
                boolean empty) {

            super.updateItem(item, empty);

            if (empty || item == null) {
                setText(null);
            }
            else {

            	String soundStatus = item.isMuted() ? "🔇 Muted" : "🔊 Playing";
                setText(item.getDisplayName() 
                        + " | " + item.getDriverMode() 
                        + " | " + soundStatus);
            }
        }
    });
            // ========================================================
            // GIAO DIỆN NÚT BẤM (UI CONTROLS)
            // ========================================================
            Label hint = new Label("↑ / ↓ : Zoom  |  Giữ chuột giữa : Kéo thả (Pan)");
            hint.setStyle("-fx-text-fill: white; -fx-background-color: rgba(0, 0, 0, 0.7); -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px;");

            // --- 1. NÚT ĐỔI CHẾ ĐỘ ĐỒ HỌA ---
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

            // --- 2. NÚT ĐỔI CHẾ ĐỘ ĐÈN GIAO THÔNG ---
            Button btnToggleLight = new Button("Đèn: Đếm Số Đầy Đủ");
            btnToggleLight.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand;");
            
            btnToggleLight.setOnAction(e -> {
                // Xoay vòng giá trị mode: 0 -> 1 -> 2 -> 0...
                lightMode = (lightMode + 1) % 3; 
                
                switch (lightMode) {
                    case 0:
                        btnToggleLight.setText("Đèn: Đếm Số Đầy Đủ");
                        controller.changeLightDisplayMode(0);
                        break;
                    case 1:
                        btnToggleLight.setText("Đèn: Ẩn Số Giây");
                        controller.changeLightDisplayMode(1);
                        break;
                    case 2:
                        btnToggleLight.setText("Đèn: Chỉ Đếm Khi < 10s");
                        controller.changeLightDisplayMode(2);
                        break;
                }
                canvas.requestFocus(); 
            });

            // --- 3. NÚT THÊM XE MỚI ---
            Button btnSpawn = new Button("Spawn Xe Mới");
            btnSpawn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 12px; -fx-background-radius: 6px; -fx-font-size: 12px; -fx-cursor: hand;");
            Button btnToggleDriver =
                    new Button("Đổi Driver");


            btnSpawn.setOnAction(e -> {
                // GỌI HÀM SINH XE CỦA BẠN Ở ĐÂY
                System.out.println("Đã click nút Spawn!");
                canvas.requestFocus();
            });
            // Nút đổi driver
            btnToggleDriver.setStyle(
            "-fx-background-color:#9b59b6;"
            + "-fx-text-fill:white;"
            + "-fx-font-weight:bold;"
            + "-fx-padding:8 12;"
            + "-fx-background-radius:6;");
            btnToggleDriver.setOnAction(e -> {

                Vehicles selected =
                        vehicleList.getSelectionModel()
                                   .getSelectedItem();

                if (selected != null) {

                    selected.toggleDrivingMode();

                    vehicleList.refresh();

                    System.out.println(
                            selected.getDisplayName()
                            + " -> "
                            + selected.getDriverMode());
                }

                canvas.requestFocus();
            });

            // --- NÚT BẬT TẮT ÂM THANH MỚI THÊM ---
            Button btnToggleMute = new Button("Mute / Unmute");
            btnToggleMute.setStyle("-fx-background-color:#e67e22; -fx-text-fill:white; -fx-font-weight:bold; -fx-padding:8 12; -fx-background-radius:6; -fx-cursor:hand;");
            
         // Giả sử đây là sự kiện click nút Mute/Unmute trên giao diện của bạn:
            btnToggleMute.setOnAction(event -> {
                // 1. Lấy chiếc xe đang được chọn từ danh sách hiển thị bên phải
                Vehicles selectedVehicle = vehicleList.getSelectionModel().getSelectedItem();
                
                if (selectedVehicle != null) {
                    // 2. Gọi hàm toggleMute để bật/tắt âm thanh của xe đó
                    selectedVehicle.toggleMute();
                    
                    // 3. Cập nhật lại giao diện hiển thị (Refresh ListView để chuyển từ Muted thành Playing hoặc ngược lại)
                    vehicleList.refresh(); 
                } else {
                    System.out.println("Vui lòng chọn một chiếc xe trong danh sách trước khi bấm Mute/Unmute!");
                }
            });


            // Gói nhãn và 3 nút bấm vào VBox (Xếp dọc)
            VBox uiContainer = new VBox(
            	    8,
            	    hint,
            	    btnToggleRender,
            	    btnToggleLight,
            	    btnSpawn
            	);    
            uiContainer.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE); 

            // Gói 2 nút nằm CẠNH NHAU theo chiều ngang (HBox)
            javafx.scene.layout.HBox driverActionButtons = new javafx.scene.layout.HBox(10, btnToggleDriver, btnToggleMute);
            driverActionButtons.setAlignment(Pos.CENTER);

            // Gói ListView và hàng nút bấm vào panel bên phải
            VBox driverPanel = new VBox(
                    8,
                    vehicleList,
                    driverActionButtons // Thay thế nút đơn cũ bằng HBox chứa 2 nút cạnh nhau
            );

            driverPanel.setMaxSize(
                    VBox.USE_PREF_SIZE,
                    VBox.USE_PREF_SIZE);
                   
            StackPane overlay = new StackPane(scrollPane, uiContainer, driverPanel);
            
            // Đưa toàn bộ khối UI lên góc TRÊN CÙNG BÊN TRÁI
            StackPane.setAlignment(uiContainer, Pos.TOP_LEFT); 
            StackPane.setMargin(uiContainer, new Insets(15)); 
            StackPane.setAlignment(driverPanel, Pos.TOP_RIGHT);
            StackPane.setMargin( driverPanel, new Insets(15));
            
            Scene scene = new Scene(overlay, 1300, 900);
            scene.setFill(Color.web("#1a2a1a"));

            // ========================================================
            // XỬ LÝ SỰ KIỆN ZOOM
            // ========================================================
            canvas.setFocusTraversable(true);
            canvas.requestFocus();
            
            scene.setOnKeyPressed(e -> {
                switch (e.getCode()) {
                    case UP:   changeZoom(0.05); break;
                    case DOWN: changeZoom(-0.05); break;
                    default:   break;
                }
            });

            scene.addEventFilter(ScrollEvent.SCROLL, ev -> {
                if (ev.getDeltaY() > 0) changeZoom(0.05);
                else                    changeZoom(-0.05);
                ev.consume();
            });

            controller.startSimulation();
            new javafx.animation.AnimationTimer() {

                @Override
                public void handle(long now) {

                    Vehicles selected =
                            vehicleList.getSelectionModel()
                                       .getSelectedItem();

                    // update list theo xe còn tồn tại
                    vehicleList.getItems().setAll(
                    	    controller.getVehicles()
                    	);

                    // giữ selection nếu xe chưa bị xóa
                    if (selected != null &&
                        controller.getVehicles()
                                  .contains(selected)) {

                        vehicleList.getSelectionModel()
                                   .select(selected);
                    }
                    else {
                        vehicleList.getSelectionModel()
                                   .clearSelection();
                    }

                    vehicleList.refresh();
                }
            }.start();
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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