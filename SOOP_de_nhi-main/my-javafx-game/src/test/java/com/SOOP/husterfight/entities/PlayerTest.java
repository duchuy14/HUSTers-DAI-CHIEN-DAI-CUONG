package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(Constants.PLAYER_START_X, Constants.PLAYER_START_Y);
    }

    @Test
    @DisplayName("Di chuyển trái/phải cập nhật đúng vận tốc và hướng nhìn")
    void handleInputUpdatesVelocityAndFacing() {
        player.handleInput(true, false, false);
        assertEquals(-Constants.PLAYER_SPEED, player.getVelocityX());
        assertEquals(-1, player.getFacingDir());

        player.handleInput(false, true, false);
        assertEquals(Constants.PLAYER_SPEED, player.getVelocityX());
        assertEquals(1, player.getFacingDir());

        player.handleInput(true, true, false);
        assertEquals(0.0, player.getVelocityX());
    }

    @Test
    @DisplayName("Ngồi thu nhỏ chiều cao nhưng giữ nguyên vị trí bàn chân")
    void crouchingPreservesFootPosition() {
        double feetYBefore = player.getY() + player.getHeight();

        player.setCrouching(true);
        assertTrue(player.isCrouching());
        assertEquals(feetYBefore, player.getY() + player.getHeight(), 1e-6);
        assertTrue(player.getHeight() < Constants.PLAYER_HEIGHT);

        player.setCrouching(false);
        assertFalse(player.isCrouching());
        assertEquals(feetYBefore, player.getY() + player.getHeight(), 1e-6);
        assertEquals(Constants.PLAYER_HEIGHT, player.getHeight(), 1e-6);
    }

    @Test
    @DisplayName("Double Jump chỉ cho phép nhảy tối đa 2 lần liên tiếp")
    void doubleJumpRespectsMaxJumps() {
        player.jump();
        assertEquals(1, player.getJumpCount());
        assertEquals(Constants.PLAYER_JUMP_FORCE, player.getVelocityY());

        player.jump();
        assertEquals(2, player.getJumpCount());

        player.setVelocityY(100.0);
        player.jump();
        assertEquals(2, player.getJumpCount());
        assertEquals(100.0, player.getVelocityY());
    }

    @Test
    @DisplayName("Nhấn xuống 2 lần liên tiếp khi đứng trên bục kích hoạt rơi xuyên bục")
    void doubleTapDownTriggersDropThrough() {
        double surfaceY = player.getY() + player.getHeight();
        player.setOnGround(true);

        player.onDownPressed();
        assertFalse(player.shouldIgnorePlatform(surfaceY));

        player.onDownPressed();
        assertTrue(player.shouldIgnorePlatform(surfaceY));
        assertFalse(player.isOnGround());
    }

    @Test
    @DisplayName("Parry chặn sát thương và hết hiệu lực sau thời gian quy định")
    void parryBlocksDamageAndExpires() {
        player.parry();
        assertTrue(player.isParrying());

        player.takeDamage(25);
        assertEquals(Constants.PLAYER_MAX_HP, player.getHp());

        player.update(Constants.PLAYER_PARRY_DURATION + 0.05);
        assertFalse(player.isParrying());

        player.takeDamage(25);
        assertEquals(Constants.PLAYER_MAX_HP - 25, player.getHp());
    }

    @Test
    @DisplayName("Sau khi trúng đòn Player có trạng thái bất tử tạm thời")
    void takeDamageGrantsInvincibility() {
        player.takeDamage(20);
        assertEquals(Constants.PLAYER_MAX_HP - 20, player.getHp());
        assertTrue(player.isInvincible());

        // Bỏ qua sát thương trong lúc bất tử
        player.takeDamage(30);
        assertEquals(Constants.PLAYER_MAX_HP - 20, player.getHp());

        // Hết thời gian bất tử sẽ nhận sát thương bình thường
        player.update(Constants.PLAYER_INVINCIBILITY_DURATION + 0.1);
        assertFalse(player.isInvincible());
        player.takeDamage(15);
        assertEquals(Constants.PLAYER_MAX_HP - 35, player.getHp());
    }

    @Test
    @DisplayName("Sát thương lava không bị chặn bởi bất tử và có thể hạ gục Player")
    void lavaDamageBypassesInvincibility() {
        player.takeDamage(20);
        assertTrue(player.isInvincible());

        player.takeLavaDamage(Constants.MAP2_LAVA_DAMAGE);
        assertEquals(Constants.PLAYER_MAX_HP - 25, player.getHp());

        player.takeLavaDamage(999);
        assertEquals(0, player.getHp());
        assertTrue(player.isDead());
    }

    @Test
    @DisplayName("Bắn đạn tuân thủ fire rate cooldown và đúng hướng")
    void shootRespectsFireRateAndDirection() {
        Bullet first = player.shoot();
        assertNotNull(first);
        assertTrue(first.isFromPlayer());
        assertEquals(Constants.BULLET_SPEED, first.getVelocityX(), 1e-6);

        // Chưa hết cooldown -> trả về null
        assertNull(player.shoot());

        // Qua đúng thời gian hồi 1 / fireRate
        player.update(1.0 / player.getFireRate() + 0.01);
        player.setFacingDir(-1);
        Bullet second = player.shoot();
        assertNotNull(second);
        assertEquals(-Constants.BULLET_SPEED, second.getVelocityX(), 1e-6);
    }

    @Test
    @DisplayName("Hồi máu không vượt quá maxHp và tạo popup +HP")
    void healClampsToMaxHp() {
        player.takeDamage(30);
        player.heal(10);
        assertEquals(Constants.PLAYER_MAX_HP - 20, player.getHp());
        assertEquals(1, player.getActiveHealPopupCount());

        player.heal(500);
        assertEquals(Constants.PLAYER_MAX_HP, player.getHp());
    }

    @Test
    @DisplayName("Dash tăng tốc theo hướng nhìn và có cooldown")
    void dashAppliesSpeedAndRespectsCooldown() {
        player.setFacingDir(-1);
        player.dash();
        assertEquals(-Constants.PLAYER_DASH_SPEED, player.getVelocityX());

        player.update(Constants.PLAYER_DASH_DURATION + 0.02);
        assertEquals(0.0, player.getVelocityX());
    }
}
