// File: Corner.java
package application;

public class Corner extends Junction {
    private double angle1;
    private double angle2;

    public Corner(double x, double y, double a1, double a2) {
        // Góc bắt đầu là a1, đường rộng 120, số nhánh là 2
        super(x, y, 2, a1, 120); 
        this.angle1 = a1;
        this.angle2 = a2;
    }

    public double getAngle1() { return angle1; }
    public double getAngle2() { return angle2; }
}