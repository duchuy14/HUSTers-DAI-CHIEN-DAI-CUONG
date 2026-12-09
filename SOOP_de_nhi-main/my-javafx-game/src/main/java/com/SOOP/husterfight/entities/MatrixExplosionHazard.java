/*
 * Công dụng: Đại diện cho chiêu nổ ô trong ma trận 4x4 của Boss Đại Số ở Map 2.
 * Lưu ý: Gồm 2 giai đoạn:
 *        - Cảnh báo (`WARNING`): nhấp nháy ký hiệu cảnh báo trên ô tâm và tô vùng các ô lân cận (chưa gây sát thương).
 *        - Phát nổ (`ACTIVE`): phát animation 6 frame cho ô tâm và 4 ô kề cạnh (trên, dưới, trái, phải), gây sát thương khi Player chạm vào.
 * Dependencies: core.Constants, entities.Player, utils.AssetManager, javafx.geometry.Rectangle2D, javafx.scene.canvas.GraphicsContext.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class MatrixExplosionHazard {

    public enum PatternType {
        SQUARE_3X3,
        CROSS_LASER,
        DOUBLE_ROW_LASER
    }

    private final PatternType patternType;
    private final int centerRow;
    private final int centerCol;
    private final Rectangle2D centerPlatform;
    private final Rectangle2D centerBlastBox;
    private final List<Rectangle2D> surroundPlatforms = new ArrayList<>();
    private final List<Rectangle2D> surroundBlastBoxes = new ArrayList<>();
    private final Rectangle2D spanBox;

    private final double warningDuration;
    private final double activeDuration;
    private final int damage;

    private double elapsedTime = 0.0;
    private double hitCooldownTimer = 0.0;
    private boolean active = true;

    public MatrixExplosionHazard(int centerRow, int centerCol, List<Rectangle2D> matrixCells) {
        this(centerRow, centerCol, matrixCells, PatternType.SQUARE_3X3,
                Constants.BOSS2_EXPLOSION_WARNING_DURATION,
                Constants.BOSS2_EXPLOSION_ACTIVE_DURATION,
                Constants.BOSS2_EXPLOSION_DAMAGE);
    }

    public MatrixExplosionHazard(int centerRow, int centerCol, List<Rectangle2D> matrixCells, PatternType patternType) {
        this(centerRow, centerCol, matrixCells, patternType,
                Constants.BOSS2_EXPLOSION_WARNING_DURATION,
                Constants.BOSS2_EXPLOSION_ACTIVE_DURATION,
                Constants.BOSS2_EXPLOSION_DAMAGE);
    }

    public MatrixExplosionHazard(int centerRow, int centerCol, List<Rectangle2D> matrixCells,
                                 double warningDuration, double activeDuration, int damage) {
        this(centerRow, centerCol, matrixCells, PatternType.SQUARE_3X3,
                warningDuration, activeDuration, damage);
    }

    public MatrixExplosionHazard(int centerRow, int centerCol, List<Rectangle2D> matrixCells,
                                 PatternType patternType,
                                 double warningDuration, double activeDuration, int damage) {
        this.patternType = patternType != null ? patternType : PatternType.SQUARE_3X3;
        this.centerRow = centerRow;
        this.centerCol = centerCol;
        this.warningDuration = Math.max(0.1, warningDuration);
        this.activeDuration = Math.max(0.1, activeDuration);
        this.damage = damage;

        int centerIdx = centerRow * Constants.MAP2_MATRIX_COLS + centerCol;
        this.centerPlatform = matrixCells.get(centerIdx);
        this.centerBlastBox = createBlastBox(this.centerPlatform);

        if (this.patternType == PatternType.CROSS_LASER) {
            for (int r = 0; r < Constants.MAP2_MATRIX_ROWS; r++) {
                for (int c = 0; c < Constants.MAP2_MATRIX_COLS; c++) {
                    if (r == centerRow && c == centerCol) continue;
                    if (r == centerRow || c == centerCol) {
                        Rectangle2D plat = matrixCells.get(r * Constants.MAP2_MATRIX_COLS + c);
                        surroundPlatforms.add(plat);
                        surroundBlastBoxes.add(createBlastBox(plat));
                    }
                }
            }
        } else if (this.patternType == PatternType.DOUBLE_ROW_LASER) {
            int startRow = Math.min(Constants.MAP2_MATRIX_ROWS - 2, Math.max(0, centerRow));
            for (int r = startRow; r <= startRow + 1; r++) {
                for (int c = 0; c < Constants.MAP2_MATRIX_COLS; c++) {
                    if (r == centerRow && c == centerCol) continue;
                    Rectangle2D plat = matrixCells.get(r * Constants.MAP2_MATRIX_COLS + c);
                    surroundPlatforms.add(plat);
                    surroundBlastBoxes.add(createBlastBox(plat));
                }
            }
        } else {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    int nr = centerRow + dr;
                    int nc = centerCol + dc;
                    if (nr >= 0 && nr < Constants.MAP2_MATRIX_ROWS && nc >= 0 && nc < Constants.MAP2_MATRIX_COLS) {
                        Rectangle2D plat = matrixCells.get(nr * Constants.MAP2_MATRIX_COLS + nc);
                        surroundPlatforms.add(plat);
                        surroundBlastBoxes.add(createBlastBox(plat));
                    }
                }
            }
        }

        double minX = centerBlastBox.getMinX();
        double minY = centerBlastBox.getMinY();
        double maxX = centerBlastBox.getMaxX();
        double maxY = centerBlastBox.getMaxY();
        for (Rectangle2D box : surroundBlastBoxes) {
            minX = Math.min(minX, box.getMinX());
            minY = Math.min(minY, box.getMinY());
            maxX = Math.max(maxX, box.getMaxX());
            maxY = Math.max(maxY, box.getMaxY());
        }
        this.spanBox = new Rectangle2D(minX, minY, maxX - minX, maxY - minY);
    }

    private Rectangle2D createBlastBox(Rectangle2D platform) {
        double padX = 6.0;
        double blastHeight = 82.0;
        return new Rectangle2D(
                platform.getMinX() + padX,
                platform.getMinY() - blastHeight,
                Math.max(24.0, platform.getWidth() - padX * 2.0),
                blastHeight);
    }

    /**
     * Cập nhật bộ đếm cảnh báo -> phát nổ -> kết thúc.
     */
    public void update(double deltaTime) {
        if (!active) return;

        elapsedTime += deltaTime;
        if (hitCooldownTimer > 0.0) {
            hitCooldownTimer = Math.max(0.0, hitCooldownTimer - deltaTime);
        }
        if (elapsedTime >= warningDuration + activeDuration) {
            active = false;
        }
    }

    public boolean isWarning() {
        return active && elapsedTime < warningDuration;
    }

    public boolean isDamaging() {
        return active && elapsedTime >= warningDuration && elapsedTime < warningDuration + activeDuration;
    }

    /**
     * Kiểm tra Player có chạm vào ô tâm hoặc các ô lân cận đang phát nổ hay không.
     */
    public boolean checkCollision(Player player) {
        if (!isDamaging() || player == null || !player.isActive()) {
            return false;
        }
        Rectangle2D pBox = player.getHitbox();
        if (pBox.intersects(centerBlastBox)) {
            return true;
        }
        for (Rectangle2D box : surroundBlastBoxes) {
            if (pBox.intersects(box)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Chỉ trừ máu tối đa 1 lần trong mỗi đợt nổ.
     */
    public boolean consumeHitIfReady() {
        if (hitCooldownTimer > 0.0) {
            return false;
        }
        hitCooldownTimer = activeDuration + 0.1;
        return true;
    }

    /**
     * Vẽ cảnh báo ô ma trận (2 frame) hoặc hiệu ứng nổ ô tâm + ô xung quanh (6 frame).
     */
    public void render(GraphicsContext gc) {
        if (!active) return;

        boolean prevSmoothing = gc.isImageSmoothing();
        gc.setImageSmoothing(false);

        if (isWarning()) {
            double progress = elapsedTime / warningDuration;
            double alpha = 0.25 + 0.35 * (0.5 + 0.5 * Math.sin(elapsedTime * 22.0));

            if (patternType == PatternType.CROSS_LASER) {
                double arenaMinX = Constants.MAP2_PLAY_MIN_X;
                double arenaWidth = Constants.MAP2_PLAY_MAX_X - Constants.MAP2_PLAY_MIN_X;
                gc.setFill(Color.rgb(239, 68, 68, alpha * 0.85));
                gc.fillRect(arenaMinX, centerBlastBox.getMinY(), arenaWidth, centerBlastBox.getHeight());
                gc.fillRect(centerBlastBox.getMinX(), spanBox.getMinY(), centerBlastBox.getWidth(), spanBox.getHeight());

                Image warnImg2 = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL2_WARNING);
                drawSpriteFrameOnPlatform(gc, warnImg2, centerPlatform, 2, ((int) (elapsedTime / 0.14)) % 2,
                        112.0, 84.0, Math.min(1.0, 0.55 + 0.45 * progress), Color.YELLOW);
            } else if (patternType == PatternType.DOUBLE_ROW_LASER) {
                double arenaMinX = Constants.MAP2_PLAY_MIN_X;
                double arenaWidth = Constants.MAP2_PLAY_MAX_X - Constants.MAP2_PLAY_MIN_X;
                gc.setFill(Color.rgb(245, 158, 11, alpha * 0.55));
                gc.fillRect(arenaMinX, spanBox.getMinY(), arenaWidth, spanBox.getHeight());

                Image warnImg3 = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL3_WARNING);
                if (warnImg3 != null) {
                    int totalFrames = 4;
                    int frameW = (int) (warnImg3.getWidth() / totalFrames);
                    int frameH = (int) warnImg3.getHeight();
                    int frameIdx = ((int) (elapsedTime / 0.14)) % totalFrames;
                    double prevAlpha = gc.getGlobalAlpha();
                    gc.setGlobalAlpha(Math.min(1.0, 0.65 + 0.35 * progress));
                    gc.drawImage(warnImg3, frameIdx * frameW, 0, frameW, frameH,
                            arenaMinX, spanBox.getMinY(), arenaWidth, spanBox.getHeight());
                    gc.setGlobalAlpha(prevAlpha);
                }
            } else {
                gc.setFill(Color.rgb(217, 70, 239, alpha));
                gc.fillRoundRect(centerBlastBox.getMinX(), centerBlastBox.getMinY(),
                        centerBlastBox.getWidth(), centerBlastBox.getHeight(), 10, 10);
                for (Rectangle2D box : surroundBlastBoxes) {
                    gc.setFill(Color.rgb(168, 85, 247, alpha * 0.75));
                    gc.fillRoundRect(box.getMinX(), box.getMinY(), box.getWidth(), box.getHeight(), 10, 10);
                }

                Image warnImg = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL1_WARNING);
                if (warnImg != null) {
                    int frameW = Constants.BOSS2_WARNING_FRAME_WIDTH;
                    int frameH = Constants.BOSS2_WARNING_FRAME_HEIGHT;
                    int totalFrames = Math.max(1, (int) (warnImg.getWidth() / frameW));
                    int frameIdx = ((int) (elapsedTime / 0.14)) % totalFrames;
                    double drawW = 84.0;
                    double drawH = 63.0;
                    double drawX = centerPlatform.getMinX() + (centerPlatform.getWidth() - drawW) / 2.0;
                    double drawY = centerPlatform.getMinY() - drawH - 4.0;

                    double prevAlpha = gc.getGlobalAlpha();
                    gc.setGlobalAlpha(Math.min(1.0, 0.55 + 0.45 * progress));
                    gc.drawImage(warnImg, frameIdx * frameW, 0, frameW, frameH, drawX, drawY, drawW, drawH);
                    gc.setGlobalAlpha(prevAlpha);
                } else {
                    gc.setStroke(Color.MAGENTA);
                    gc.setLineWidth(3);
                    gc.strokeRoundRect(centerBlastBox.getMinX(), centerBlastBox.getMinY(),
                            centerBlastBox.getWidth(), centerBlastBox.getHeight(), 10, 10);
                }
            }
        } else if (isDamaging()) {
            double activeTime = elapsedTime - warningDuration;
            double frameDuration = activeDuration / 6.0;
            int frameIdx = Math.min(5, Math.max(0, (int) (activeTime / frameDuration)));

            if (patternType == PatternType.CROSS_LASER) {
                double arenaMinX = Constants.MAP2_PLAY_MIN_X;
                double arenaWidth = Constants.MAP2_PLAY_MAX_X - Constants.MAP2_PLAY_MIN_X;

                // Tia lazer ngang (bao phủ toàn bộ hàng centerRow trong khung)
                Image hLaser = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL2_SHOOT_HORIZONTAL);
                if (hLaser != null) {
                    int fw = (int) (hLaser.getWidth() / 6);
                    int fh = (int) hLaser.getHeight();
                    gc.drawImage(hLaser, frameIdx * fw, 0, fw, fh,
                            arenaMinX, centerBlastBox.getMinY(), arenaWidth, centerBlastBox.getHeight());
                } else {
                    gc.setFill(Color.rgb(239, 68, 68, 0.75));
                    gc.fillRect(arenaMinX, centerBlastBox.getMinY(), arenaWidth, centerBlastBox.getHeight());
                }

                // Tia lazer dọc (bao phủ toàn bộ cột centerCol)
                Image vLaser = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL2_SHOOT_VERTICAL);
                if (vLaser != null) {
                    int fw = (int) (vLaser.getWidth() / 6);
                    int fh = (int) vLaser.getHeight();
                    gc.drawImage(vLaser, frameIdx * fw, 0, fw, fh,
                            centerBlastBox.getMinX(), spanBox.getMinY(), centerBlastBox.getWidth(), spanBox.getHeight());
                } else {
                    gc.setFill(Color.rgb(239, 68, 68, 0.75));
                    gc.fillRect(centerBlastBox.getMinX(), spanBox.getMinY(), centerBlastBox.getWidth(), spanBox.getHeight());
                }

                // Giao của 2 đường lazer dùng asset shoot_center_final
                Image shootCenterImg = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL2_SHOOT_CENTER);
                drawSpriteFrameOnPlatform(gc, shootCenterImg, centerPlatform, 6, frameIdx,
                        90.0, 78.0, 1.0, Color.RED);
            } else if (patternType == PatternType.DOUBLE_ROW_LASER) {
                double arenaMinX = Constants.MAP2_PLAY_MIN_X;
                double arenaWidth = Constants.MAP2_PLAY_MAX_X - Constants.MAP2_PLAY_MIN_X;
                int totalFrames12 = 12;
                int frameIdx12 = Math.min(totalFrames12 - 1, Math.max(0, (int) (activeTime / (activeDuration / totalFrames12))));

                Image shootImg3 = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL3_SHOOT);
                if (shootImg3 != null) {
                    int fw = (int) (shootImg3.getWidth() / totalFrames12);
                    int fh = (int) shootImg3.getHeight();
                    gc.drawImage(shootImg3, frameIdx12 * fw, 0, fw, fh,
                            arenaMinX, spanBox.getMinY(), arenaWidth, spanBox.getHeight());
                } else {
                    gc.setFill(Color.rgb(168, 85, 247, 0.85));
                    gc.fillRect(arenaMinX, spanBox.getMinY(), arenaWidth, spanBox.getHeight());
                }
            } else {
                Image centerImg = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL1_EXPLODE_CENTER);
                drawExplosionOnPlatform(gc, centerImg, centerPlatform, frameIdx, Color.FUCHSIA);

                Image surroundImg = AssetManager.getImage(Constants.IMG_BOSS_2_SKILL1_EXPLODE_SURROUND);
                for (Rectangle2D plat : surroundPlatforms) {
                    drawExplosionOnPlatform(gc, surroundImg, plat, frameIdx, Color.MEDIUMORCHID);
                }
            }
        }

        gc.setImageSmoothing(prevSmoothing);
    }

    private void drawSpriteFrameOnPlatform(GraphicsContext gc, Image sheet, Rectangle2D platform,
                                           int totalFrames, int frameIdx, double drawW, double drawH,
                                           double alpha, Color fallbackColor) {
        double drawX = platform.getMinX() + (platform.getWidth() - drawW) / 2.0;
        double drawY = platform.getMinY() - drawH + 4.0;
        if (sheet != null) {
            int frameW = Math.max(1, (int) (sheet.getWidth() / totalFrames));
            int frameH = (int) sheet.getHeight();
            int clampedIdx = Math.min(totalFrames - 1, Math.max(0, frameIdx));
            double prevAlpha = gc.getGlobalAlpha();
            gc.setGlobalAlpha(alpha);
            gc.drawImage(sheet, clampedIdx * frameW, 0, frameW, frameH, drawX, drawY, drawW, drawH);
            gc.setGlobalAlpha(prevAlpha);
        } else {
            gc.setFill(fallbackColor);
            gc.fillOval(drawX, drawY, drawW, drawH);
        }
    }

    private void drawExplosionOnPlatform(GraphicsContext gc, Image sheet, Rectangle2D platform,
                                         int frameIdx, Color fallbackColor) {
        double drawW = 104.0;
        double drawH = 97.5; // Tỷ lệ 32x30
        double drawX = platform.getMinX() + (platform.getWidth() - drawW) / 2.0;
        double drawY = platform.getMinY() - drawH + 8.0;

        if (sheet != null) {
            int frameW = Constants.BOSS2_EXPLODE_FRAME_WIDTH;
            int frameH = Constants.BOSS2_EXPLODE_FRAME_HEIGHT;
            int totalFrames = Math.max(1, (int) (sheet.getWidth() / frameW));
            int clampedIdx = Math.min(totalFrames - 1, Math.max(0, frameIdx));
            gc.drawImage(sheet, clampedIdx * frameW, 0, frameW, frameH, drawX, drawY, drawW, drawH);
        } else {
            gc.setFill(fallbackColor);
            gc.fillOval(drawX, drawY, drawW, drawH);
        }
    }

    public boolean isActive() { return active; }
    public int getDamage() { return damage; }
    public int getCenterRow() { return centerRow; }
    public int getCenterCol() { return centerCol; }
    public Rectangle2D getCenterBlastBox() { return centerBlastBox; }
    public List<Rectangle2D> getSurroundBlastBoxes() { return surroundBlastBoxes; }
}
