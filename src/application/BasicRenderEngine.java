// File: BasicRenderEngine.java
package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;
import javafx.scene.shape.StrokeLineCap;

/**
 * Engine chịu trách nhiệm vẽ toàn bộ hình ảnh 2D cơ bản (Hình học, Đường nét).
 * Bất kỳ thứ gì liên quan đến GraphicsContext, Color, LineWidth đều nằm ở đây.
 */
public class BasicRenderEngine implements RenderEngine {
    
    private GraphicsContext gc;
    private double currentZoom = 0.45; // Camera Zoom

    public BasicRenderEngine(GraphicsContext gc) {
        this.gc = gc;
    }

    public void setZoom(double zoom) {
        this.currentZoom = Math.max(0.20, Math.min(zoom, 2.50));
    }

    @Override
    public void renderAll(CityMap cityMap, List<Vehicles> vehicles) {
        clearScreen();
        renderMap(cityMap);
        renderVehicles(vehicles);
    }

    @Override
    public void clearScreen() {
        // Xóa toàn bộ màn hình mỗi frame (Giả sử kích thước tối đa của thế giới là 5000x4000)
        gc.clearRect(0, 0, 5000, 4000);
    }

    // ========================================================================
    // PHẦN 1: VẼ BẢN ĐỒ (NỀN, ĐƯỜNG, GIAO LỘ)
    // ========================================================================
    
    @Override
    public void renderMap(CityMap cityMap) {
        // 1. Vẽ nền cỏ
        gc.setFill(Color.web("#2d5a1b"));
        gc.fillRect(0, 0, 5000 * currentZoom, 4000 * currentZoom);

        // 2. Vẽ các đoạn đường nối (RoadSegment) - Nằm dưới
        if (cityMap.getRoadSegments() != null) {
            for (RoadSegment seg : cityMap.getRoadSegments()) {
                renderRoadSegment(seg, currentZoom);
            }
        }

        // 3. Vẽ các giao lộ (Junction / Corner) - Nằm đè lên để che khớp nối
        if (cityMap.getJunctions() != null) {
            for (Junction j : cityMap.getJunctions()) {
                renderJunction(j, currentZoom);
            }
        }
    }

    /**
     * Thuật toán vẽ đoạn đường nối thẳng tắp, có cắt gọn 2 đầu (trim) để không đâm vào tâm ngã tư.
     */
    private void renderRoadSegment(RoadSegment seg, double scale) {
        double x1 = seg.getStartX();
        double y1 = seg.getStartY();
        double x2 = seg.getEndX();
        double y2 = seg.getEndY();
        
        double len = Math.hypot(x2 - x1, y2 - y1);
        if (len < 1.0) return;

        double trimStart = seg.getStartJunction().getJunctionRadius();
        double trimEnd   = seg.getEndJunction().getJunctionRadius();

        // Vector hướng
        double ux = (x2 - x1) / len;
        double uy = (y2 - y1) / len;

        // Điểm cắt đầu đuôi (Trim)
        double sx = x1 + ux * trimStart;
        double sy = y1 + uy * trimStart;
        double ex = x2 - ux * trimEnd;
        double ey = y2 - uy * trimEnd;

        double half = (seg.getWidth() * scale) / 2.0;
        double nx = -uy; // Pháp tuyến đơn vị
        double ny =  ux;

        // Bốn góc của đoạn đường
        double[] px = {
            sx * scale + nx * half, ex * scale + nx * half, 
            ex * scale - nx * half, sx * scale - nx * half
        };
        double[] py = {
            sy * scale + ny * half, ey * scale + ny * half, 
            ey * scale - ny * half, sy * scale - ny * half
        };

        // Trải nhựa đường
        gc.setFill(Color.web("#34495e"));
        gc.fillPolygon(px, py, 4);

        // Vùng an toàn không vẽ vạch kẻ
        double laneBuffer = 15.0; 
        double laneStart = trimStart + laneBuffer;
        double laneEnd = len - trimEnd - laneBuffer;
        
        if (laneStart < laneEnd) {
            double lsx = x1 + ux * laneStart;
            double lsy = y1 + uy * laneStart;
            double lex = x1 + ux * laneEnd;
            double ley = y1 + uy * laneEnd;

            // Kẻ vạch đứt phân làn (Màu trắng)
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(Math.max(0.8, 1.5 * scale));
            gc.setLineDashes(25 * scale, 25 * scale);
            double laneStep = (seg.getWidth() * scale) / 6.0; 
            
            for (int i = 1; i <= 2; i++) {
                double offset = i * laneStep;
                // Phải
                gc.strokeLine(lsx * scale + nx * offset, lsy * scale + ny * offset, 
                              lex * scale + nx * offset, ley * scale + ny * offset);
                // Trái
                gc.strokeLine(lsx * scale - nx * offset, lsy * scale - ny * offset, 
                              lex * scale - nx * offset, ley * scale - ny * offset);
            }

            // Kẻ vạch tim đường đôi (Nét liền màu vàng)
            gc.setLineDashes(0);
            gc.setStroke(Color.web("#f1c40f"));
            gc.setLineWidth(Math.max(1.2, 2.5 * scale));
            double doubleLineGap = 2.5 * scale;
            
            gc.strokeLine(lsx * scale + nx * doubleLineGap, lsy * scale + ny * doubleLineGap, 
                          lex * scale + nx * doubleLineGap, ley * scale + ny * doubleLineGap);
            gc.strokeLine(lsx * scale - nx * doubleLineGap, lsy * scale - ny * doubleLineGap, 
                          lex * scale - nx * doubleLineGap, ley * scale - ny * doubleLineGap);
        }
        gc.setLineDashes(0);
    }

    /**
     * Thuật toán chia góc xoay để vẽ MỌI loại giao lộ (Ngã 3, 4, 5, 6, Góc cua)
     */
    private void renderJunction(Junction j, double scale) {
        double sw = j.getRoadWidth() * scale;
        double half = sw / 2;
        double cx = j.getX() * scale;
        double cy = j.getY() * scale;
        if (j instanceof Corner) {
            Corner c = (Corner) j;
            
            // 1. Dùng màu nền (màu cỏ) "TẨY" cái hình tròn xám thô kệch đi
            // Lưu ý: Nếu màu nền của bạn khác, hãy thay "#1a2a1a" thành màu của bạn nhé!
            gc.setFill(Color.web("#1a2a1a"));
            gc.fillRect(cx - sw, cy - sw, sw * 2, sw * 2);

            // 2. Lấy 2 góc hướng rẽ của đường
            double a1 = Math.toRadians(c.getAngle1());
            double a2 = Math.toRadians(c.getAngle2());
            double r = j.getJunctionRadius() * scale;

            // Tính 2 điểm đầu mút để bắt đầu uốn cong
            double p1x = cx + r * Math.cos(a1);
            double p1y = cy + r * Math.sin(a1);
            double p2x = cx + r * Math.cos(a2);
            double p2y = cy + r * Math.sin(a2);

            // 3. Trải nhựa đường Parabol uốn lượn
            gc.setStroke(Color.web("#34495e")); // Màu nhựa đường
            gc.setLineWidth(sw);
            gc.setLineCap(StrokeLineCap.BUTT);
            gc.beginPath();
            gc.moveTo(p1x, p1y);
            // Tâm cx, cy sẽ đóng vai trò như thỏi nam châm hút uốn cong đường
            gc.quadraticCurveTo(cx, cy, p2x, p2y); 
            gc.stroke();

            // 4. Kẻ vạch phân làn nét đứt uốn theo mặt đường cong
            gc.setStroke(Color.GOLD);
            gc.setLineWidth(2 * scale);
            gc.setLineDashes(15 * scale, 10 * scale); // Bật nét đứt
            gc.beginPath();
            gc.moveTo(p1x, p1y);
            gc.quadraticCurveTo(cx, cy, p2x, p2y);
            gc.stroke();
            gc.setLineDashes(null); // Tắt nét đứt trả lại bình thường

            return; // ĐÃ VẼ XONG GÓC CUA, THOÁT LUÔN ĐỂ KHÔNG VẼ NỀN XÁM HAY ĐÈN NỮA!
        }

        // Trải nhựa lõi trung tâm che khớp nối
        gc.setFill(Color.web("#34495e"));
        double coreRadius = j.getJunctionRadius() * scale;
        double coreSize = coreRadius * 2; 
        gc.fillOval(cx - coreRadius, cy - coreRadius, coreSize, coreSize);
     // Đổi điều kiện để cả CustomJunction cũng được vẽ Đảo Cỏ
        if (j instanceof CustomJunction || j instanceof Sixway || j.getArmCount() == 3) {
            double islandRadius = coreRadius * 0.55;
            // Vẽ nền cỏ xanh ... (giữ nguyên code cũ của bạn)
      
            double islandSize = islandRadius * 2;

            // 1. Vẽ nền cỏ tâm bùng binh
            // Mã màu này tôi pick tiệp với màu nền cỏ của bạn
            gc.setFill(Color.web("#225522")); 
            gc.fillOval(cx - islandRadius, cy - islandRadius, islandSize, islandSize);

            // 2. Vẽ viền vỉa hè (bó vỉa) màu trắng mỏng bao quanh đảo cỏ
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1.5 * scale);
            gc.strokeOval(cx - islandRadius, cy - islandRadius, islandSize, islandSize);
            double laneRadius = coreRadius * 0.77; // Vị trí nằm giữa đảo cỏ và mép ngoài
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2 * scale); // Độ dày vạch kẻ
            gc.setLineDashes(15 * scale, 15 * scale); // Bật chế độ nét đứt
            gc.strokeOval(cx - laneRadius, cy - laneRadius, laneRadius * 2, laneRadius * 2);
            gc.setLineDashes(null); // Tắt nét đứt để không làm lỗi các hình vẽ khác phía sau
        }
        // KHÚC CUA (Corner) KHÔNG có đèn và vạch đi bộ, tới đây là xong!
        if (j instanceof Corner) {
            return; 
        }

        double angleStep = 360.0 / j.getArmCount();
        boolean[] activeArms = j.getActiveArms();
        List<TrafficLights> lights = j.getLights();

        for (int i = 0; i < j.getArmCount(); i++) {
            if (!activeArms[i]) continue;
            
            
            double angleDeg;
            if (j instanceof CustomJunction) {
                angleDeg = ((CustomJunction) j).getSpecificAngles()[i];
            } else {
                angleDeg = j.getStartAngle() + i * angleStep;
            }
            
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angleDeg); // Xoay cọ vẽ theo đúng góc đường
            // Vẽ Vạch ngựa vằn (Zebra)
            gc.setStroke(Color.WHITE);
            int strips = 6;
            double zebraLen = 40 * scale;
            double offset = j.getJunctionRadius() * scale * 0.8; 
            double stopLine = offset + zebraLen + 10 * scale;

            gc.setLineWidth(Math.max(2.5, 8.0 * scale));
            for (int k = 0; k < strips; k++) {
                double t = -half + (k + 0.5) * (sw / strips);
                gc.strokeLine(offset, t, offset + zebraLen, t);
            }

            // Vẽ Vạch dừng (Stop Line)
            gc.setLineWidth(Math.max(2.0, 5.0 * scale));
            gc.strokeLine(stopLine, -half, stopLine, half);
            gc.restore();

            // Vẽ Đèn Giao Thông (Dạng treo ngang - Gantry)
            if (lights != null && lights.size() > i) {
                double armRad = Math.toRadians(angleDeg);
                double distToLight = (j.getJunctionRadius() + 60) * scale;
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

    // ========================================================================
    // PHẦN 2: VẼ PHƯƠNG TIỆN (VEHICLES)
    // ========================================================================

    @Override
    public void renderVehicles(List<Vehicles> vehicles) {
        double scale = this.currentZoom; 

        for (Vehicles v : vehicles) {
            gc.save(); 

            double centerX = (v.x + v.width / 2) * scale;
            double centerY = (v.y + v.height / 2) * scale;

            gc.translate(centerX, centerY);
            gc.rotate(v.getAngle()); 

            switch (v.getType()) {
            case "Car": gc.setFill(Color.GREEN); break;
            case "Ambulance": gc.setFill(Color.WHITE); break;
            case "Bus": gc.setFill(Color.ORANGE); break;
            case "MotorBike": gc.setFill(Color.YELLOW); break; // Xe máy màu Vàng
            case "FireTruck": gc.setFill(Color.FIREBRICK); break; // Cứu hỏa màu Đỏ sẫm
            case "PoliceCar": gc.setFill(Color.DARKBLUE); break; // Cảnh sát màu Xanh dương đậm
            default: gc.setFill(Color.GRAY);
        }

            // Thân xe
            gc.fillRect(-v.width * scale / 2, -v.height * scale / 2, v.width * scale, v.height * scale);

            // Vẽ kính chắn gió
            gc.setFill(Color.LIGHTBLUE);
            gc.fillRect(v.width * scale / 6, -v.height * scale / 2, v.width * scale / 3, v.height * scale);
            
            // Còi chớp cấp cứu
            if (v.isEmergency) {
                // Phân biệt kiểu nháy đèn theo loại xe
                if (v.getType().equals("PoliceCar")) {
                    // Cảnh sát: Chớp Xanh - Đỏ
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.BLUE);
                } else if (v.getType().equals("FireTruck")) {
                    // Cứu hỏa: Chớp Đỏ - Vàng
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.YELLOW);
                } else {
                    // Cứu thương: Chớp Đỏ - Trắng
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.WHITE);
                }
                
                // Vẽ hộp đèn chớp trên nóc xe
                gc.fillRect(-5 * scale, -5 * scale, 10 * scale, 10 * scale); 
            }
            gc.restore(); 

            // Tên phương tiện (Luôn nằm ngang cho dễ đọc)
            gc.setFill(Color.WHITE);
            gc.fillText(v.getType(), v.x * scale, (v.y * scale) - 5);
        }
    }

    // ========================================================================
    // PHẦN 3: VẼ CHI TIẾT CÁC LOẠI ĐÈN TÍN HIỆU
    // ========================================================================

    /**
     * Vẽ đèn giao thông dạng treo ngang (Gantry) đặt ở các ngã tư
     */
    private void renderTrafficLightGantry(TrafficLights light, double x, double y, double scale, double rotation, double roadWidth) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(rotation);
        
        double poleHeight = 80 * scale;
        double poleWidth = 8 * scale;
        double beamLength = roadWidth * scale * 0.9;
        double beamWidth = 6 * scale;
        double lightSize = 12 * scale;
        
        // Cột và thanh ngang
        gc.setFill(Color.web("#34495e"));
        gc.fillRect(-poleWidth / 2, -poleHeight, poleWidth, poleHeight);
        gc.fillRect(-beamLength / 2, -poleHeight - beamWidth, beamLength, beamWidth);
        
        double spacing = beamLength / 4.0;
        double lightY = -poleHeight - beamWidth - lightSize - 5 * scale;
        int state = light.getCurrentState();
        
        // 3 Bóng đèn
        gc.setFill(state == LightConstants.RED ? Color.RED : Color.web("#555"));
        gc.fillOval(-spacing - lightSize / 2, lightY, lightSize, lightSize);
        
        gc.setFill(state == LightConstants.YELLOW ? Color.YELLOW : Color.web("#555"));
        gc.fillOval(-lightSize / 2, lightY, lightSize, lightSize);
        
        gc.setFill(state == LightConstants.GREEN ? Color.LIME : Color.web("#555"));
        gc.fillOval(spacing - lightSize / 2, lightY, lightSize, lightSize);
        
        // Strategy hiển thị đếm ngược thời gian
        String countText = light.getDisplayText();
        if (!countText.isEmpty()) {
            gc.setFill(Color.WHITE);
            gc.fillText(countText, -5 * scale, lightY - 10 * scale); 
        }

        gc.restore();
    }

    /**
     * (Tùy chọn) Vẽ đèn giao thông đứng sát lề đường
     */
    public void renderTrafficLightBase(TrafficLights light, double x, double y, double scale) {
        double width = 14 * scale;
        double height = 35 * scale;
        double radius = 8 * scale;
        double padding = 3 * scale;

        gc.setFill(Color.web("#2c3e50")); 
        gc.fillRoundRect(x - width / 2, y - height / 2, width, height, 5 * scale, 5 * scale);

        gc.setStroke(Color.web("#34495e"));
        gc.setLineWidth(4 * scale);
        gc.strokeLine(x, y + height / 2, x, y + height / 2 + 15 * scale);

        int state = light.getCurrentState();
        gc.setFill(state == LightConstants.RED ? Color.RED : Color.web("#4d0000"));
        gc.fillOval(x - radius / 2, y - height / 2 + padding, radius, radius);

        gc.setFill(state == LightConstants.YELLOW ? Color.YELLOW : Color.web("#4d4d00"));
        gc.fillOval(x - radius / 2, y - height / 2 + padding + radius + 2 * scale, radius, radius);

        gc.setFill(state == LightConstants.GREEN ? Color.LIME : Color.web("#004d00"));
        gc.fillOval(x - radius / 2, y - height / 2 + padding + (radius + 2 * scale) * 2, radius, radius);
        
        renderGlow(light, x, y, radius, scale);

        String countText = light.getDisplayText();
        if (!countText.isEmpty()) {
            gc.setFill(Color.WHITE);
            gc.fillText(countText, x - 5 * scale, y - height / 2 - 5 * scale); 
        }
    }

    /**
     * Hiệu ứng quầng sáng (Glow) cho đèn đang bật sáng
     */
    private void renderGlow(TrafficLights light, double x, double y, double radius, double scale) {
        int state = light.getCurrentState();
        double height = 35 * scale;
        double padding = 3 * scale;
        double glowX = x - radius / 2;
        double glowY = 0;

        if (state == LightConstants.RED) {
            gc.setStroke(Color.web("#ff0000", 0.4));
            glowY = y - height / 2 + padding;
        } else if (state == LightConstants.YELLOW) {
            gc.setStroke(Color.web("#ffff00", 0.4));
            glowY = y - height / 2 + padding + radius + 2 * scale;
        } else if (state == LightConstants.GREEN) {
            gc.setStroke(Color.web("#00ff00", 0.4));
            glowY = y - height / 2 + padding + (radius + 2 * scale) * 2;
        }

        if (glowY != 0) {
            gc.setLineWidth(2 * scale);
            gc.strokeOval(glowX - 2 * scale, glowY - 2 * scale, radius + 4 * scale, radius + 4 * scale);
        }
    }
}