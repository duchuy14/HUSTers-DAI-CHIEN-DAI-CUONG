/*
 * Công dụng: Định nghĩa các trạng thái chính của game (Menu, Đang chơi, Tạm dừng, Kết thúc).
 * Lưu ý: Giữ nguyên enum gọn nhẹ và không phụ thuộc JavaFX UI để dễ test bằng JUnit 5 (GameStateTest).
 * Dependencies: Không phụ thuộc package khác.
 */
package com.SOOP.husterfight.core;

public enum GameState {
    /** Màn hình Menu chính (Chơi, Chọn Map, Thoát). */
    MENU,

    /** Đang trong trận đấu với Boss. */
    PLAYING,

    /** Tạm dừng khi nhấn ESC hoặc nút MENU (có thể chọn Map, Main Menu, Thoát hoặc Tiếp tục). */
    PAUSED,

    /** Kết thúc trận (Thắng Boss hoặc Hết máu). */
    GAME_OVER;

    /**
     * Kiểm tra trạng thái hiện tại có đang chạy logic chiến đấu hay không.
     * @return true nếu đang ở PLAYING
     */
    public boolean isCombatActive() {
        return this == PLAYING;
    }
}
