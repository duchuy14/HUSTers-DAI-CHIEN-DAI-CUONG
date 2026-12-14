package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import javafx.geometry.Rectangle2D;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BossTest {

    @Test
    @DisplayName("Hitbox của Boss được thu nhỏ ~1.5x và căn giữa theo kích thước hiển thị")
    void bossHitboxIsScaledAndCentered() {
        BossGiaiTich boss = new BossGiaiTich(1000, 200);
        Rectangle2D hitbox = boss.getHitbox();

        double expectedW = Constants.BOSS_WIDTH * Constants.BOSS_HITBOX_SCALE;
        double expectedH = Constants.BOSS_HEIGHT * Constants.BOSS_HITBOX_SCALE;

        assertEquals(expectedW, hitbox.getWidth(), 1e-6);
        assertEquals(expectedH, hitbox.getHeight(), 1e-6);
        assertEquals(1000 + (Constants.BOSS_WIDTH - expectedW) / 2.0, hitbox.getMinX(), 1e-6);
        assertEquals(200 + (Constants.BOSS_HEIGHT - expectedH) / 2.0, hitbox.getMinY(), 1e-6);
    }

    @Test
    @DisplayName("Boss Giải Tích hồi sinh đủ 3 phase và chỉ bị tiêu diệt ở phase cuối")
    void bossGiaiTichTransitionsThroughAllThreePhases() {
        BossGiaiTich boss = new BossGiaiTich(Constants.BOSS_START_X, Constants.BOSS_START_Y);
        assertEquals(1, boss.getPhase());
        assertEquals(3, boss.getMaxPhase());

        boss.takeDamage(Constants.BOSS_GIAI_TICH_HP);
        assertTrue(boss.isActive());
        assertEquals(2, boss.getPhase());
        assertEquals(Constants.BOSS_GIAI_TICH_HP, boss.getHp());
        assertTrue(boss.isInPhaseTransition());

        boss.takeDamage(Constants.BOSS_GIAI_TICH_HP);
        assertTrue(boss.isActive());
        assertEquals(3, boss.getPhase());
        assertEquals(Constants.BOSS_GIAI_TICH_HP, boss.getHp());

        boss.takeDamage(Constants.BOSS_GIAI_TICH_HP);
        assertFalse(boss.isActive());
        assertTrue(boss.isDead());
    }

    @Test
    @DisplayName("Boss Giải Tích Phase 1 bắn 3 viên quạt, Phase 2 bắn 2 dải sóng sin")
    void bossGiaiTichAttackPatternsByPhase() {
        BossGiaiTich boss = new BossGiaiTich(Constants.BOSS_START_X, Constants.BOSS_START_Y);
        Player player = new Player(300, 400);

        List<Bullet> phase1Bullets = boss.spawnTichPhan(player);
        assertEquals(3, phase1Bullets.size());
        assertTrue(phase1Bullets.stream().noneMatch(Bullet::isFromPlayer));
        assertTrue(phase1Bullets.stream().noneMatch(Bullet::isSineWave));

        boss.startAtPhase(2);
        List<Bullet> phase2Bullets = boss.spawnTichPhan(player);
        assertEquals(Constants.BOSS_SINE_STREAM_COUNT * 2, phase2Bullets.size());
        assertTrue(phase2Bullets.stream().allMatch(Bullet::isSineWave));
    }

    @Test
    @DisplayName("Boss Giải Tích chỉ sinh bẫy đồ thị tan ở Phase 3")
    void bossGiaiTichSpawnsTanHazardsOnlyInPhase3() {
        BossGiaiTich boss = new BossGiaiTich(Constants.BOSS_START_X, Constants.BOSS_START_Y);
        Player player = new Player(300, 400);

        assertTrue(boss.trySpawnHazards(player).isEmpty());

        boss.startAtPhase(3);
        boss.update(1.0); // Giảm tanTimer xuống <= 0
        List<TanHazard> hazards = boss.trySpawnHazards(player);
        assertEquals(2, hazards.size());
        assertTrue(hazards.stream().allMatch(TanHazard::isWarning));
    }

    @Test
    @DisplayName("Boss Đại Số chọn đúng ô ma trận gần Player nhất và chuyển đủ 3 phase")
    void bossDaiSoPicksClosestCellAndTransitionsPhases() {
        BossDaiSo boss = new BossDaiSo(Constants.BOSS2_START_X, Constants.BOSS2_START_Y);
        Player player = new Player(600, 300);

        List<Rectangle2D> cells = List.of(
                new Rectangle2D(450, 200, 96, 18),
                new Rectangle2D(580, 360, 96, 18),
                new Rectangle2D(900, 500, 96, 18)
        );
        assertEquals(1, boss.pickClosestCellIndex(player, cells));

        boss.takeDamage(Constants.BOSS_DAI_SO_HP);
        assertEquals(2, boss.getPhase());
        assertTrue(boss.isActive());

        boss.takeDamage(Constants.BOSS_DAI_SO_HP);
        assertEquals(3, boss.getPhase());
        assertTrue(boss.isActive());

        boss.takeDamage(Constants.BOSS_DAI_SO_HP);
        assertTrue(boss.isDead());
    }
}
