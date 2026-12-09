/*
 * Công dụng: Vật phẩm Tim hồi máu (xuất hiện ngẫu nhiên vị trí & thời gian).
 * Lưu ý: Vòng đời gồm 3 giai đoạn dùng 3 sprite sheet tách từ heart.png:
 *        - SPAWNING: chạy hoạt ảnh hiện lên (5 frame).
 *        - ACTIVE: quay qua lại (6 frame) kết hợp chuyển động lên xuống trong 5 giây.
 *        - DESTROYING: chạy hoạt ảnh vỡ/biến mất (6 frame) khi hết 5 giây hoặc sau khi Player ăn (+8 HP).
 * Dependencies: core.Constants, entities.Entity, entities.Player, utils.AssetManager, utils.Collision.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.utils.AssetManager;
import com.SOOP.husterfight.utils.Collision;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class HeartPickup extends Entity {

    public enum Phase {
        SPAWNING,
        ACTIVE,
        DESTROYING
    }

    private final double baseY;
    private Phase phase = Phase.SPAWNING;
    private double stateTimer = 0.0;
    private double animTimer = 0.0;
    private int animFrame = 0;
    private boolean collected = false;

    public HeartPickup(double x, double y) {
        super(x, y, Constants.HEART_SIZE, Constants.HEART_SIZE, 1);
        this.baseY = y;
    }

    /**
     * Cập nhật chuyển trạng thái: Hiện (5 frame) -> Quay + Lên xuống (5 giây) -> Biến mất (6 frame).
     */
    @Override
    public void update(double deltaTime) {
        if (!active) return;

        stateTimer += deltaTime;
        animTimer += deltaTime;

        switch (phase) {
            case SPAWNING -> {
                while (animTimer >= Constants.HEART_SPAWN_FRAME_DURATION) {
                    animTimer -= Constants.HEART_SPAWN_FRAME_DURATION;
                    animFrame++;
                    if (animFrame >= 5) {
                        phase = Phase.ACTIVE;
                        stateTimer = 0.0;
                        animTimer = 0.0;
                        animFrame = 0;
                        break;
                    }
                }
            }
            case ACTIVE -> {
                // Nhấp nhô lên xuống mượt mà và quay qua lại trong 5 giây
                this.y = baseY + Math.sin(stateTimer * Constants.HEART_BOB_FREQUENCY) * Constants.HEART_BOB_AMPLITUDE;
                while (animTimer >= Constants.HEART_SPIN_FRAME_DURATION) {
                    animTimer -= Constants.HEART_SPIN_FRAME_DURATION;
                    animFrame = (animFrame + 1) % 6;
                }
                if (stateTimer >= Constants.HEART_LIFETIME) {
                    startDestroy();
                }
            }
            case DESTROYING -> {
                while (animTimer >= Constants.HEART_DESTROY_FRAME_DURATION) {
                    animTimer -= Constants.HEART_DESTROY_FRAME_DURATION;
                    animFrame++;
                    if (animFrame >= 6) {
                        active = false;
                        break;
                    }
                }
            }
        }
    }

    /**
     * Bắt đầu hiệu ứng biến mất (vỡ tan).
     */
    public void startDestroy() {
        if (phase == Phase.DESTROYING) return;
        this.phase = Phase.DESTROYING;
        this.stateTimer = 0.0;
        this.animTimer = 0.0;
        this.animFrame = 0;
    }

    /**
     * Kiểm tra Player chạm vào tim: nếu ăn được thì hồi 8 máu đúng 1 lần và biến mất ngay lập tức.
     * @return true nếu vừa ăn thành công
     */
    public boolean tryCollect(Player player) {
        if (!active || collected || phase == Phase.DESTROYING || player == null || !player.isActive()) {
            return false;
        }
        if (Collision.check(this, player)) {
            collected = true;
            player.heal(Constants.HEART_HEAL_AMOUNT);
            this.active = false;
            return true;
        }
        return false;
    }

    /**
     * Vẽ tim theo giai đoạn hiện tại (hiện -> quay -> hủy).
     */
    @Override
    public void render(GraphicsContext gc) {
        if (!active) return;

        String path = switch (phase) {
            case SPAWNING -> Constants.IMG_HEART_SPAWN;
            case ACTIVE -> Constants.IMG_HEART_SPIN;
            case DESTROYING -> Constants.IMG_HEART_DESTROY;
        };
        Image sheet = AssetManager.getImage(path);
        if (sheet != null) {
            int frameSize = Constants.HEART_SPRITE_FRAME_SIZE;
            int totalFrames = Math.max(1, (int) (sheet.getWidth() / frameSize));
            int frameIdx = Math.min(totalFrames - 1, Math.max(0, animFrame));
            boolean prevSmoothing = gc.isImageSmoothing();
            gc.setImageSmoothing(false);
            gc.drawImage(sheet, frameIdx * frameSize, 0, frameSize, frameSize, x, y, width, height);
            gc.setImageSmoothing(prevSmoothing);
        } else {
            gc.setFill(phase == Phase.DESTROYING ? Color.LIGHTPINK : Color.CRIMSON);
            gc.fillOval(x, y, width, height);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2);
            gc.strokeOval(x, y, width, height);
        }
    }

    public Phase getPhase() { return phase; }
    public boolean isCollected() { return collected; }
    public int getAnimFrame() { return animFrame; }
    public double getBaseY() { return baseY; }
}
