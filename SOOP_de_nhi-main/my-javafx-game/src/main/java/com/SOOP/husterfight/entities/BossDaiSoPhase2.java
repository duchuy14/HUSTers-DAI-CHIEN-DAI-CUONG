/*
 * Công dụng: Logic riêng cho Phase 2 của Boss Đại Số (Map 2).
 * Lưu ý: Người phụ trách Phase 2 chỉ cần sửa trong file này (và vùng Phase 2 ở Constants.java).
 * Dependencies: entities.BossDaiSo, entities.BossDaiSoPhase, entities.Player, entities.Bullet, entities.MatrixExplosionHazard, core.Constants.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import javafx.geometry.Rectangle2D;

import java.util.ArrayList;
import java.util.List;

public class BossDaiSoPhase2 implements BossDaiSoPhase {

    private double explosionTimer = 1.0;
    private int skillStep = 0;

    @Override
    public void onEnter(BossDaiSo boss) {
        boss.setDamage(Constants.BOSS2_PHASE2_DAMAGE);
        boss.setAttackInterval(Constants.BOSS2_PHASE2_ATTACK_INTERVAL);
        explosionTimer = 1.0;
        skillStep = 0;
    }

    @Override
    public void update(BossDaiSo boss, double deltaTime) {
        explosionTimer -= deltaTime;
    }

    @Override
    public double getAttackInterval(BossDaiSo boss) {
        return Constants.BOSS2_PHASE2_ATTACK_INTERVAL;
    }

    @Override
    public double getSkillCountdown(BossDaiSo boss) {
        return explosionTimer;
    }

    @Override
    public List<Bullet> attackPattern(BossDaiSo boss, Player target) {
        return List.of();
    }

    @Override
    public List<MatrixExplosionHazard> trySpawnMatrixExplosions(
            BossDaiSo boss, Player target, List<Rectangle2D> matrixCells) {
        // TODO: Tùy biến chiêu nổ ma trận riêng cho Phase 2 tại đây
        List<MatrixExplosionHazard> spawned = new ArrayList<>();
        if (!boss.isActive() || matrixCells == null
                || matrixCells.size() < Constants.MAP2_MATRIX_ROWS * Constants.MAP2_MATRIX_COLS
                || explosionTimer > 0.0) {
            return spawned;
        }
        explosionTimer = Constants.BOSS2_EXPLOSION_INTERVAL;

        int targetIdx = boss.pickClosestCellIndex(target, matrixCells);
        int row = targetIdx / Constants.MAP2_MATRIX_COLS;
        int col = targetIdx % Constants.MAP2_MATRIX_COLS;
        MatrixExplosionHazard.PatternType type = (skillStep % 2 == 0)
                ? MatrixExplosionHazard.PatternType.CROSS_LASER
                : MatrixExplosionHazard.PatternType.SQUARE_3X3;
        skillStep++;
        spawned.add(new MatrixExplosionHazard(row, col, matrixCells, type));
        return spawned;
    }
}
