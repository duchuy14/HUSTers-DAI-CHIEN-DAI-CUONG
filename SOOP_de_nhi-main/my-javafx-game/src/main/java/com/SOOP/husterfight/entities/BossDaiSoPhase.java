/*
 * Công dụng: Giao diện (interface) chung cho từng Phase của Boss Đại Số (Map 2).
 * Lưu ý: Mỗi Phase cài đặt một lớp riêng (BossDaiSoPhase1, BossDaiSoPhase2, BossDaiSoPhase3)
 *        để nhiều người làm song song từng Phase mà không bị merge conflict.
 * Dependencies: entities.BossDaiSo, entities.Player, entities.Bullet, entities.MatrixExplosionHazard, entities.TanHazard, javafx.geometry.Rectangle2D, javafx.scene.canvas.GraphicsContext.
 */
package com.SOOP.husterfight.entities;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.Collections;
import java.util.List;

public interface BossDaiSoPhase {

    /**
     * Khởi tạo / đặt lại thông số và bộ đếm khi Boss bắt đầu hoặc chuyển sang Phase này.
     */
    void onEnter(BossDaiSo boss);

    /**
     * Cập nhật logic riêng của Phase mỗi frame (timer kỹ năng, trạng thái phụ...).
     */
    void update(BossDaiSo boss, double deltaTime);

    /**
     * Sinh danh sách đạn bắn ra trong lượt tấn công của Phase.
     */
    List<Bullet> attackPattern(BossDaiSo boss, Player target);

    /**
     * Thời gian hồi giữa các lần bắn đạn ở Phase này (giây).
     */
    double getAttackInterval(BossDaiSo boss);

    /**
     * Thời gian đếm ngược tới lần dùng kỹ năng tiếp theo (giây), dùng cho animation chuẩn bị/tức giận.
     */
    default double getSkillCountdown(BossDaiSo boss) {
        return Double.MAX_VALUE;
    }

    /**
     * Sinh chiêu nổ ô trên ma trận 4x4 (nếu Phase có dùng).
     */
    default List<MatrixExplosionHazard> trySpawnMatrixExplosions(
            BossDaiSo boss, Player target, List<Rectangle2D> matrixCells) {
        return Collections.emptyList();
    }

    /**
     * Sinh các bẫy đặc biệt khác trên sân (nếu Phase cần thêm).
     */
    default List<TanHazard> trySpawnHazards(BossDaiSo boss, Player target) {
        return Collections.emptyList();
    }

    /**
     * Vẽ hiệu ứng bổ sung riêng cho Phase (nếu có).
     */
    default void renderOverlay(BossDaiSo boss, GraphicsContext gc) {
        // Mặc định không vẽ thêm gì
    }
}
