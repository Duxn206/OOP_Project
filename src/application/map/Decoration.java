// File: Decoration.java
package application.map;

public class Decoration {
    private double x;
    private double y;
    private String type; // "Tree", "Building1", "Building2", "RoundaboutTower"

    public Decoration(double x, double y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public String getType() { return type; }
}