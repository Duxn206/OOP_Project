package application.map;

public class ThreeWay extends Junction {
    // Ngã 3 truyền vào góc xuất phát để dễ xoay (ví dụ chữ T nằm ngang hay dọc)
    public ThreeWay(double x, double y, double startAngle) {
        super(x, y, 3, startAngle, 120); // Giả sử chiều rộng đường là 120
    }
}