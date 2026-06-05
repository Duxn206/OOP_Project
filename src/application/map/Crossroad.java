package application.map;

public class Crossroad extends Junction {
    // Ngã tư mặc định 4 nhánh, góc chênh lệch nhau 90 độ (0, 90, 180, 270)
    public Crossroad(double x, double y) {
        super(x, y, 4, 0, 120); 
    }
}