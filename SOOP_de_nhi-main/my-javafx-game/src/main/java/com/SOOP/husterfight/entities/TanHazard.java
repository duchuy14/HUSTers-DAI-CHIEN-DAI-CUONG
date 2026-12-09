/*
 * Công dụng: Đại diện cho bẫy đường đồ thị hàm tan (`y = y0 - A * tan(k * (x - x0))`) xuất hiện ở Phase 3.
 * Lưu ý: Trước khi gây sát thương, đường tan có giai đoạn cảnh báo nhấp nháy (`WARNING`) để người chơi né tránh;
 *        sau đó chuyển sang trạng thái kích hoạt (`ACTIVE`) gây mất máu khi nhân vật chạm vào.
 * Dependencies: core.Constants, entities.Player, javafx.scene.canvas.GraphicsContext.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class TanHazard {

    private final double centerX;
    private final double centerY;
    private final double scaleY;
    private final double freqX;
    private final double warningDuration;
    private final double activeDuration;
    private final double hitRadius;
    private final int damage;

    private double elapsedTime = 0.0;
    private double hitCooldownTimer = 0.0;
    private boolean active = true;

    public TanHazard(double centerX, double centerY, double scaleY, double freqX, int damage) {
        this(centerX, centerY, scaleY, freqX,
                Constants.BOSS_TAN_WARNING_DURATION,
                Constants.BOSS_TAN_ACTIVE_DURATION,
                Constants.BOSS_TAN_THICKNESS,
                damage);
    }

    public TanHazard(double centerX, double centerY, double scaleY, double freqX,
                     double warningDuration, double activeDuration, double hitRadius, int damage) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.scaleY = Math.max(20.0, scaleY);
        this.freqX = Math.max(0.004, freqX);
        this.warningDuration = Math.max(0.1, warningDuration);
        this.activeDuration = Math.max(0.1, activeDuration);
        this.hitRadius = Math.max(2.0, hitRadius);
        this.damage = damage;
    }

    /**
     * Tính hoành độ `x` của đường tan tại tung độ `y` theo phương trình nghịch đảo
     * `x(y) = x0 + (1 / k) * atan((y0 - y) / A)`.
     */
    public double getXAtY(double y) {
        return centerX + Math.atan((centerY - y) / scaleY) / freqX;
    }

    /**
     * Cập nhật bộ đếm cảnh báo -> kích hoạt -> hết hiệu lực.
     */
    public void update(double deltaTime) {
        if (!active) {
            return;
        }
        elapsedTime += deltaTime;
        if (hitCooldownTimer > 0.0) {
            hitCooldownTimer = Math.max(0.0, hitCooldownTimer - deltaTime);
        }
        if (elapsedTime >= warningDuration + activeDuration) {
            active = false;
        }
    }

    /**
     * Đang trong giai đoạn cảnh báo nhấp nháy (chưa gây sát thương).
     */
    public boolean isWarning() {
        return active && elapsedTime < warningDuration;
    }

    /**
     * Đã qua giai đoạn cảnh báo và đang gây sát thương khi chạm vào.
     */
    public boolean isDamaging() {
        return active && elapsedTime >= warningDuration && elapsedTime < warningDuration + activeDuration;
    }

    /**
     * Kiểm tra Player có chạm vào đường tan khi đường tan đang kích hoạt hay không.
     */
    public boolean checkCollision(Player player) {
        if (!isDamaging() || player == null || !player.isActive()) {
            return false;
        }

        double left = player.getX();
        double right = player.getX() + player.getWidth();
        double top = player.getY();
        double bottom = player.getY() + player.getHeight();

        double sampleStartY = Math.max(0.0, top - hitRadius);
        double sampleEndY = Math.min(Constants.GROUND_Y, bottom + hitRadius);
        double rSq = hitRadius * hitRadius;

        for (double sy = sampleStartY; sy <= sampleEndY; sy += 6.0) {
            if (isPointWithinPlayerRadius(getXAtY(sy), sy, left, right, top, bottom, rSq)) {
                return true;
            }
        }
        return isPointWithinPlayerRadius(getXAtY(sampleEndY), sampleEndY, left, right, top, bottom, rSq);
    }

    private boolean isPointWithinPlayerRadius(double px, double py,
                                              double left, double right, double top, double bottom,
                                              double radiusSq) {
        double closestX = Math.max(left, Math.min(px, right));
        double closestY = Math.max(top, Math.min(py, bottom));
        double dx = px - closestX;
        double dy = py - closestY;
        return dx * dx + dy * dy <= radiusSq;
    }

    /**
     * Xác nhận gây sát thương một nhịp (tránh trừ máu liên tục mỗi frame).
     */
    public boolean consumeHitIfReady() {
        if (hitCooldownTimer > 0.0) {
            return false;
        }
        hitCooldownTimer = 0.65;
        return true;
    }

    /**
     * Vẽ đường tan: nhấp nháy cảnh báo màu vàng/cam trước, sau đó phát sáng đỏ/tím khi kích hoạt.
     */
    public void render(GraphicsContext gc) {
        if (!active) {
            return;
        }

        double xBottom = getXAtY(Constants.GROUND_Y);
        double xTop = getXAtY(0.0);
        double minX = Math.min(xBottom, xTop);
        double maxX = Math.max(xBottom, xTop);
        double drawW = Math.max(40.0, (maxX - minX) + hitRadius * 2.0);
        double drawX = (minX + maxX) / 2.0 - drawW / 2.0;

        if (isWarning()) {
            // Nhấp nháy nhanh hơn khi sắp kích hoạt
            double blinkPhase = Math.sin(elapsedTime * 26.0);
            if (blinkPhase < -0.15) {
                return;
            }
            double progress = elapsedTime / warningDuration;
            double alpha = 0.45 + 0.45 * progress;

            Image warnImg = AssetManager.getImage(Constants.IMG_BOSS_1_SKILL3_WARNING);
            if (warnImg != null) {
                double prevAlpha = gc.getGlobalAlpha();
                boolean prevSmoothing = gc.isImageSmoothing();
                gc.setGlobalAlpha(Math.min(1.0, alpha + 0.1));
                gc.setImageSmoothing(false);
                gc.drawImage(warnImg, drawX, 0, drawW, Constants.GROUND_Y);
                gc.setImageSmoothing(prevSmoothing);
                gc.setGlobalAlpha(prevAlpha);
            } else {
                // Vẽ 2 đường tiệm cận đứng mờ giúp nhận biết vùng đồ thị tan
                double asymptoteOffset = (Math.PI / 2.0) / freqX;
                gc.setStroke(Color.rgb(255, 215, 0, 0.22));
                gc.setLineWidth(1.5);
                gc.setLineDashes(6, 6);
                gc.strokeLine(centerX - asymptoteOffset, 0, centerX - asymptoteOffset, Constants.GROUND_Y);
                gc.strokeLine(centerX + asymptoteOffset, 0, centerX + asymptoteOffset, Constants.GROUND_Y);

                // Vẽ đường tan nhấp nháy nét đứt
                gc.setStroke(Color.rgb(255, 196, 0, alpha));
                gc.setLineWidth(3.0);
                gc.setLineDashes(12, 8);
                strokeTanCurve(gc);
                gc.setLineDashes();
            }

            return;
        }

        // Giai đoạn kích hoạt: ưu tiên vẽ bằng sprite skill 3, fallback về vẽ tia vector
        Image activeImg = AssetManager.getImage(Constants.IMG_BOSS_1_SKILL3);
        if (activeImg != null) {
            boolean prevSmoothing = gc.isImageSmoothing();
            gc.setImageSmoothing(false);
            gc.drawImage(activeImg, drawX, 0, drawW, Constants.GROUND_Y);
            gc.setImageSmoothing(prevSmoothing);
        } else {
            gc.setStroke(Color.rgb(220, 38, 127, 0.42));
            gc.setLineWidth(hitRadius * 1.8);
            strokeTanCurve(gc);

            gc.setStroke(Color.ORANGERED);
            gc.setLineWidth(hitRadius * 0.95);
            strokeTanCurve(gc);

            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2.0);
            strokeTanCurve(gc);
        }
    }

    private void strokeTanCurve(GraphicsContext gc) {
        double step = 10.0;
        gc.beginPath();
        gc.moveTo(getXAtY(0.0), 0.0);
        for (double y = step; y <= Constants.GROUND_Y; y += step) {
            gc.lineTo(getXAtY(y), y);
        }
        gc.lineTo(getXAtY(Constants.GROUND_Y), Constants.GROUND_Y);
        gc.stroke();
    }

    public boolean isActive() { return active; }
    public int getDamage() { return damage; }
    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }
}
