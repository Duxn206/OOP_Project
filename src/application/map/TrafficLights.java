package application.map;

/**
 * Lớp TrafficLights đại diện cho một cột đèn tín hiệu tại một nhánh đường.
 * Cột đèn không tự quyết định thời gian mà nhận trạng thái từ Junction cha (Master Clock).
 */
public class TrafficLights {
    
    // Trạng thái hiện tại của đèn (RED, YELLOW, GREEN theo LightConstants)
    private int currentState;
    
    // Số giây còn lại của trạng thái hiện tại 
    private int remainingSeconds; 
    
    // Chiến thuật hiển thị (Strategy Pattern): Quyết định cách in chữ ra màn hình
        private LightDisplayStrategy displayStrategy;

    /**
     * Khởi tạo cột đèn với trạng thái mặc định và chiến lược hiển thị.
     */
    public TrafficLights(int startState, LightDisplayStrategy displayStrategy) {
        this.currentState = startState;
        this.displayStrategy = displayStrategy;
    }

    /**
     * Hàm nhận lệnh đồng bộ từ Junction.
     * Đây là cầu nối giữa Master Clock (trung tâm) và đèn (ngoại vi).
     * @param state Trạng thái đèn mới (Đỏ/Vàng/Xanh).
     * @param remainingSeconds Số giây còn lại cho trạng thái này.
     */
    public void setSyncedState(int state, int remainingSeconds) {
        this.currentState = state;
        this.remainingSeconds = remainingSeconds;
    }

    // Trả về trạng thái đèn hiện tại cho Render Engine
    public int getCurrentState() { return currentState; }
    
    /**
     * Thay đổi chiến lược hiển thị (ví dụ: chuyển từ "Ẩn số" sang "Đếm ngược").
     */
    public void setDisplayStrategy(LightDisplayStrategy displayStrategy) {
        this.displayStrategy = displayStrategy;
    }

    /**
     * Trả về chuỗi văn bản để hiển thị trên bản đồ.
     * Sử dụng ủy nhiệm (Delegation) cho displayStrategy xử lý logic hiển thị.
     */
    public String getDisplayText() {
        if (displayStrategy != null) {
            return displayStrategy.getDisplayText(this.currentState, this.remainingSeconds);
        }
        return ""; // Trả về rỗng nếu không có chiến lược hiển thị
    }
}