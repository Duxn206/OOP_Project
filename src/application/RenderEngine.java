// File: RenderEngine.java
package application;

import java.util.List;

public interface RenderEngine {
    // Gom chung thành 1 hàm cho Controller gọi cho gọn
    void renderAll(CityMap cityMap, List<Vehicles> vehicles);
    
    void clearScreen();
    void renderMap(CityMap cityMap);
    void renderVehicles(List<Vehicles> vehicles);

    void setZoom(double zoom);
}