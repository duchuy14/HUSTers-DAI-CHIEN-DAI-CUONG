package com.SOOP.husterfight.utils;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.entities.Bullet;
import com.SOOP.husterfight.entities.HeartPickup;
import com.SOOP.husterfight.entities.Player;
import com.SOOP.husterfight.entities.TanHazard;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollisionAndGameplayTest {

    @Test
    @DisplayName("Collision.check và checkWithPadding xử lý đúng va chạm, null và thực thể không active")
    void collisionHandlesOverlapPaddingAndInactive() {
        Player p = new Player(100, 100, 40, 40, 100);
        Bullet touching = new Bullet(135, 110, 0, 0, 10, "BOSS"); // Giao nhau 5px ở cạnh phải
        Bullet far = new Bullet(400, 400, 0, 0, 10, "BOSS");

        assertTrue(Collision.check(p, touching));
        assertFalse(Collision.check(p, far));
        assertFalse(Collision.check(null, p));

        // Với padding 6px, vùng giao nhau 5px sẽ không còn tính va chạm
        assertFalse(Collision.checkWithPadding(p, touching, 6.0));

        touching.setActive(false);
        assertFalse(Collision.check(p, touching));
    }

    @Test
    @DisplayName("Collision.isOutOfBounds phát hiện đúng thực thể ra ngoài màn hình")
    void outOfBoundsDetection() {
        Bullet inside = new Bullet(100, 100, 0, 0, 10, "PLAYER");
        Bullet leftOut = new Bullet(-Constants.BULLET_SIZE - 1, 100, 0, 0, 10, "PLAYER");
        Bullet rightOut = new Bullet(Constants.SCREEN_WIDTH + 1, 100, 0, 0, 10, "PLAYER");

        assertFalse(Collision.isOutOfBounds(inside, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT));
        assertTrue(Collision.isOutOfBounds(leftOut, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT));
        assertTrue(Collision.isOutOfBounds(rightOut, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT));
    }

    @Test
    @DisplayName("Đạn hình sin tôn trọng spawnDelay và tự hủy khi bay ra khỏi màn hình")
    void sineBulletRespectsSpawnDelayAndDeactivatesOutOfBounds() {
        Bullet b = Bullet.createSineBullet(100, 200, 0, 200, 500, 30, 8.0, 0.0, 0.2, 10, "BOSS");
        Player dummy = new Player(100, 200);

        // Đang chờ spawnDelay -> không va chạm và chưa di chuyển
        assertFalse(b.checkCollision(dummy));
        b.update(0.1);
        assertEquals(100.0, b.getX(), 1e-6);

        // Hết spawnDelay và bay tiếp đến khi ra khỏi màn hình bên trái
        b.update(0.2);
        assertTrue(b.getX() < 100.0);

        b.update(2.0);
        assertFalse(b.isActive());
    }

    @Test
    @DisplayName("HeartPickup chuyển vòng đời SPAWNING -> ACTIVE -> DESTROYING và chỉ hồi máu 1 lần")
    void heartPickupLifecycleAndSingleCollect() {
        HeartPickup heart = new HeartPickup(200, 300);
        assertEquals(HeartPickup.Phase.SPAWNING, heart.getPhase());

        heart.update(Constants.HEART_SPAWN_FRAME_DURATION * 5 + 0.01);
        assertEquals(HeartPickup.Phase.ACTIVE, heart.getPhase());

        Player player = new Player(200, 300);
        player.takeDamage(20);
        int hpAfterDamage = player.getHp();

        assertTrue(heart.tryCollect(player));
        assertEquals(hpAfterDamage + Constants.HEART_HEAL_AMOUNT, player.getHp());
        assertTrue(heart.isCollected());
        assertFalse(heart.isActive());

        // Không thể ăn lần 2
        assertFalse(heart.tryCollect(player));
    }

    @Test
    @DisplayName("TanHazard chỉ gây va chạm sau khi hết cảnh báo WARNING")
    void tanHazardCollidesOnlyWhenDamaging() {
        double centerX = 500.0;
        double centerY = 300.0;
        TanHazard hazard = new TanHazard(centerX, centerY, 80.0, 0.02, 1.0, 1.0, 6.0, 16);
        // Tại y = centerY, x(y) = centerX = 500.0
        Player playerOnCurve = new Player(centerX - 20, centerY - 30, 40, 60, 100);

        assertTrue(hazard.isWarning());
        assertFalse(hazard.isDamaging());
        assertFalse(hazard.checkCollision(playerOnCurve));

        hazard.update(1.05);
        assertFalse(hazard.isWarning());
        assertTrue(hazard.isDamaging());
        assertTrue(hazard.checkCollision(playerOnCurve));

        // Cooldown sát thương
        assertTrue(hazard.consumeHitIfReady());
        assertFalse(hazard.consumeHitIfReady());

        hazard.update(1.0);
        assertFalse(hazard.isDamaging());
        assertFalse(hazard.checkCollision(playerOnCurve));
    }
}
