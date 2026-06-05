// File: Main.java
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

public class Main extends Application {

    // Biến quản lý Camera (Zoom) ở View
    private double currentZoom = 0.45;
    
    // Biến lưu trữ Engine đang được sử dụng hiện tại
    private RenderEngine currentRenderer;
    
    // Biến lưu trạng thái của đèn giao thông (0 = Full, 1 = Ẩn, 2 = 10s)
    private int lightMode = 0;

    // Bộ nhớ tạm lưu vết xe đang được chọn toàn hệ thống
    private Vehicles currentlySelectedVehicle = null;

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
            
            // ====================================================================
            // 🔥 ĐÃ FIX 1: LOGIC CLICK LISTVIEW - CHỌN VÀ HỦY CHỌN KHÔNG BỊ ĐÁ NHAU
            // ====================================================================
            vehicleList.setOnMouseClicked(e -> {
                Vehicles clickedVehicle = vehicleList.getSelectionModel().getSelectedItem();
                if (clickedVehicle != null) {
                    // Nếu bấm lại vào đúng con xe đang chọn -> Bỏ chọn hoàn toàn
                    if (clickedVehicle == currentlySelectedVehicle) {
                        currentlySelectedVehicle = null;
                        controller.selectVehicleByObject(null);
                        vehicleList.getSelectionModel().clearSelection();
                    } else {
                        // Nếu bấm con xe khác -> Chuyển vùng chọn sang xe mới
                        currentlySelectedVehicle = clickedVehicle;
                        controller.selectVehicleByObject(clickedVehicle);
                    }
                }
                canvas.requestFocus(); // Trả lại tiêu điểm cho Map
            });

            vehicleList.setPrefWidth(220);
            vehicleList.setPrefHeight(250);
            vehicleList.setCellFactory(lv -> new ListCell<Vehicles>() {
                @Override
                protected void updateItem(Vehicles item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        String soundStatus = item.isMuted() ? "🔇 Muted" : "🔊 Playing";
                        setText(item.getDisplayName() 
                                + " | " + item.getDriverMode() 
                                + " | " + soundStatus);
                    }
                }
            });
            

            canvas.setOnMouseClicked(event -> {
                
                // 🔥 SỬA DÒNG NÀY: Dùng trực tiếp biến currentZoom của class Main
                double zoom = currentZoom; 
                
                double clickX = event.getX() / zoom;
                double clickY = event.getY() / zoom;

                Vehicles closestVehicle = null;
                double minDistance = 60; // Bán kính vợt quét chuột

                for (Vehicles v : controller.getVehicles()) {
                    double dist = Math.hypot(v.x - clickX, v.y - clickY);
                    if (dist < minDistance) {
                        minDistance = dist;
                        closestVehicle = v;
                    }
                }

                if (closestVehicle != null) {
                    // Nếu click trùng con xe đang được chọn trước đó -> Bỏ chọn (Toggle Off)
                    if (closestVehicle == currentlySelectedVehicle) {
                        currentlySelectedVehicle = null;
                        controller.selectVehicleByObject(null);
                        vehicleList.getSelectionModel().clearSelection();
                    } else {
                        // Click trúng xe mới -> Chọn xe (Toggle On)
                        currentlySelectedVehicle = closestVehicle;
                        controller.selectVehicleByObject(closestVehicle);
                        vehicleList.getSelectionModel().select(closestVehicle);
                        vehicleList.scrollTo(closestVehicle); 
                    }
                } else {
                    // Click ra cỏ trống -> Hủy chọn toàn cục
                    currentlySelectedVehicle = null;
                    controller.selectVehicleByObject(null);
                    vehicleList.getSelectionModel().clearSelection();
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
            Button btnToggleDriver = new Button("Đổi Driver");

            btnSpawn.setOnAction(e -> {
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
                if (currentlySelectedVehicle != null) {
                    currentlySelectedVehicle.toggleDrivingMode();
                    vehicleList.refresh();
                    System.out.println(currentlySelectedVehicle.getDisplayName() + " -> " + currentlySelectedVehicle.getDriverMode());
                }
                canvas.requestFocus();
            });

            // --- NÚT BẬT TẮT ÂM THANH MỚI THÊM ---
            Button btnToggleMute = new Button("Mute / Unmute");
            btnToggleMute.setStyle("-fx-background-color:#e67e22; -fx-text-fill:white; -fx-font-weight:bold; -fx-padding:8 12; -fx-background-radius:6; -fx-cursor:hand;");
            
            btnToggleMute.setOnAction(e -> {
                if (currentlySelectedVehicle != null) {
                    currentlySelectedVehicle.toggleMute();
                    vehicleList.refresh(); 
                } else {
                    System.out.println("Vui lòng chọn một chiếc xe trong danh sách trước khi bấm Mute/Unmute!");
                }
            });

            // Gói nhãn và 3 nút bấm vào VBox (Xếp dọc)
            VBox uiContainer = new VBox(8, hint, btnToggleRender, btnToggleLight, btnSpawn);  
            uiContainer.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE); 

            // Gói 2 nút nằm CẠNH NHAU theo chiều ngang (HBox)
            javafx.scene.layout.HBox driverActionButtons = new javafx.scene.layout.HBox(10, btnToggleDriver, btnToggleMute);
            driverActionButtons.setAlignment(Pos.CENTER);

            // Gói ListView và hàng nút bấm vào panel bên phải
            VBox driverPanel = new VBox(8, vehicleList, driverActionButtons);
            driverPanel.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
                   
            StackPane overlay = new StackPane(scrollPane, uiContainer, driverPanel);
            
            StackPane.setAlignment(uiContainer, Pos.TOP_LEFT); 
            StackPane.setMargin(uiContainer, new Insets(15)); 
            StackPane.setAlignment(driverPanel, Pos.TOP_RIGHT);
            StackPane.setMargin( driverPanel, new Insets(15));
            
            Scene scene = new Scene(overlay, 1300, 900);
            scene.setFill(Color.web("#1a2a1a"));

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
            
            // ====================================================================
            // 🔥 ĐÃ FIX 3: CHỐNG CHÈ SƠ ĐỒ LƯỚI 60 FRAME/S - GIỮ LISTVIEW ỔN ĐỊNH
            // ====================================================================
            new javafx.animation.AnimationTimer() {
                @Override
                public void handle(long now) {
                    List<Vehicles> currentVehicles = controller.getVehicles();
                    List<Vehicles> listItems = vehicleList.getItems();
                    
                    // Thuật toán kiểm tra chênh lệch thực thể (Chỉ nạp lại khi có xe biến mất/xuất hiện)
                    boolean changed = false;
                    if (listItems.size() != currentVehicles.size()) {
                        changed = true;
                    } else {
                        for (int i = 0; i < currentVehicles.size(); i++) {
                            if (listItems.get(i) != currentVehicles.get(i)) {
                                changed = true;
                                break;
                            }
                        }
                    }
                    
                    if (changed) {
                        vehicleList.getItems().setAll(currentVehicles);
                    }

                 // Trong AnimationTimer, đoạn này là "trùm cuối"
                    if (currentlySelectedVehicle != null && controller.getVehicles().contains(currentlySelectedVehicle)) {
                        // Chỉ select nếu nó chưa được select (tránh refresh liên tục làm đơ click)
                        if (vehicleList.getSelectionModel().getSelectedItem() != currentlySelectedVehicle) {
                            vehicleList.getSelectionModel().select(currentlySelectedVehicle);
                        }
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