package application.map;

public interface LightDisplayStrategy {
    /**
     * Hàm quyết định xem đèn sẽ hiển thị chữ gì
     * @param currentState Trạng thái hiện tại của đèn (Xanh, Đỏ, Vàng)
     * @param ticksRemaining Số giây (hoặc tick) còn lại của đèn
     * @return Chuỗi để vẽ lên màn hình
     */
    String getDisplayText(int currentState, int ticksRemaining);
}