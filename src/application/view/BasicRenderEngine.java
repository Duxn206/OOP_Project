package application.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import java.util.ArrayList;
import java.util.List;

import application.map.RoadSegment;
import application.map.CityMap;
import application.map.Junction;
import application.map.Corner;
import application.map.Crossroad;
import application.map.TrafficLights;
import application.map.CustomJunction;
import application.map.LightConstants;
import application.map.BridgeSegment;
import application.vehicle.Vehicles;
import javafx.scene.shape.StrokeLineCap;

/**
 * Lớp BasicRenderEngine: Thực hiện việc vẽ 2D cơ bản cho toàn bộ mô phỏng.
 * Sử dụng GraphicsContext của JavaFX để vẽ hình khối (hình chữ nhật, hình tròn, đa giác).
 */
public class BasicRenderEngine implements RenderEngine {
    
    protected GraphicsContext gc;      // Bộ công cụ vẽ của JavaFX
    protected double currentZoom = 0.45; // Tỷ lệ phóng to/thu nhỏ khung nhìn

    // Màu sắc mặc định của nền và mặt đường
    protected Paint backgroundPaint = Color.web("#2d5a1b"); 
    protected Paint roadPaint = Color.web("#34495e");        
    
    // Bản đồ màu sắc định danh cho từng loại xe
    protected java.util.Map<String, Color> vehicleColors = new java.util.HashMap<>();

    public BasicRenderEngine(GraphicsContext gc) {
        this.gc = gc;
        vehicleColors.put("Car", Color.GREEN);
        vehicleColors.put("Ambulance", Color.WHITE);
        vehicleColors.put("Bus", Color.ORANGE);
        vehicleColors.put("MotorBike", Color.YELLOW);
        vehicleColors.put("FireTruck", Color.FIREBRICK);
        vehicleColors.put("PoliceCar", Color.DARKBLUE);
    }

    public void setZoom(double zoom) {
        this.currentZoom = Math.max(0.20, Math.min(zoom, 2.50));
    }
    
    public double getCurrentZoom() {
        return this.currentZoom;
    }

    /**
     * Kiểm tra logic xem một nút giao có phải là bùng binh hay không.
     */
    protected boolean isJunctionRoundabout(Junction j) {
        if (j == null) return false;
        int realConnectedCount = 0;
        if (j.getActiveArms() != null) {
            for (boolean active : j.getActiveArms()) {
                if (active) realConnectedCount++;
            }
        }
        return realConnectedCount >= 5 || j.getClass().getSimpleName().toLowerCase().contains("roundabout");
    }

    /**
     * Phương thức chính: Vẽ toàn bộ thành phần của bản đồ theo từng lớp (Layer).
     * Chia làm 2 tầng: Mặt đất (Layer 1) và Cầu vượt (Layer 2).
     */
    @Override
    public void renderAll(CityMap cityMap, List<Vehicles> vehicles, Vehicles selectedVehicle) {
        gc.clearRect(0, 0, 5000, 4000);
        gc.setFill(backgroundPaint);
        gc.fillRect(0, 0, 5000 * currentZoom, 4000 * currentZoom);
        
        // Vẽ cảnh vật (cây cối, tòa nhà)
        renderDecorations(cityMap, currentZoom);

        // PHÂN LOẠI XE: Xe nào chạy trên cầu, xe nào chạy dưới đất
        List<Vehicles> groundVehicles = new ArrayList<>();
        List<Vehicles> overpassVehicles = new ArrayList<>();
        for (Vehicles v : vehicles) {
            boolean isOnBridge = false;
            if (cityMap.getRoadSegments() != null) {
                for (RoadSegment seg : cityMap.getRoadSegments()) {
                    if ((seg.getStartJunction() == v.getStartJunction() && seg.getEndJunction() == v.getTargetJunction()) ||
                        (seg.getStartJunction() == v.getTargetJunction() && seg.getEndJunction() == v.getStartJunction())) {
                        
                        if (seg instanceof BridgeSegment) {
                            BridgeSegment b = (BridgeSegment) seg;
                            if (v.x >= b.getBridgeMinX() && v.x <= b.getBridgeMaxX()) {
                                isOnBridge = true;
                            }
                        }
                        break;
                    }
                }
            }
            if (isOnBridge) overpassVehicles.add(v);
            else groundVehicles.add(v);
        }

        // TẦNG 1: VẼ ĐƯỜNG VÀ CÁC XE MẶT ĐẤT
        if (cityMap.getRoadSegments() != null) {
            for (RoadSegment seg : cityMap.getRoadSegments()) { 
                renderRoadSegment(seg, currentZoom); 
            }
        }
        if (cityMap.getJunctions() != null) {
            for (Junction j : cityMap.getJunctions()) { renderJunction(j, currentZoom); }
        }
        renderSideRoads(cityMap, currentZoom); 
        renderVehicles(groundVehicles, selectedVehicle);

        // TẦNG 2: VẼ CẦU VƯỢT (Dùng cơ chế Clipping để cắt phần đường nổi)
        if (cityMap.getRoadSegments() != null) {
            for (RoadSegment seg : cityMap.getRoadSegments()) {
            	if (seg instanceof BridgeSegment) {
                    BridgeSegment bridge = (BridgeSegment) seg;
                    gc.save();
                    // Lấy chuẩn cả Min, Max của trục X và Y để vẽ cầu đa hướng
                    double startX = bridge.getBridgeMinX() * currentZoom;
                    double startY = bridge.getBridgeMinY() * currentZoom;
                    double width = (bridge.getBridgeMaxX() - bridge.getBridgeMinX()) * currentZoom;
                    double height = (bridge.getBridgeMaxY() - bridge.getBridgeMinY()) * currentZoom;

                    gc.beginPath();
                    gc.rect(startX, startY, width, height); // Cắt đúng bao khuôn của cầu
                    gc.clip(); 
                    renderRoadSegment(seg, currentZoom);
                    gc.restore();
                }
            }
        }
        renderVehicles(overpassVehicles, selectedVehicle);
    }

    /**
     * Vẽ các đường nhánh (ngõ) và thông tin tòa nhà (Facility Name tags).
     */
    protected void renderSideRoads(CityMap cityMap, double scale) {
        if (cityMap.getFacilities() == null) return;
        
        for (CityMap.Facility f : cityMap.getFacilities()) {
            double bX = f.bX * scale; double bY = f.bY * scale;
            double iX = f.iX * scale; double iY = f.iY * scale;
            
            double dx = iX - bX; double dy = iY - bY;
            double len = Math.hypot(dx, dy);
            if (len < 1.0) continue;

            double ux = dx/len; double uy = dy/len;
            double nx = -uy; double ny = ux;
            
            double trimMainRoad = 80 * scale; 
            if (len <= trimMainRoad) continue;
            
            double endX = iX - ux * trimMainRoad;
            double endY = iY - uy * trimMainRoad;

            double roadW = 120 * scale; 
            
            // Vẽ lòng đường nhánh
            gc.setStroke(roadPaint);
            gc.setLineWidth(roadW); 
            gc.strokeLine(bX, bY, endX, endY);

            // Vẽ Flare (phần đường loe ra khi vào đường chính)
            double edgeTrim = 40 * scale; 
            double edgeX = iX - ux * edgeTrim;
            double edgeY = iY - uy * edgeTrim;
            
            gc.setFill(roadPaint);
            double flareWidth = 260 * scale; 
            double p1x = endX + nx * (roadW/2); double p1y = endY + ny * (roadW/2);
            double p2x = endX - nx * (roadW/2); double p2y = endY - ny * (roadW/2);
            double p3x = edgeX - nx * (flareWidth/2); double p3y = edgeY - ny * (flareWidth/2);
            double p4x = edgeX + nx * (flareWidth/2); double p4y = edgeY + ny * (flareWidth/2);
            
            gc.fillPolygon(new double[]{p1x, p2x, p3x, p4x}, new double[]{p1y, p2y, p3y, p4y}, 4);

            // Vẽ vạch phân cách
            gc.setStroke(Color.web("#f1c40f"));
            gc.setLineWidth(3 * scale);
            gc.strokeLine(bX, bY, endX, endY);

            // Vẽ mũi tên hướng đi
            double midX = bX + ux * ((len - trimMainRoad)/2); 
            double midY = bY + uy * ((len - trimMainRoad)/2);
            double offset = 30 * scale; 

            gc.setFill(Color.WHITE);
            drawArrow(gc, midX + nx*offset, midY + ny*offset, ux, uy, 16*scale);
            drawArrow(gc, midX - nx*offset, midY - ny*offset, -ux, -uy, 16*scale);

            // Vẽ bảng tên tòa nhà (Biển báo)
            String fName = f.name;
            double boxWidth = 180 * scale;
            double boxHeight = 35 * scale;
            double drawX = bX - boxWidth/2;
            double drawY = bY - boxHeight - 20*scale;

            gc.setFill(Color.rgb(0, 0, 0, 0.4));
            gc.fillRect(drawX + 4*scale, drawY + 4*scale, boxWidth, boxHeight);
            
            // Màu sắc theo loại cơ sở hạ tầng
            if (fName.contains("Cảnh Sát")) gc.setFill(Color.web("#2980b9")); 
            else if (fName.contains("Bệnh")) gc.setFill(Color.web("#c0392b")); 
            else if (fName.contains("Cứu Hỏa")) gc.setFill(Color.web("#e74c3c")); 
            else if (fName.contains("Dân Cư")) gc.setFill(Color.web("#27ae60")); 
            else if (fName.contains("Công Nghiệp")) gc.setFill(Color.web("#f39c12")); 
            else if (fName.contains("Vui Chơi")) gc.setFill(Color.web("#8e44ad")); 

            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2 * scale); 
            gc.fillRect(drawX, drawY, boxWidth, boxHeight);
            gc.strokeRect(drawX, drawY, boxWidth, boxHeight);
            
            gc.setFill(Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 18 * scale));
            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
            gc.fillText(fName, bX, drawY + 24 * scale); 
            gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT); 
        }
    }

    // Vẽ mũi tên điều hướng
    private void drawArrow(GraphicsContext gc, double cx, double cy, double dirX, double dirY, double size) {
        double p1x = cx + dirX * size;
        double p1y = cy + dirY * size;
        double p2x = cx - dirX * (size / 2) - dirY * (size / 1.5);
        double p2y = cy - dirY * (size / 2) + dirX * (size / 1.5);
        double p3x = cx - dirX * (size / 2) + dirY * (size / 1.5);
        double p3y = cy - dirY * (size / 2) - dirX * (size / 1.5);
        gc.fillPolygon(new double[]{p1x, p2x, p3x}, new double[]{p1y, p2y, p3y}, 3);
    }

    // Vẽ đường chính
    protected void renderRoadSegment(RoadSegment seg, double scale) {
        if (seg == null || seg.getStartJunction() == null || seg.getEndJunction() == null) return;

        double x1 = seg.getStartX(); double y1 = seg.getStartY();
        double x2 = seg.getEndX();   double y2 = seg.getEndY();
        
        double len = Math.hypot(x2 - x1, y2 - y1);
        if (len < 1.0) return;

        double trimStart = (seg.getStartJunction() instanceof Corner || isJunctionRoundabout(seg.getStartJunction())) 
                            ? seg.getStartJunction().getJunctionRadius() : 0;
                            
        double trimEnd  = (seg.getEndJunction() instanceof Corner || isJunctionRoundabout(seg.getEndJunction())) 
                            ? seg.getEndJunction().getJunctionRadius() : 0;

        double ux = (x2 - x1) / len; double uy = (y2 - y1) / len;
        double sx = x1 + ux * trimStart; double sy = y1 + uy * trimStart;
        double ex = x2 - ux * trimEnd;   double ey = y2 - uy * trimEnd;

        double half = (seg.getWidth() * scale) / 2.0;
        double nx = -uy; double ny =  ux;

        double[] px = { sx * scale + nx * half, ex * scale + nx * half, ex * scale - nx * half, sx * scale - nx * half };
        double[] py = { sy * scale + ny * half, ey * scale + ny * half, ey * scale - ny * half, sy * scale - ny * half };

        gc.setFill(roadPaint);
        gc.fillPolygon(px, py, 4);

        double laneBufferStart = (seg.getStartJunction() instanceof Corner) ? 0.0 : 15.0;
        double laneBufferEnd = (seg.getEndJunction() instanceof Corner) ? 0.0 : 15.0;
        double laneStart = trimStart + laneBufferStart;
        double laneEnd = len - trimEnd - laneBufferEnd;
        
        if (laneStart < laneEnd) {
            double lsx = x1 + ux * laneStart; double lsy = y1 + uy * laneStart;
            double lex = x1 + ux * laneEnd;   double ley = y1 + uy * laneEnd;

            drawDynamicRoadMarkings(seg, lsx, lsy, lex, ley, nx, ny, ux, uy, scale);
        }
        
        gc.setLineDashes(null);
    }

    // Vẽ vạch kẻ đường, làn đường và mũi tên chỉ dẫn
    private void drawDynamicRoadMarkings(RoadSegment seg, double lsx, double lsy, double lex, double ley,
            double nx, double ny, double ux, double uy, double scale) {

        int totalLanes = seg.getLaneCount();
        int lanesPerSide = totalLanes / 2;
        if (lanesPerSide < 1) lanesPerSide = 1;

        double laneStep = (seg.getWidth() * scale / 2.0) / lanesPerSide;

        // Vạch trắng đứt (phân làn cùng chiều)
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(Math.max(0.8, 1.5 * scale));
        gc.setLineDashes(25 * scale, 25 * scale); 
        
        for (int i = 1; i < lanesPerSide; i++) {
            double offset = i * laneStep;
            gc.strokeLine(lsx * scale + nx * offset, lsy * scale + ny * offset, lex * scale + nx * offset, ley * scale + ny * offset);
            gc.strokeLine(lsx * scale - nx * offset, lsy * scale - ny * offset, lex * scale - nx * offset, ley * scale - ny * offset);
        }

        // Vạch vàng đôi (phân cách ngược chiều)
        gc.setLineDashes(null); 
        gc.setStroke(Color.web("#f1c40f"));
        gc.setLineWidth(Math.max(1.2, 2.5 * scale));
        double doubleLineGap = 2.5 * scale;
        
        gc.strokeLine(lsx * scale + nx * doubleLineGap, lsy * scale + ny * doubleLineGap, lex * scale + nx * doubleLineGap, ley * scale + ny * doubleLineGap);
        gc.strokeLine(lsx * scale - nx * doubleLineGap, lsy * scale - ny * doubleLineGap, lex * scale - nx * doubleLineGap, ley * scale - ny * doubleLineGap);
        
        // Mũi tên điều hướng
        double midX = (lsx + lex) / 2.0 * scale;
        double midY = (lsy + ley) / 2.0 * scale;
        double arrowOffset = (seg.getWidth() * scale) / 4.0;
        double arrowSize = 15 * scale;

        gc.setFill(Color.WHITE);
        drawArrow(gc, midX + nx * arrowOffset, midY + ny * arrowOffset, ux, uy, arrowSize);
        drawArrow(gc, midX - nx * arrowOffset, midY - ny * arrowOffset, -ux, -uy, arrowSize);
    }

    // Vẽ chi tiết giao lộ (Ngã tư, Bùng binh, Ngã ba)
    protected void renderJunction(Junction j, double scale) {
        double sw = j.getRoadWidth() * scale;
        double half = sw / 2;
        double cx = j.getX() * scale; double cy = j.getY() * scale;
        
        // Vẽ Corner (nút cong)
        if (j instanceof Corner) {
            Corner c = (Corner) j;
            double a1 = Math.toRadians(c.getAngle1());
            double a2 = Math.toRadians(c.getAngle2());
            double r = j.getJunctionRadius() * scale;

            double p1x = cx + r * Math.cos(a1); double p1y = cy + r * Math.sin(a1);
            double p2x = cx + r * Math.cos(a2); double p2y = cy + r * Math.sin(a2);

            gc.setStroke(roadPaint);
            gc.setLineWidth(sw);
            gc.setLineCap(StrokeLineCap.BUTT);
            gc.beginPath();
            gc.moveTo(p1x, p1y);
            gc.quadraticCurveTo(cx, cy, p2x, p2y); 
            gc.stroke();
            return; 
        }

        boolean isRoundabout = isJunctionRoundabout(j);
        boolean isCrossroad = j instanceof Crossroad;

        // Vẽ bùng binh hoặc ngã tư
        if (isRoundabout) {
            double coreRadius = j.getJunctionRadius() * scale;
            gc.setFill(roadPaint);
            gc.fillOval(cx - coreRadius, cy - coreRadius, coreRadius * 2, coreRadius * 2);
            
            double islandRadius = coreRadius * 0.60;
            gc.setFill(Color.web("#225522")); 
            gc.fillOval(cx - islandRadius, cy - islandRadius, islandRadius * 2, islandRadius * 2);

            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1.5 * scale);
            gc.strokeOval(cx - islandRadius, cy - islandRadius, islandRadius * 2, islandRadius * 2);
            
            double laneRadius = coreRadius * 0.80; 
            gc.setLineDashes(15 * scale, 15 * scale); 
            gc.strokeOval(cx - laneRadius, cy - laneRadius, laneRadius * 2, laneRadius * 2);
            gc.setLineDashes(null); 
            
        } else if (isCrossroad) {
            gc.setFill(roadPaint);
            gc.fillRect(cx - half, cy - half, sw, sw);
        } else {
            gc.setFill(roadPaint);
            double jointRadius = half * 1.15; 
            gc.fillOval(cx - jointRadius, cy - jointRadius, jointRadius * 2, jointRadius * 2);
        }
        
        // Vẽ vạch sang đường (Zebra)
        double angleStep = 360.0 / j.getArmCount();
        boolean[] activeArms = j.getActiveArms();
        List<TrafficLights> lights = j.getLights();

        for (int i = 0; i < j.getArmCount(); i++) {
            if (!activeArms[i]) continue;
            
            double angleDeg = (j instanceof CustomJunction) ? ((CustomJunction) j).getSpecificAngles()[i] : (j.getStartAngle() + i * angleStep);
            
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg); 
            
            gc.setStroke(Color.WHITE);
            double zebraLen = 18 * scale; 
            double offset = isRoundabout ? j.getJunctionRadius() * scale * 1.02 : (isCrossroad ? half * 1.05 : half * 1.25); 
            double stopLine = offset + zebraLen + 8 * scale;
            gc.setLineWidth(Math.max(2.5, 8.0 * scale));

            int stripsPerGroup = 3; 
            double groupGap = 15.0 * scale; 
            double groupWidth = (half - groupGap / 2.0); 
            double stepPerStrip = groupWidth / stripsPerGroup;

            for (int k = 0; k < stripsPerGroup; k++) {
                double t = -half + (k + 0.5) * stepPerStrip; gc.strokeLine(offset, t, offset + zebraLen, t);
            }
            for (int k = 0; k < stripsPerGroup; k++) {
                double t = groupGap / 2.0 + (k + 0.5) * stepPerStrip; gc.strokeLine(offset, t, offset + zebraLen, t);
            }

            gc.setLineWidth(Math.max(2.0, 5.0 * scale));
            gc.strokeLine(stopLine, -half, stopLine, half);
            gc.restore();

            // Vẽ đèn giao thông tại mỗi nhánh
            if (lights != null && lights.size() > i) {
                double armRad = Math.toRadians(angleDeg);
                double distToLight = (isRoundabout ? j.getJunctionRadius() * scale : (isCrossroad ? half * 1.05 : half * 1.25)) + 25 * scale;
                double bx = cx + distToLight * Math.cos(armRad);
                double by = cy + distToLight * Math.sin(armRad);

                double rightRad = Math.toRadians(angleDeg - 90);
                double laneOffset = (j.getRoadWidth() / 2.0 + 10) * scale;
                double lx = bx + laneOffset * Math.cos(rightRad);
                double ly = by + laneOffset * Math.sin(rightRad);

                renderTrafficLightGantry(lights.get(i), lx, ly, scale, angleDeg + 90, j.getRoadWidth());
            }
        }
    }

    /**
     * Vẽ tất cả phương tiện lên bản đồ.
     */
    @Override
    public void renderVehicles(List<Vehicles> vehicles, Vehicles selectedVehicle) {
        double scale = currentZoom;
        for (Vehicles v : vehicles) v.wasRendered = false;
        
        for (Vehicles v : vehicles) {
            double screenX = v.x * scale;
            double screenY = v.y * scale;

            if (screenX < 0 || screenX > 5000 * scale || screenY < 0 || screenY > 4000 * scale) continue;
            v.wasRendered = true;

            gc.save();
            gc.translate(v.x * scale, v.y * scale);
            gc.rotate(v.getAngle()); 

            // Highlight xe mới sinh ra (vòng tròn Cyan)
            if (v.isNewlySpawned()) {
                double alpha = (Math.sin(System.currentTimeMillis() / 100.0) + 1.0) / 2.0; 
                gc.setGlobalAlpha(alpha); 
                gc.setStroke(Color.CYAN); 
                gc.setLineWidth(3 * scale);
                double haloSize = Math.max(v.width, v.height) * scale + (15 * scale); 
                gc.strokeOval(-haloSize / 2, -haloSize / 2, haloSize, haloSize);
                gc.setGlobalAlpha(1.0); 
            }

            // Highlight xe được chọn (vòng tròn Lime)
            if (v == selectedVehicle) {
                double alpha = (Math.sin(System.currentTimeMillis() / 200.0) + 1) / 2.0;
                gc.setGlobalAlpha(0.5 + 0.5 * alpha);
                gc.setStroke(Color.LIME);
                gc.setLineWidth(12 * scale);
                double radius = Math.max(v.width, v.height) * scale + 20;
                gc.strokeOval(-radius / 2, -radius / 2, radius, radius);
                gc.setGlobalAlpha(1.0);
            }

            drawVehicleBody(v, scale);

            // Vẽ đèn chớp cứu hộ
            if (v.isEmergency) {
                if (v.getType().equals("PoliceCar")) gc.setFill(System.currentTimeMillis() % 400 < 200 ? Color.RED : Color.BLUE);
                else if (v.getType().equals("FireTruck")) gc.setFill(System.currentTimeMillis() % 400 < 200 ? Color.RED : Color.YELLOW);
                else gc.setFill(System.currentTimeMillis() % 400 < 200 ? Color.RED : Color.WHITE);
                
                double lightSize = 5 * scale;
                gc.fillOval(-v.width * scale / 4, -v.height * scale / 4, lightSize, lightSize);
                gc.fillOval(-v.width * scale / 4, v.height * scale / 4 - lightSize, lightSize, lightSize); 
            }
            gc.restore(); 
            
            // Vẽ nhãn tên xe
            gc.setFill(Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font(30 * scale));
            String label = "#" + v.getVehicleId() + " " + v.getType();
            gc.strokeText(label, v.x * scale, (v.y * scale) - 12);
            gc.fillText(label, v.x * scale, (v.y * scale) - 12);
        }
    }


 protected void drawVehicleBody(Vehicles v, double scale) {
     // Lấy màu sắc TRỰC TIẾP từ config của xe, không cần dò từ Map nữa
     Color vColor = v.config.color; 
     
     gc.setFill(vColor);
     gc.fillRect(-v.width * scale / 2, -v.height * scale / 2, v.width * scale, v.height * scale);
     gc.setFill(Color.LIGHTBLUE); 
     gc.fillRect(v.width * scale / 6, -v.height * scale / 2, v.width * scale / 3, v.height * scale);
 }

    protected void renderDecorations(CityMap cityMap, double scale) { }
    
    protected void renderTrafficLightGantry(TrafficLights light, double x, double y, double scale, double rotation, double roadWidth) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(rotation);
        
        double poleHeight = 80 * scale; double poleWidth = 8 * scale;
        double beamLength = roadWidth * scale * 0.9; double beamWidth = 6 * scale;
        double lightSize = 12 * scale;
        
        gc.setFill(Color.web("#34495e"));
        gc.fillRect(-poleWidth / 2, -poleHeight, poleWidth, poleHeight);
        gc.fillRect(-beamLength / 2, -poleHeight - beamWidth, beamLength, beamWidth);
        
        double spacing = beamLength / 4.0;
        double lightY = -poleHeight - beamWidth - lightSize - 5 * scale;
        int state = light.getCurrentState();
        
        gc.setFill(state == LightConstants.RED ? Color.RED : Color.web("#555"));
        gc.fillOval(-spacing - lightSize / 2, lightY, lightSize, lightSize);
        gc.setFill(state == LightConstants.YELLOW ? Color.YELLOW : Color.web("#555"));
        gc.fillOval(-lightSize / 2, lightY, lightSize, lightSize);
        gc.setFill(state == LightConstants.GREEN ? Color.LIME : Color.web("#555"));
        gc.fillOval(spacing - lightSize / 2, lightY, lightSize, lightSize);
        
        String countText = light.getDisplayText();
        if (!countText.isEmpty()) {
            gc.save();
            gc.translate(0, lightY - 12 * scale);
            gc.rotate(-rotation); 
            gc.setFill(Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font("Arial", 26 * scale));
            gc.fillText(countText, -6 * scale, 0);
            gc.restore();
        } 
        gc.restore();
    }
}