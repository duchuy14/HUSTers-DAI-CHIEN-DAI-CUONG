/*
 * Công dụng: Cung cấp các hàm kiểm tra va chạm (AABB / Hitbox) giữa các thực thể.
 * Lưu ý: Dùng getHitbox() của từng thực thể để hỗ trợ hitbox thu nhỏ riêng (ví dụ Boss nhỏ hơn 1.5x).
 * Dependencies: entities.Entity, javafx.geometry.Rectangle2D.
 */
package com.SOOP.husterfight.utils;

import com.SOOP.husterfight.entities.Entity;
import javafx.geometry.Rectangle2D;

public final class Collision {

    private Collision() {
        // Ngăn khởi tạo instance từ class tiện ích
    }

    /**
     * Kiểm tra va chạm hình chữ nhật (AABB) theo hitbox thực tế của 2 thực thể.
     */
    public static boolean check(Entity a, Entity b) {
        if (a == null || b == null || !a.isActive() || !b.isActive()) {
            return false;
        }
        return a.getHitbox().intersects(b.getHitbox());
    }

    /**
     * Kiểm tra va chạm với vùng hitbox thu nhỏ (padding tính bằng pixel).
     * Hữu ích khi ảnh nhân vật có viền rỗng xung quanh, giúp trải nghiệm né đạn công bằng hơn.
     */
    public static boolean checkWithPadding(Entity a, Entity b, double padding) {
        if (a == null || b == null || !a.isActive() || !b.isActive()) {
            return false;
        }
        Rectangle2D boxA = a.getHitbox();
        Rectangle2D boxB = b.getHitbox();

        double ax = boxA.getMinX() + padding;
        double ay = boxA.getMinY() + padding;
        double aw = Math.max(0, boxA.getWidth() - padding * 2);
        double ah = Math.max(0, boxA.getHeight() - padding * 2);

        double bx = boxB.getMinX() + padding;
        double by = boxB.getMinY() + padding;
        double bw = Math.max(0, boxB.getWidth() - padding * 2);
        double bh = Math.max(0, boxB.getHeight() - padding * 2);

        return ax < bx + bw
            && ax + aw > bx
            && ay < by + bh
            && ay + ah > by;
    }

    /**
     * Kiểm tra thực thể đã bay hoàn toàn ra khỏi màn hình chưa (dùng để hủy đạn/quái).
     */
    public static boolean isOutOfBounds(Entity entity, double screenWidth, double screenHeight) {
        return entity.getX() + entity.getWidth() < 0
            || entity.getX() > screenWidth
            || entity.getY() + entity.getHeight() < 0
            || entity.getY() > screenHeight;
    }
}
