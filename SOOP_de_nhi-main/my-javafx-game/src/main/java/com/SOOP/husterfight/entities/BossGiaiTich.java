/*
 * Công dụng: Boss màn 1 — Boss Giải Tích (kế thừa Enemy/Boss, giữ đúng tên class BossGiaiTich trong UML).
 * Lưu ý: Có 3 Phase (mỗi phase 180 HP, hết máu sẽ hồi sinh và mạnh hơn):
 *        - Phase 1: Bắn 3 viên đạn tỏa hình quạt nhắm vào Player.
 *        - Phase 2: Bắn 2 dải các viên đạn tròn đi theo đường hình sin hướng về vị trí đứng của Player tại thời điểm bắn (giãn nhịp bắn).
 *        - Phase 3: Kết hợp 2 dải đạn hình sin mạnh hơn + xuất hiện các đường đồ thị tan có nhấp nháy cảnh báo trước.
 * Dependencies: entities.Enemy, entities.Player, entities.Bullet, entities.TanHazard, core.Constants.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BossGiaiTich extends Enemy {

    private final Random random = new Random();
    private double tanTimer = 0.8;

    // --- Trạng thái & bộ đếm Animation (Idle 6 frames / Prepare 4 frames) ---
    private double animTimer = 0.0;
    private int animFrame = 0;
    private boolean preparing = false;
    private double postAttackHoldTimer = 0.0;

    public BossGiaiTich(double x, double y) {
        super("Boss Giải Tích", x, y, Constants.BOSS_WIDTH, Constants.BOSS_HEIGHT, Constants.BOSS_GIAI_TICH_HP);
        this.maxPhase = Constants.BOSS_GIAI_TICH_MAX_PHASE;
        this.damage = 12;
        this.attackInterval = 1.35;
        this.bossColor = Color.CRIMSON;
        this.spritePath = Constants.IMG_BOSS_1;
    }

    @Override
    protected void onPhaseChanged(int newPhase) {
        if (newPhase <= 1) {
            this.damage = 12;
        } else if (newPhase == 2) {
            this.damage = 14;
        } else {
            this.damage = 16;
            this.tanTimer = 0.8;
        }
    }

    @Override
    protected double getEffectiveAttackInterval() {
        return switch (phase) {
            case 1 -> attackInterval;
            case 2 -> Constants.BOSS_PHASE2_ATTACK_INTERVAL;
            default -> Constants.BOSS_PHASE3_ATTACK_INTERVAL;
        };
    }

    @Override
    public void update(double deltaTime) {
        super.update(deltaTime);
        if (!active) {
            return;
        }
        if (phase >= 3 && phaseTransitionTimer <= 0.0) {
            tanTimer -= deltaTime;
        }
        if (postAttackHoldTimer > 0.0) {
            postAttackHoldTimer = Math.max(0.0, postAttackHoldTimer - deltaTime);
        }
        updateAnimation(deltaTime);
    }

    private void updateAnimation(double deltaTime) {
        boolean shouldPrepare = phaseTransitionTimer > 0.0
                || attackTimer <= Constants.BOSS1_PREPARE_LEAD_TIME
                || (phase >= 3 && tanTimer <= Constants.BOSS1_PREPARE_LEAD_TIME)
                || postAttackHoldTimer > 0.0;

        if (shouldPrepare != preparing) {
            preparing = shouldPrepare;
            animTimer = 0.0;
            animFrame = 0;
        }

        int frameCount = preparing ? 4 : 6;
        double frameDuration = preparing ? Constants.BOSS1_PREPARE_FRAME_DURATION : Constants.BOSS1_IDLE_FRAME_DURATION;
        animTimer += deltaTime;
        while (animTimer >= frameDuration) {
            animTimer -= frameDuration;
            if (preparing) {
                animFrame = Math.min(frameCount - 1, animFrame + 1);
            } else {
                animFrame = (animFrame + 1) % frameCount;
            }
        }
    }

    /**
     * Kiểu tấn công của Boss Giải Tích theo từng Phase.
     */
    @Override
    public List<Bullet> attackPattern(Player target) {
        return spawnTichPhan(target);
    }

    /**
     * Phương thức không tham số theo đúng chữ ký UML `+ spawnTichPhan(): void`.
     */
    public void spawnTichPhan() {
        spawnTichPhan(null);
    }

    /**
     * Tạo đạn theo Phase:
     * - Phase 1: 3 viên tỏa hình quạt về phía Player.
     * - Phase 2 & 3: 2 dải các viên tròn nối đuôi nhau đi theo 2 đường hình sin hướng đến vị trí Player lúc bắn.
     */
    public List<Bullet> spawnTichPhan(Player target) {
        postAttackHoldTimer = 0.18;
        List<Bullet> bullets = new ArrayList<>();
        double startX = x - Constants.BULLET_SIZE;
        double startY = y + height / 2.0;

        double targetX = (target != null) ? target.getX() + target.getWidth() / 2.0 : 0.0;
        double targetY = (target != null) ? target.getY() + target.getHeight() / 2.0 : startY;

        if (phase == 1) {
            double baseAngle = Math.atan2(targetY - startY, targetX - startX);
            double spread = 0.18;
            for (int i = -1; i <= 1; i++) {
                bullets.add(createBossBullet(startX, startY, baseAngle + i * spread));
            }
            return bullets;
        }

        // Phase 2 & 3: tạo 2 dải các viên tròn đi theo 2 sóng sin ngược pha về vị trí đứng của Player lúc bắn
        double sineSpeed = (phase >= 3)
                ? Constants.BOSS_BULLET_SPEED * 1.2
                : Constants.BOSS_BULLET_SPEED * Constants.BOSS_PHASE2_SINE_SPEED_MULTIPLIER;
        double sineCenterY = startY - Constants.BULLET_SIZE / 2.0;
        double targetAimX = targetX - Constants.BULLET_SIZE / 2.0;
        double targetAimY = targetY - Constants.BULLET_SIZE / 2.0;

        for (int i = 0; i < Constants.BOSS_SINE_STREAM_COUNT; i++) {
            double delay = i * Constants.BOSS_SINE_BULLET_DELAY;
            bullets.add(Bullet.createSineBullet(
                    startX, sineCenterY, targetAimX, targetAimY,
                    sineSpeed, Constants.BOSS_SINE_AMPLITUDE, Constants.BOSS_SINE_FREQUENCY,
                    0.0, delay, damage, "BOSS"));
            bullets.add(Bullet.createSineBullet(
                    startX, sineCenterY, targetAimX, targetAimY,
                    sineSpeed, Constants.BOSS_SINE_AMPLITUDE, Constants.BOSS_SINE_FREQUENCY,
                    Math.PI, delay, damage, "BOSS"));
        }
        return bullets;
    }

    /**
     * Phase 3: xuất hiện các đường đồ thị hình tan trên màn (có nhấp nháy cảnh báo trước khi gây sát thương).
     */
    @Override
    public List<TanHazard> trySpawnHazards(Player target) {
        List<TanHazard> spawned = new ArrayList<>();
        if (!active || phase < 3 || phaseTransitionTimer > 0.0 || tanTimer > 0.0) {
            return spawned;
        }
        tanTimer = Constants.BOSS_TAN_INTERVAL;
        postAttackHoldTimer = 0.18;

        double minTanX = 120.0;
        double maxTanX = Constants.BOSS_MIN_X - 100.0;
        double span = maxTanX - minTanX;

        double playerCenterX = (target != null) ? target.getX() + target.getWidth() / 2.0 : (minTanX + span * 0.5);
        double primaryX = Math.max(minTanX, Math.min(maxTanX, playerCenterX));
        double secondaryX = (primaryX > minTanX + span * 0.5)
                ? minTanX + random.nextDouble() * (span * 0.35)
                : maxTanX - random.nextDouble() * (span * 0.35);

        spawned.add(createTanHazardAt(primaryX));
        spawned.add(createTanHazardAt(secondaryX));
        return spawned;
    }

    private TanHazard createTanHazardAt(double centerX) {
        double centerY = 260.0 + random.nextDouble() * 140.0;
        double scaleY = 72.0 + random.nextDouble() * 24.0;
        double freqX = 0.019 + random.nextDouble() * 0.004;
        return new TanHazard(centerX, centerY, scaleY, freqX, Constants.BOSS_TAN_DAMAGE);
    }

    /**
     * Vẽ Boss Giải Tích theo sprite sheet Idle (6 frames) hoặc Prepare (4 frames), fallback về ảnh tĩnh.
     */
    @Override
    public void render(GraphicsContext gc) {
        if (!active) return;

        String sheetPath = preparing ? Constants.IMG_BOSS_1_PREPARE : Constants.IMG_BOSS_1_IDLE;
        Image sheet = AssetManager.getImage(sheetPath);
        if (sheet != null) {
            int frameW = Constants.BOSS1_SPRITE_FRAME_WIDTH;
            int frameH = Constants.BOSS1_SPRITE_FRAME_HEIGHT;
            int totalFrames = Math.max(1, (int) (sheet.getWidth() / frameW));
            int frameIdx = Math.floorMod(animFrame, totalFrames);
            double sx = frameIdx * frameW;

            boolean prevSmoothing = gc.isImageSmoothing();
            gc.setImageSmoothing(false);
            gc.drawImage(sheet, sx, 0, frameW, frameH, x, y, width, height);
            gc.setImageSmoothing(prevSmoothing);

            if (phaseTransitionTimer > 0.0) {
                gc.setStroke(Color.GOLD);
                gc.setLineWidth(3.5);
                gc.strokeOval(x - 14, y - 14, width + 28, height + 28);

                gc.setTextAlign(TextAlignment.CENTER);
                gc.setFill(Color.GOLD);
                gc.setFont(AssetManager.getGameFont(16));
                gc.fillText("HỒI SINH - PHASE " + phase + "!", x + width / 2.0, y - 18);
                gc.setTextAlign(TextAlignment.LEFT);
            }
        } else {
            super.render(gc);
        }
    }

    public boolean isPreparing() { return preparing; }
    public int getAnimFrame() { return animFrame; }
}
