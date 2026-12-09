/*
 * Công dụng: Boss màn 2 — Boss Đại Số (đứng bên trái màn hình, hỗ trợ 3 Phase).
 * Lưu ý: Ủy quyền logic từng Phase sang các lớp riêng (BossDaiSoPhase1, BossDaiSoPhase2, BossDaiSoPhase3)
 *        để nhiều người có thể sửa từng Phase song song mà không bị merge conflict.
 * Dependencies: entities.Enemy, entities.BossDaiSoPhase*, entities.Player, entities.Bullet, entities.MatrixExplosionHazard, entities.TanHazard, core.Constants.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import java.util.List;
import java.util.Random;

public class BossDaiSo extends Enemy {

    private final Random random = new Random();
    private final BossDaiSoPhase[] phases = {
            new BossDaiSoPhase1(),
            new BossDaiSoPhase2(),
            new BossDaiSoPhase3()
    };

    // --- Trạng thái & bộ đếm Animation (Idle 8 frames / Prepare 4 frames) ---
    private double animTimer = 0.0;
    private int animFrame = 0;
    private boolean preparing = false;
    private double postAttackHoldTimer = 0.0;
    private double bobTime = 0.0;

    public BossDaiSo(double x, double y) {
        super("Boss Đại Số", x, y, Constants.BOSS2_WIDTH, Constants.BOSS2_HEIGHT, Constants.BOSS_DAI_SO_HP);
        this.maxPhase = Constants.BOSS_DAI_SO_MAX_PHASE;
        this.velocityX = 95.0;
        this.velocityY = 135.0;
        this.minX = Constants.BOSS2_MIN_X;
        this.maxX = Constants.BOSS2_MAX_X;
        this.minY = Constants.BOSS_MIN_Y;
        this.maxY = Constants.BOSS_MAX_Y;
        this.bossColor = Color.DARKSLATEBLUE;
        this.spritePath = Constants.IMG_BOSS_2;
        this.phases[0].onEnter(this);
    }

    private BossDaiSoPhase currentPhaseHandler() {
        int idx = Math.max(0, Math.min(phases.length - 1, this.phase - 1));
        return phases[idx];
    }

    @Override
    protected void onPhaseChanged(int newPhase) {
        currentPhaseHandler().onEnter(this);
    }

    @Override
    protected double getEffectiveAttackInterval() {
        return currentPhaseHandler().getAttackInterval(this);
    }

    /**
     * Cập nhật di chuyển bên trái màn hình và ủy quyền logic Phase hiện tại.
     */
    @Override
    public void update(double deltaTime) {
        super.update(deltaTime);
        if (!active) return;

        bobTime += deltaTime;
        if (postAttackHoldTimer > 0.0) {
            postAttackHoldTimer = Math.max(0.0, postAttackHoldTimer - deltaTime);
        }
        if (phaseTransitionTimer <= 0.0) {
            currentPhaseHandler().update(this, deltaTime);
        }
        updateAnimation(deltaTime);
    }

    private void updateAnimation(double deltaTime) {
        double skillCountdown = currentPhaseHandler().getSkillCountdown(this);
        boolean shouldPrepare = phaseTransitionTimer > 0.0
                || skillCountdown <= Constants.BOSS2_PREPARE_LEAD_TIME
                || postAttackHoldTimer > 0.0;

        if (shouldPrepare != preparing) {
            preparing = shouldPrepare;
            animTimer = 0.0;
            animFrame = 0;
        }

        int frameCount = preparing ? 4 : 8;
        double frameDuration = preparing
                ? Constants.BOSS2_PREPARE_FRAME_DURATION
                : Constants.BOSS2_IDLE_FRAME_DURATION;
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
     * Bắn đạn theo chiêu của Phase hiện tại.
     */
    @Override
    public List<Bullet> attackPattern(Player target) {
        return currentPhaseHandler().attackPattern(this, target);
    }

    /**
     * Sinh chiêu nổ ở ma trận 4x4 theo Phase hiện tại.
     */
    @Override
    public List<MatrixExplosionHazard> trySpawnMatrixExplosions(Player target, List<Rectangle2D> matrixCells) {
        if (!active || phaseTransitionTimer > 0.0) {
            return List.of();
        }
        List<MatrixExplosionHazard> spawned = currentPhaseHandler().trySpawnMatrixExplosions(this, target, matrixCells);
        if (!spawned.isEmpty()) {
            postAttackHoldTimer = 0.75;
        }
        return spawned;
    }

    /**
     * Sinh các bẫy đặc biệt khác (nếu Phase hiện tại có dùng).
     */
    @Override
    public List<TanHazard> trySpawnHazards(Player target) {
        if (!active || phaseTransitionTimer > 0.0) {
            return List.of();
        }
        return currentPhaseHandler().trySpawnHazards(this, target);
    }

    /**
     * Tạo 1 viên đạn của Boss bay theo góc `angleRadians` (dùng chung cho các lớp BossDaiSoPhase*).
     */
    public Bullet shootBullet(double startX, double startY, double angleRadians) {
        return createBossBullet(startX, startY, angleRadians);
    }

    /**
     * Chọn ô mục tiêu gần Player nhất trên ma trận 4x4.
     */
    public int pickClosestCellIndex(Player target, List<Rectangle2D> matrixCells) {
        if (target == null || matrixCells == null || matrixCells.isEmpty()) {
            return random.nextInt(Constants.MAP2_MATRIX_ROWS * Constants.MAP2_MATRIX_COLS);
        }
        double px = target.getX() + target.getWidth() / 2.0;
        double py = target.getY() + target.getHeight();
        int bestIdx = 0;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < matrixCells.size(); i++) {
            Rectangle2D cell = matrixCells.get(i);
            double cx = cell.getMinX() + cell.getWidth() / 2.0;
            double cy = cell.getMinY();
            double dist = Math.hypot(px - cx, py - cy);
            if (dist < bestDist) {
                bestDist = dist;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    /**
     * Chọn ô mục tiêu trên ma trận 4x4 (ưu tiên ô gần Player hoặc chọn ngẫu nhiên).
     */
    public int pickTargetCellIndex(Player target, List<Rectangle2D> matrixCells) {
        if (target != null && random.nextDouble() < 0.55) {
            return pickClosestCellIndex(target, matrixCells);
        }
        return random.nextInt(Constants.MAP2_MATRIX_ROWS * Constants.MAP2_MATRIX_COLS);
    }

    /**
     * Vẽ Boss Đại Số, hiệu ứng riêng của Phase (nếu có) và hào quang chuyển Phase.
     */
    @Override
    public void render(GraphicsContext gc) {
        if (!active) return;

        double bobOffsetY = Math.sin(bobTime * 3.0) * 5.0;
        double drawY = y + bobOffsetY;

        String sheetPath = preparing ? Constants.IMG_BOSS_2_PREPARE : Constants.IMG_BOSS_2_IDLE;
        Image sheet = AssetManager.getImage(sheetPath);
        if (sheet != null) {
            int frameW = Constants.BOSS2_SPRITE_FRAME_WIDTH;
            int frameH = Constants.BOSS2_SPRITE_FRAME_HEIGHT;
            int totalFrames = Math.max(1, (int) (sheet.getWidth() / frameW));
            int frameIdx = Math.floorMod(animFrame, totalFrames);
            double sx = frameIdx * frameW;

            boolean prevSmoothing = gc.isImageSmoothing();
            gc.setImageSmoothing(false);
            gc.drawImage(sheet, sx, 0, frameW, frameH, x, drawY, width, height);
            gc.setImageSmoothing(prevSmoothing);
        } else {
            Image sprite = AssetManager.getImage(spritePath);
            if (sprite != null) {
                boolean prevSmoothing = gc.isImageSmoothing();
                gc.setImageSmoothing(false);
                gc.drawImage(sprite, x, drawY, width, height);
                gc.setImageSmoothing(prevSmoothing);
            } else {
                gc.setFill(bossColor);
                gc.fillRoundRect(x, drawY, width, height, 14, 14);
                gc.setStroke(Color.MEDIUMORCHID);
                gc.setLineWidth(3.0);
                gc.strokeRoundRect(x, drawY, width, height, 14, 14);

                gc.setFill(Color.CYAN);
                gc.fillOval(x + width - 34, drawY + 36, 16, 16);

                gc.setTextAlign(TextAlignment.CENTER);
                gc.setFill(Color.WHITE);
                gc.setFont(AssetManager.getGameFont(16));
                gc.fillText("ĐẠI SỐ", x + width / 2.0, drawY + height / 2.0 + 18);
                gc.setTextAlign(TextAlignment.LEFT);
            }
        }

        currentPhaseHandler().renderOverlay(this, gc);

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
    }

    public void setAttackInterval(double attackInterval) { this.attackInterval = attackInterval; }
    public Random getRandom() { return random; }
}
