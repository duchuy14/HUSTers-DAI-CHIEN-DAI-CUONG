/*
 * Công dụng: Vòng lặp chính của game kế thừa AnimationTimer (theo kiến trúc SpaceFX), kết nối Input,
 *            Level, Player, Boss, Bullet, Collision, MenuView và HudOverlay.
 * Lưu ý: Tính deltaTime theo giây để tốc độ game ổn định trên mọi màn hình (60Hz/120Hz/144Hz).
 * Dependencies: javafx.animation.AnimationTimer, core.*, entities.*, ui.*, utils.Collision.
 */
package com.SOOP.husterfight.core;

import com.SOOP.husterfight.entities.Bullet;
import com.SOOP.husterfight.entities.Enemy;
import com.SOOP.husterfight.entities.HeartPickup;
import com.SOOP.husterfight.entities.MatrixExplosionHazard;
import com.SOOP.husterfight.entities.Player;
import com.SOOP.husterfight.entities.TanHazard;
import com.SOOP.husterfight.ui.HudOverlay;
import com.SOOP.husterfight.ui.MenuView;
import com.SOOP.husterfight.utils.Collision;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class GameLoop extends AnimationTimer {

    private final GraphicsContext gc;
    private final MenuView menuView = new MenuView();
    private final HudOverlay hudOverlay = new HudOverlay();

    private GameState currentState = GameState.MENU;
    private int currentLevelId = 1;
    private int checkpointPhase = 1;
    private boolean victory = false;
    private boolean map2Unlocked = true;

    private Level level;
    private Player player;
    private double lavaDamageTimer = 0.15;

    // Trạng thái phím và chuột đang được nhấn
    private final Set<KeyCode> activeKeys = new HashSet<>();
    private double mouseX = Constants.SCREEN_WIDTH / 2.0;
    private double mouseY = Constants.SCREEN_HEIGHT / 2.0;
    private boolean shootQueued = false;

    private long lastNanoTime = 0;

    public GameLoop(GraphicsContext gc) {
        this.gc = gc;
    }

    /**
     * Phương thức được JavaFX gọi liên tục mỗi frame (~60 lần/giây).
     */
    @Override
    public void handle(long now) {
        if (lastNanoTime == 0) {
            lastNanoTime = now;
            return;
        }
        // Giới hạn deltaTime tối đa 0.05s để tránh nhân vật nhảy vọt khi kéo/resize cửa sổ
        double deltaTime = Math.min(0.05, (now - lastNanoTime) / 1_000_000_000.0);
        lastNanoTime = now;

        update(deltaTime);
        render();
    }

    /**
     * Bắt đầu hoặc tải lại màn chơi `levelId` (1 hoặc 2) từ Phase 1.
     */
    public void startLevel(int levelId) {
        startLevelAtPhase(levelId, 1);
    }

    /**
     * Bắt đầu hoặc hồi sinh lại màn chơi hiện tại ở `startPhase`.
     */
    public void startLevelAtPhase(int startPhase) {
        startLevelAtPhase(this.currentLevelId, startPhase);
    }

    /**
     * Bắt đầu hoặc hồi sinh lại màn chơi `levelId` tại `startPhase` (1, 2 hoặc 3).
     */
    public void startLevelAtPhase(int levelId, int startPhase) {
        this.currentLevelId = (levelId == 2) ? 2 : 1;
        this.level = new Level(this.currentLevelId);
        Enemy boss = this.level.getBoss();
        int maxPhase = (boss != null) ? boss.getMaxPhase() : 1;
        this.checkpointPhase = Math.max(1, Math.min(maxPhase, startPhase));
        if (boss != null) {
            boss.startAtPhase(this.checkpointPhase);
        }
        this.player = new Player(this.level.getPlayerStartX(), this.level.getPlayerStartY());
        this.player.setFacingDir(this.level.getPlayerStartFacingDir());
        if (this.currentLevelId == 2) {
            this.player.setOnGround(true);
        }
        this.lavaDamageTimer = 0.15;
        this.victory = false;
        this.activeKeys.clear();
        this.shootQueued = false;
        this.currentState = GameState.PLAYING;
    }

    /**
     * Chuyển đổi trạng thái game (khớp UML GameStateManager.changeState).
     */
    public void changeState(GameState newState) {
        this.currentState = newState;
    }

    /**
     * Cập nhật toàn bộ logic khi đang ở trạng thái PLAYING.
     */
    public void update(double deltaTime) {
        if (currentState == GameState.MENU || currentState == GameState.PAUSED || currentState == GameState.GAME_OVER) {
            menuView.update(deltaTime, currentState, map2Unlocked, mouseX, mouseY);
            return;
        }
        if (currentState != GameState.PLAYING || player == null || level == null) {
            return;
        }

        // 1. Đọc phím di chuyển trái/phải và ngồi (WASD hoặc phím mũi tên)
        boolean moveLeft = activeKeys.contains(KeyCode.A) || activeKeys.contains(KeyCode.LEFT);
        boolean moveRight = activeKeys.contains(KeyCode.D) || activeKeys.contains(KeyCode.RIGHT);
        boolean crouch = activeKeys.contains(KeyCode.S) || activeKeys.contains(KeyCode.DOWN);
        player.handleInput(moveLeft, moveRight, crouch);

        // 2. Lưu vị trí trước khi cập nhật để kiểm tra va chạm bệ đỡ 4 phía chính xác
        double prevX = player.getX();
        double prevY = player.getY();
        double prevH = player.getHeight();

        player.update(deltaTime);
        level.checkBounds(player, prevX, prevY, prevH);
        level.updateEnvironment(deltaTime);

        // Mặt đất lava ở Map 2: chạm/đứng trên nền đất dưới cùng sẽ nhấp nháy đỏ và mất máu từ từ
        boolean onLava = level.isPlayerOnLava(player);
        player.setTouchingLava(onLava);
        if (onLava) {
            lavaDamageTimer -= deltaTime;
            if (lavaDamageTimer <= 0.0) {
                player.takeLavaDamage(Constants.MAP2_LAVA_DAMAGE);
                lavaDamageTimer = Constants.MAP2_LAVA_TICK_INTERVAL;
            }
        } else {
            lavaDamageTimer = 0.15;
        }

        // 3. Bắn đạn theo hướng di chuyển khi nhấn hoặc giữ phím X (tuân thủ fireRate trong Player)
        if (activeKeys.contains(KeyCode.X) || shootQueued) {
            Bullet playerBullet = player.shoot();
            if (playerBullet != null) {
                level.getProjectiles().add(playerBullet);
            }
            shootQueued = false;
        }

        // Cập nhật trạng thái motion/frame sau khi đã chốt va chạm và hướng bắn
        player.updateAnimation(deltaTime);

        // 4. Cập nhật Boss & sinh đạn / bẫy của Boss
        Enemy boss = level.getBoss();
        if (boss != null && boss.isActive()) {
            boss.update(deltaTime);
            this.checkpointPhase = boss.getPhase();
            level.getProjectiles().addAll(boss.tryAttack(player));
            level.getHazards().addAll(boss.trySpawnHazards(player));
            level.getMatrixExplosions().addAll(boss.trySpawnMatrixExplosions(player, level.getMatrixCellPlatforms()));
        }

        // 5. Cập nhật tất cả viên đạn, bẫy tan, nổ ô ma trận, tim hồi máu & xử lý va chạm
        updateProjectiles(deltaTime, boss);
        updateHazards(deltaTime);
        updateMatrixExplosions(deltaTime);
        updateHearts(deltaTime);

        // 6. Kiểm tra điều kiện Thắng / Thua
        if (boss != null && boss.isDead()) {
            victory = true;
            if (currentLevelId == 1) {
                map2Unlocked = true;
            }
            menuView.resetVictoryAnimation();
            currentState = GameState.GAME_OVER;
        } else if (player.isDead()) {
            victory = false;
            player.getProfile().addRetake(level.getLevelName());
            currentState = GameState.GAME_OVER;
        }
    }

    private void updateProjectiles(double deltaTime, Enemy boss) {
        Iterator<Bullet> it = level.getProjectiles().iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            b.update(deltaTime);

            if (b.isFromPlayer()) {
                if (boss != null && boss.isActive() && b.checkCollision(boss)) {
                    boss.takeDamage(b.getDamage());
                    b.setActive(false);
                }
            } else {
                if (player.isActive() && b.checkCollision(player)) {
                    // Nếu Player đang bật Parry (Space), takeDamage() tự động chặn sát thương
                    player.takeDamage(b.getDamage());
                    b.setActive(false);
                }
            }

            if (!b.isActive() || Collision.isOutOfBounds(b, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT)) {
                it.remove();
            }
        }
    }

    private void updateHazards(double deltaTime) {
        Iterator<TanHazard> it = level.getHazards().iterator();
        while (it.hasNext()) {
            TanHazard hazard = it.next();
            hazard.update(deltaTime);

            if (player.isActive() && hazard.checkCollision(player) && hazard.consumeHitIfReady()) {
                player.takeDamage(hazard.getDamage());
            }

            if (!hazard.isActive()) {
                it.remove();
            }
        }
    }

    private void updateMatrixExplosions(double deltaTime) {
        Iterator<MatrixExplosionHazard> it = level.getMatrixExplosions().iterator();
        while (it.hasNext()) {
            MatrixExplosionHazard explosion = it.next();
            explosion.update(deltaTime);

            if (player.isActive() && explosion.checkCollision(player) && explosion.consumeHitIfReady()) {
                player.takeDamage(explosion.getDamage());
            }

            if (!explosion.isActive()) {
                it.remove();
            }
        }
    }

    private void updateHearts(double deltaTime) {
        Iterator<HeartPickup> it = level.getHearts().iterator();
        while (it.hasNext()) {
            HeartPickup heart = it.next();
            heart.update(deltaTime);
            heart.tryCollect(player);
            if (!heart.isActive()) {
                it.remove();
            }
        }
    }

    /**
     * Vẽ toàn bộ khung hình lên Canvas mỗi frame.
     */
    public void render() {
        if (currentState == GameState.MENU) {
            menuView.render(gc, currentState, currentLevelId, checkpointPhase, victory, map2Unlocked, mouseX, mouseY);
            return;
        }

        // Vẽ thế giới game (nền, bệ đỡ, bẫy tan, nổ ma trận, tim, Boss, Player, Đạn, HUD)
        if (level != null) {
            level.renderBackground(gc);
            for (TanHazard hazard : level.getHazards()) {
                hazard.render(gc);
            }
            for (MatrixExplosionHazard explosion : level.getMatrixExplosions()) {
                explosion.render(gc);
            }
            for (HeartPickup heart : level.getHearts()) {
                heart.render(gc);
            }
            if (level.getBoss() != null) {
                level.getBoss().render(gc);
            }
            for (Bullet b : level.getProjectiles()) {
                b.render(gc);
            }
        }
        if (player != null) {
            player.render(gc);
        }
        hudOverlay.render(gc, player, level, mouseX, mouseY);

        // Vẽ Menu đè lên trên nếu đang PAUSED hoặc GAME_OVER
        if (currentState == GameState.PAUSED || currentState == GameState.GAME_OVER) {
            int activePhase = (level != null && level.getBoss() != null) ? level.getBoss().getPhase() : checkpointPhase;
            menuView.render(gc, currentState, currentLevelId, activePhase, victory, map2Unlocked, mouseX, mouseY);
        }
    }

    // =========================================================================
    // XỬ LÝ SỰ KIỆN PHÍM & CHUỘT (Được gọi từ MainApp)
    // =========================================================================

    public void onKeyPressed(KeyCode code) {
        // Nút ESC: Thoát khi ở Main Menu, hoặc bật/tắt Menu tạm dừng khi đang chơi
        if (code == KeyCode.ESCAPE) {
            if (currentState == GameState.PLAYING) {
                menuView.openPauseMenu();
                currentState = GameState.PAUSED;
            } else if (currentState == GameState.PAUSED) {
                if (!menuView.handleEscapeInPause()) {
                    currentState = GameState.PLAYING;
                }
            } else if (currentState == GameState.MENU) {
                if (!menuView.handleEscapeInMenu()) {
                    Platform.exit();
                }
            } else if (currentState == GameState.GAME_OVER) {
                currentState = GameState.MENU;
                menuView.showMenuButtons();
            }
            return;
        }

        if (currentState == GameState.GAME_OVER && victory && (code == KeyCode.ENTER || code == KeyCode.SPACE)) {
            currentState = GameState.MENU;
            menuView.showMenuButtons();
            return;
        }

        boolean newlyPressed = activeKeys.add(code);
        if (currentState != GameState.PLAYING || player == null) {
            return;
        }

        // Nhảy / Double Jump bằng W hoặc Mũi tên lên (chỉ tính khi vừa nhấn xuống)
        if (newlyPressed && (code == KeyCode.W || code == KeyCode.UP)) {
            player.jump();
        }
        // Nhấn xuống 2 lần liên tiếp (S hoặc Mũi tên xuống) để tụt xuyên qua bục đang đứng
        if (newlyPressed && (code == KeyCode.S || code == KeyCode.DOWN)) {
            player.onDownPressed();
        }
        // Parry bằng phím Space
        if (newlyPressed && code == KeyCode.SPACE) {
            player.parry();
        }
        // Dash nhanh bằng phím Shift
        if (newlyPressed && code == KeyCode.SHIFT) {
            player.dash();
        }
        // Bắn chiêu bằng phím X theo hướng di chuyển
        if (newlyPressed && code == KeyCode.X) {
            shootQueued = true;
        }
    }

    public void onKeyReleased(KeyCode code) {
        activeKeys.remove(code);
    }

    public void onMouseMoved(double x, double y) {
        this.mouseX = x;
        this.mouseY = y;
    }

    public void onMousePressed(double x, double y, boolean isLeftButton) {
        this.mouseX = x;
        this.mouseY = y;
        if (!isLeftButton) return;

        if (currentState == GameState.PLAYING) {
            if (hudOverlay.isMenuButtonClicked(x, y)) {
                menuView.openPauseMenu();
                currentState = GameState.PAUSED;
            }
            return;
        }

        int activePhase = (level != null && level.getBoss() != null) ? level.getBoss().getPhase() : checkpointPhase;
        MenuView.Action action = menuView.handleClick(currentState, victory, currentLevelId, activePhase, map2Unlocked, x, y);
        switch (action) {
            case SELECT_MAP_1 -> startLevelAtPhase(1, 1);
            case SELECT_MAP_2 -> {
                if (map2Unlocked) {
                    startLevelAtPhase(2, 1);
                }
            }
            case NEXT_MAP -> startLevelAtPhase(currentLevelId + 1, 1);
            case RETRY -> startLevelAtPhase(currentLevelId, victory ? 1 : checkpointPhase);
            case RESUME -> currentState = GameState.PLAYING;
            case MAIN_MENU -> {
                currentState = GameState.MENU;
                menuView.showMenuButtons();
            }
            case EXIT -> Platform.exit();
            case SELECT_GENDER_MALE, SELECT_GENDER_FEMALE, NONE -> { }
        }
    }

    public void onMouseReleased(boolean isLeftButton) {
        // Không còn dùng chuột để bắn khi đang chơi
    }

    public GameState getCurrentState() { return currentState; }
}
