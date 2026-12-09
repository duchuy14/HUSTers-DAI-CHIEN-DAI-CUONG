/*
 * Công dụng: Hiển thị thông tin HUD khi đang chiến đấu (thanh máu Player, thanh máu Boss, trạng thái Parry,
 *            tên Map hiện tại và nút MENU có thể bấm trực tiếp bằng chuột).
 * Lưu ý: Cập nhật nhẹ nhàng mỗi frame ngay trên GraphicsContext, không tạo Node JavaFX thừa.
 * Dependencies: core.Constants, core.Level, entities.Player, entities.Enemy, javafx.geometry.Rectangle2D.
 */
package com.SOOP.husterfight.ui;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.core.Level;
import com.SOOP.husterfight.entities.Enemy;
import com.SOOP.husterfight.entities.Player;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class HudOverlay {

    // Nút MENU góc trên bên phải (cho phép bấm chuột để mở Menu chọn Map / Thoát / Quay lại)
    private final Rectangle2D menuButtonBounds = new Rectangle2D(Constants.SCREEN_WIDTH - 150, 18, 130, 38);

    /**
     * Vẽ toàn bộ giao diện HUD trong lúc đang chơi.
     */
    public void render(GraphicsContext gc, Player player, Level level, double mouseX, double mouseY) {
        if (player == null || level == null) return;

        // 1. Thanh máu & thông tin Boss (góc trên bên trái)
        Enemy boss = level.getBoss();
        if (boss != null) {
            gc.setFill(Color.WHITE);
            gc.setFont(AssetManager.getGameFont(16));
            gc.fillText(boss.getBossName() + " (Phase " + boss.getPhase() + "/" + boss.getMaxPhase()
                    + " - " + boss.getHp() + "/" + boss.getMaxHp() + ")", 24, 30);

            Color barColor = switch (boss.getPhase()) {
                case 1 -> Color.CRIMSON;
                case 2 -> Color.DARKORANGE;
                default -> Color.MEDIUMORCHID;
            };
            drawBar(gc, 24, 40, 340, 18, boss.getHp(), boss.getMaxHp(), barColor);
        }

        // 2. Tên Map hiện tại (ở giữa phía trên)
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.LIGHTGOLDENRODYELLOW);
        gc.setFont(AssetManager.getGameFont(18));
        gc.fillText(level.getLevelName(), Constants.SCREEN_WIDTH / 2.0, 34);
        gc.setTextAlign(TextAlignment.LEFT);

        // 3. Nút MENU [ESC] (góc trên bên phải)
        boolean hovered = menuButtonBounds.contains(mouseX, mouseY);
        gc.setFill(hovered ? Color.web("#3b82f6") : Color.web("#1e293b"));
        gc.fillRoundRect(menuButtonBounds.getMinX(), menuButtonBounds.getMinY(),
                menuButtonBounds.getWidth(), menuButtonBounds.getHeight(), 8, 8);
        gc.setStroke(hovered ? Color.YELLOW : Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRoundRect(menuButtonBounds.getMinX(), menuButtonBounds.getMinY(),
                menuButtonBounds.getWidth(), menuButtonBounds.getHeight(), 8, 8);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);
        gc.setFont(AssetManager.getGameFont(15));
        gc.fillText("MENU [ESC]", menuButtonBounds.getMinX() + menuButtonBounds.getWidth() / 2.0, 42);
        gc.setTextAlign(TextAlignment.LEFT);

        // 4. Thanh máu Player & trạng thái Parry (góc dưới bên trái)
        gc.setFill(Color.WHITE);
        gc.setFont(AssetManager.getGameFont(15));
        gc.fillText("PLAYER HP: " + player.getHp() + "/" + player.getMaxHp(), 24, Constants.SCREEN_HEIGHT - 46);
        drawBar(gc, 24, Constants.SCREEN_HEIGHT - 38, 220, 16, player.getHp(), player.getMaxHp(), Color.LIMEGREEN);

        // Trạng thái Parry (Space)
        String parryText;
        Color parryColor;
        if (player.isParrying()) {
            parryText = "PARRY: ĐANG ĐỠ ĐÒN!";
            parryColor = Color.AQUA;
        } else if (player.getParryCooldownRemaining() <= 0) {
            parryText = "SPACE: PARRY SẴN SÀNG";
            parryColor = Color.LIGHTGREEN;
        } else {
            parryText = String.format("PARRY HỒI: %.1fs", player.getParryCooldownRemaining());
            parryColor = Color.ORANGE;
        }
        gc.setFill(parryColor);
        gc.setFont(AssetManager.getGameFont(15));
        gc.fillText(parryText, 270, Constants.SCREEN_HEIGHT - 24);

        // 5. Gợi ý phím tắt ở góc dưới phải
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Color.LIGHTGRAY);
        gc.setFont(AssetManager.getGameFont(13));
        gc.fillText("WASD/Mũi tên: Di chuyển & Ngồi | W/Up x2: Double Jump | X: Bắn | Shift: Dash",
                Constants.SCREEN_WIDTH - 20, Constants.SCREEN_HEIGHT - 22);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    /**
     * Kiểm tra chuột có click trúng nút MENU góc trên bên phải hay không.
     */
    public boolean isMenuButtonClicked(double mouseX, double mouseY) {
        return menuButtonBounds.contains(mouseX, mouseY);
    }

    private void drawBar(GraphicsContext gc, double x, double y, double w, double h, int current, int max, Color fill) {
        double ratio = Math.max(0.0, Math.min(1.0, (double) current / Math.max(1, max)));
        gc.setFill(Color.rgb(20, 20, 30, 0.85));
        gc.fillRect(x, y, w, h);
        gc.setFill(fill);
        gc.fillRect(x, y, w * ratio, h);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);
        gc.strokeRect(x, y, w, h);
    }
}
