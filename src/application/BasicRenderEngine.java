package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import java.util.List;
import javafx.scene.shape.StrokeLineCap;

public class BasicRenderEngine implements RenderEngine {
    
    protected GraphicsContext gc;
    protected double currentZoom = 0.45; 

    protected Paint backgroundPaint = Color.web("#2d5a1b"); // Cỏ
    protected Paint roadPaint = Color.web("#34495e");       // Nhựa đường
package application;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import java.util.List;
import javafx.scene.shape.StrokeLineCap;

public class BasicRenderEngine implements RenderEngine {
    
    protected GraphicsContext gc;
    protected double currentZoom = 0.45; 

    protected Paint backgroundPaint = Color.web("#2d5a1b"); // Cỏ
    protected Paint roadPaint = Color.web("#34495e");       // Nhựa đường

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
        gc.clearRect(0, 0, 5000, 4000);
    }

    // ========================================================================
    // PHẦN 1: VẼ BẢN ĐỒ (NỀN, ĐƯỜNG, GIAO LỘ)
    // ========================================================================
    
    @Override
    public void renderMap(CityMap cityMap) {
        gc.setFill(backgroundPaint);
        gc.fillRect(0, 0, 5000 * currentZoom, 4000 * currentZoom);

        if (cityMap.getRoadSegments() != null) {
            for (RoadSegment seg : cityMap.getRoadSegments()) {
                renderRoadSegment(seg, currentZoom);
            }
        }
        if (cityMap.getJunctions() != null) {
            for (Junction j : cityMap.getJunctions()) {
                renderJunction(j, currentZoom);
            }
        }
    }

    private void renderRoadSegment(RoadSegment seg, double scale) {
        double x1 = seg.getStartX(); double y1 = seg.getStartY();
        double x2 = seg.getEndX();   double y2 = seg.getEndY();
        
        double len = Math.hypot(x2 - x1, y2 - y1);
        if (len < 1.0) return;

        double trimStart = seg.getStartJunction().getJunctionRadius();
        double trimEnd   = seg.getEndJunction().getJunctionRadius();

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

            gc.setStroke(Color.WHITE);
            gc.setLineWidth(Math.max(0.8, 1.5 * scale));
            gc.setLineDashes(25 * scale, 25 * scale);
            double laneStep = (seg.getWidth() * scale) / 6.0; 
            
            for (int i = 1; i <= 2; i++) {
                double offset = i * laneStep;
                gc.strokeLine(lsx * scale + nx * offset, lsy * scale + ny * offset, lex * scale + nx * offset, ley * scale + ny * offset);
                gc.strokeLine(lsx * scale - nx * offset, lsy * scale - ny * offset, lex * scale - nx * offset, ley * scale - ny * offset);
            }

            gc.setLineDashes(0);
            gc.setStroke(Color.web("#f1c40f"));
            gc.setLineWidth(Math.max(1.2, 2.5 * scale));
            double doubleLineGap = 2.5 * scale;
            
            gc.strokeLine(lsx * scale + nx * doubleLineGap, lsy * scale + ny * doubleLineGap, lex * scale + nx * doubleLineGap, ley * scale + ny * doubleLineGap);
            gc.strokeLine(lsx * scale - nx * doubleLineGap, lsy * scale - ny * doubleLineGap, lex * scale - nx * doubleLineGap, ley * scale - ny * doubleLineGap);
        }
        gc.setLineDashes(0);
    }

    private void renderJunction(Junction j, double scale) {
        double sw = j.getRoadWidth() * scale;
        double half = sw / 2;
        double cx = j.getX() * scale; double cy = j.getY() * scale;
        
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

            int steps = 25; 
            double laneStep = sw / 6.0;
            double doubleLineGap = 2.5 * scale;
            double[] offsets = { -2 * laneStep, -laneStep, -doubleLineGap, doubleLineGap, laneStep, 2 * laneStep };
            
            for (double offset : offsets) {
                if (Math.abs(offset) == doubleLineGap) {
                    gc.setStroke(Color.web("#f1c40f")); gc.setLineDashes(null); gc.setLineWidth(Math.max(1.2, 2.5 * scale));
                } else {
                    gc.setStroke(Color.WHITE); gc.setLineDashes(25 * scale, 25 * scale); gc.setLineWidth(Math.max(0.8, 1.5 * scale));
                }

                gc.beginPath();
                for (int i = 0; i <= steps; i++) {
                    double t = (double) i / steps; double u = 1.0 - t;
                    double bx = u * u * p1x + 2 * u * t * cx + t * t * p2x;
                    double by = u * u * p1y + 2 * u * t * cy + t * t * p2y;
                    
                    double tx = 2 * u * (cx - p1x) + 2 * t * (p2x - cx);
                    double ty = 2 * u * (cy - p1y) + 2 * t * (p2y - cy);
                    double len = Math.hypot(tx, ty);
                    double nx = -ty / len; double ny = tx / len;
                    
                    double ox = bx + nx * offset; double oy = by + ny * offset;
                    
                    if (i == 0) gc.moveTo(ox, oy);
                    else gc.lineTo(ox, oy);
                }
                gc.stroke(); 
            }
            gc.setLineDashes(null); 
            return; 
        }

        gc.setFill(roadPaint);
        double coreRadius = j.getJunctionRadius() * scale;
        double coreSize = coreRadius * 2; 
        gc.fillOval(cx - coreRadius, cy - coreRadius, coreSize, coreSize);
        
        if (j instanceof CustomJunction || j instanceof Sixway || j.getArmCount() == 3) {
            double islandRadius = coreRadius * 0.55;
            double islandSize = islandRadius * 2;

            gc.setFill(Color.web("#225522")); 
            gc.fillOval(cx - islandRadius, cy - islandRadius, islandSize, islandSize);

            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1.5 * scale);
            gc.strokeOval(cx - islandRadius, cy - islandRadius, islandSize, islandSize);
            
            double laneRadius = coreRadius * 0.77; 
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2 * scale); 
            gc.setLineDashes(15 * scale, 15 * scale); 
            gc.strokeOval(cx - laneRadius, cy - laneRadius, laneRadius * 2, laneRadius * 2);
            gc.setLineDashes(null); 
        }
        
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
            double offset = j.getJunctionRadius() * scale * 1.05; 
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

            // --- MỚI THÊM: HIỆU ỨNG HIGHLIGHT CHO XE MỚI SPAWN ---
            if (v.isNewlySpawned()) {
                // Tạo hiệu ứng nhấp nháy bằng cách thay đổi độ mờ (alpha)
                double alpha = (Math.sin(System.currentTimeMillis() / 100.0) + 1.0) / 2.0; 
                gc.setGlobalAlpha(alpha); 
                
                
                gc.setStroke(Color.CYAN); // Màu vòng sáng
                gc.setLineWidth(3 * scale);
                double haloSize = Math.max(v.width, v.height) * scale + (15 * scale); 
                gc.strokeOval(-haloSize / 2, -haloSize / 2, haloSize, haloSize);
                
                gc.setGlobalAlpha(1.0); // Khôi phục lại độ mờ bình thường để vẽ thân xe
            }
            // --------------------------------------------------------

            switch (v.getType()) {
                case "Car": gc.setFill(Color.GREEN); break;
                case "Ambulance": gc.setFill(Color.WHITE); break;
                case "Bus": gc.setFill(Color.ORANGE); break;
                case "MotorBike": gc.setFill(Color.YELLOW); break; 
                case "FireTruck": gc.setFill(Color.FIREBRICK); break; 
                case "PoliceCar": gc.setFill(Color.DARKBLUE); break; 
                default: gc.setFill(Color.GRAY);
            }

            gc.fillRect(-v.width * scale / 2, -v.height * scale / 2, v.width * scale, v.height * scale);
            gc.setFill(Color.LIGHTBLUE);
            gc.fillRect(v.width * scale / 6, -v.height * scale / 2, v.width * scale / 3, v.height * scale);
            
            if (v.isEmergency) {
                if (v.getType().equals("PoliceCar")) {
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.BLUE);
                } else if (v.getType().equals("FireTruck")) {
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.YELLOW);
                } else {
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.WHITE);
                }
                gc.fillRect(-5 * scale, -5 * scale, 10 * scale, 10 * scale); 
            }
            gc.restore();

            double textX = v.x * scale;
            double textY = (v.y * scale) - 12;

            gc.setFill(Color.WHITE);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(0.7);

            gc.setFont(javafx.scene.text.Font.font(30 * scale));

            String label =
                    "#" + v.getVehicleId()
                    + " "
                    + v.getType();

            gc.strokeText(label, textX, textY);
            gc.fillText(label, textX, textY);}}

    // ========================================================================
    // PHẦN 3: VẼ ĐÈN TÍN HIỆU
    // ========================================================================
    private void renderTrafficLightGantry(TrafficLights light, double x, double y, double scale, double rotation, double roadWidth) {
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
            gc.setFill(Color.WHITE);
            gc.fillText(countText, -5 * scale, lightY - 10 * scale); 
        }
        gc.restore();
    }
}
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
        gc.clearRect(0, 0, 5000, 4000);
    }

    // ========================================================================
    // PHẦN 1: VẼ BẢN ĐỒ (NỀN, ĐƯỜNG, GIAO LỘ)
    // ========================================================================
    
    @Override
    public void renderMap(CityMap cityMap) {
        gc.setFill(backgroundPaint);
        gc.fillRect(0, 0, 5000 * currentZoom, 4000 * currentZoom);

        if (cityMap.getRoadSegments() != null) {
            for (RoadSegment seg : cityMap.getRoadSegments()) {
                renderRoadSegment(seg, currentZoom);
            }
        }
        if (cityMap.getJunctions() != null) {
            for (Junction j : cityMap.getJunctions()) {
                renderJunction(j, currentZoom);
            }
        }
    }

    private void renderRoadSegment(RoadSegment seg, double scale) {
        double x1 = seg.getStartX(); double y1 = seg.getStartY();
        double x2 = seg.getEndX();   double y2 = seg.getEndY();
        
        double len = Math.hypot(x2 - x1, y2 - y1);
        if (len < 1.0) return;

        double trimStart = seg.getStartJunction().getJunctionRadius();
        double trimEnd   = seg.getEndJunction().getJunctionRadius();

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

            gc.setStroke(Color.WHITE);
            gc.setLineWidth(Math.max(0.8, 1.5 * scale));
            gc.setLineDashes(25 * scale, 25 * scale);
            double laneStep = (seg.getWidth() * scale) / 6.0; 
            
            for (int i = 1; i <= 2; i++) {
                double offset = i * laneStep;
                gc.strokeLine(lsx * scale + nx * offset, lsy * scale + ny * offset, lex * scale + nx * offset, ley * scale + ny * offset);
                gc.strokeLine(lsx * scale - nx * offset, lsy * scale - ny * offset, lex * scale - nx * offset, ley * scale - ny * offset);
            }

            gc.setLineDashes(0);
            gc.setStroke(Color.web("#f1c40f"));
            gc.setLineWidth(Math.max(1.2, 2.5 * scale));
            double doubleLineGap = 2.5 * scale;
            
            gc.strokeLine(lsx * scale + nx * doubleLineGap, lsy * scale + ny * doubleLineGap, lex * scale + nx * doubleLineGap, ley * scale + ny * doubleLineGap);
            gc.strokeLine(lsx * scale - nx * doubleLineGap, lsy * scale - ny * doubleLineGap, lex * scale - nx * doubleLineGap, ley * scale - ny * doubleLineGap);
        }
        gc.setLineDashes(0);
    }

    private void renderJunction(Junction j, double scale) {
        double sw = j.getRoadWidth() * scale;
        double half = sw / 2;
        double cx = j.getX() * scale; double cy = j.getY() * scale;
        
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

            int steps = 25; 
            double laneStep = sw / 6.0;
            double doubleLineGap = 2.5 * scale;
            double[] offsets = { -2 * laneStep, -laneStep, -doubleLineGap, doubleLineGap, laneStep, 2 * laneStep };
            
            for (double offset : offsets) {
                if (Math.abs(offset) == doubleLineGap) {
                    gc.setStroke(Color.web("#f1c40f")); gc.setLineDashes(null); gc.setLineWidth(Math.max(1.2, 2.5 * scale));
                } else {
                    gc.setStroke(Color.WHITE); gc.setLineDashes(25 * scale, 25 * scale); gc.setLineWidth(Math.max(0.8, 1.5 * scale));
                }

                gc.beginPath();
                for (int i = 0; i <= steps; i++) {
                    double t = (double) i / steps; double u = 1.0 - t;
                    double bx = u * u * p1x + 2 * u * t * cx + t * t * p2x;
                    double by = u * u * p1y + 2 * u * t * cy + t * t * p2y;
                    
                    double tx = 2 * u * (cx - p1x) + 2 * t * (p2x - cx);
                    double ty = 2 * u * (cy - p1y) + 2 * t * (p2y - cy);
                    double len = Math.hypot(tx, ty);
                    double nx = -ty / len; double ny = tx / len;
                    
                    double ox = bx + nx * offset; double oy = by + ny * offset;
                    
                    if (i == 0) gc.moveTo(ox, oy);
                    else gc.lineTo(ox, oy);
                }
                gc.stroke(); 
            }
            gc.setLineDashes(null); 
            return; 
        }

        gc.setFill(roadPaint);
        double coreRadius = j.getJunctionRadius() * scale;
        double coreSize = coreRadius * 2; 
        gc.fillOval(cx - coreRadius, cy - coreRadius, coreSize, coreSize);
        
        if (j instanceof CustomJunction || j instanceof Sixway || j.getArmCount() == 3) {
            double islandRadius = coreRadius * 0.55;
            double islandSize = islandRadius * 2;

            gc.setFill(Color.web("#225522")); 
            gc.fillOval(cx - islandRadius, cy - islandRadius, islandSize, islandSize);

            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1.5 * scale);
            gc.strokeOval(cx - islandRadius, cy - islandRadius, islandSize, islandSize);
            
            double laneRadius = coreRadius * 0.77; 
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2 * scale); 
            gc.setLineDashes(15 * scale, 15 * scale); 
            gc.strokeOval(cx - laneRadius, cy - laneRadius, laneRadius * 2, laneRadius * 2);
            gc.setLineDashes(null); 
        }
        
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
            double offset = j.getJunctionRadius() * scale * 1.05; 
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

            // --- MỚI THÊM: HIỆU ỨNG HIGHLIGHT CHO XE MỚI SPAWN ---
            if (v.isNewlySpawned()) {
                // Tạo hiệu ứng nhấp nháy bằng cách thay đổi độ mờ (alpha)
                double alpha = (Math.sin(System.currentTimeMillis() / 100.0) + 1.0) / 2.0; 
                gc.setGlobalAlpha(alpha); 
                
                gc.setStroke(Color.CYAN); // Màu vòng sáng
                gc.setLineWidth(3 * scale);
                double haloSize = Math.max(v.width, v.height) * scale + (15 * scale); 
                gc.strokeOval(-haloSize / 2, -haloSize / 2, haloSize, haloSize);
                
                gc.setGlobalAlpha(1.0); // Khôi phục lại độ mờ bình thường để vẽ thân xe
            }
            // --------------------------------------------------------

            switch (v.getType()) {
                case "Car": gc.setFill(Color.GREEN); break;
                case "Ambulance": gc.setFill(Color.WHITE); break;
                case "Bus": gc.setFill(Color.ORANGE); break;
                case "MotorBike": gc.setFill(Color.YELLOW); break; 
                case "FireTruck": gc.setFill(Color.FIREBRICK); break; 
                case "PoliceCar": gc.setFill(Color.DARKBLUE); break; 
                default: gc.setFill(Color.GRAY);
            }

            gc.fillRect(-v.width * scale / 2, -v.height * scale / 2, v.width * scale, v.height * scale);
            gc.setFill(Color.LIGHTBLUE);
            gc.fillRect(v.width * scale / 6, -v.height * scale / 2, v.width * scale / 3, v.height * scale);
            
            if (v.isEmergency) {
                if (v.getType().equals("PoliceCar")) {
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.BLUE);
                } else if (v.getType().equals("FireTruck")) {
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.YELLOW);
                } else {
                    if (System.currentTimeMillis() % 400 < 200) gc.setFill(Color.RED);
                    else gc.setFill(Color.WHITE);
                }
                gc.fillRect(-5 * scale, -5 * scale, 10 * scale, 10 * scale); 
            }
            gc.restore(); 
            gc.setFill(Color.WHITE);
            gc.fillText(v.getType(), v.x * scale, (v.y * scale) - 5);
        }
    }

    // ========================================================================
    // PHẦN 3: VẼ ĐÈN TÍN HIỆU
    // ========================================================================
    private void renderTrafficLightGantry(TrafficLights light, double x, double y, double scale, double rotation, double roadWidth) {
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
            gc.setFill(Color.WHITE);
            gc.fillText(countText, -5 * scale, lightY - 10 * scale); 
        }
        gc.restore();
    }
}
