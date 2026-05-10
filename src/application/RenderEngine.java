
package application;

import java.util.List;

public interface RenderEngine {
    void clearScreen();
    void renderMap(CityMap cityMap);
    void renderVehicles(List<Vehicles> vehicles);
    void renderAll(CityMap cityMap, List<Vehicles> vehicles);
}