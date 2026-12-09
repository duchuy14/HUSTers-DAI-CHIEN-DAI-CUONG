/*
 * Công dụng: Đại diện cho viên đạn của Player hoặc Boss (tương ứng class Projectile trong UML).
 * Lưu ý: Hỗ trợ cả `owner` ("PLAYER" / "BOSS") lẫn `isFromPlayer` để tương thích với cả 2 sơ đồ trong file UML.
 *        Hỗ trợ quỹ đạo đường hình sin (`createSineBullet`) với `spawnDelay` để tạo dải đạn tròn nối đuôi nhau.
 *        Tự động hủy khi bay ra khỏi màn hình hoặc sau khi va chạm mục tiêu.
 * Dependencies: entities.Entity, utils.Collision, core.Constants, javafx.scene.canvas.GraphicsContext.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.utils.AssetManager;
import com.SOOP.husterfight.utils.Collision;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Bullet extends Entity {

    private double velocityX;
    private double velocityY;
    private String owner;
    private boolean fromPlayer;

    // Thuộc tính cho dải đạn tròn đi theo đường hình sin (Phase 2 & 3)
    private boolean sineWave = false;
    private double originX;
    private double originY;
    private double dirX;
    private double dirY;
    private double perpX;
    private double perpY;
    private double travelSpeed;
    private double sineAmplitude;
    private double sineFrequency;
    private double sinePhaseOffset;
    private double spawnDelay = 0.0;
    private double elapsedTime = 0.0;

    /**
     * Tạo đạn theo chuẩn UML (`owner` là "PLAYER" hoặc "BOSS").
     */
    public Bullet(double x, double y, double velocityX, double velocityY, int damage, String owner) {
        super(x, y, Constants.BULLET_SIZE, Constants.BULLET_SIZE, 1);
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.damage = damage;
        this.owner = owner;
        this.fromPlayer = "PLAYER".equalsIgnoreCase(owner);
    }

    /**
     * Tạo đạn nhanh với cờ `fromPlayer` (true = đạn của Player, false = đạn của Boss).
     */
    public Bullet(double x, double y, double velocityX, double velocityY, int damage, boolean fromPlayer) {
        this(x, y, velocityX, velocityY, damage, fromPlayer ? "PLAYER" : "BOSS");
    }

    /**
     * Tạo viên đạn bay theo quỹ đạo hình sin dọc theo trục hướng từ `(startX, startY)` đến `(targetX, targetY)`.
     */
    public static Bullet createSineBullet(double startX, double startY, double targetX, double targetY,
                                          double speed, double amplitude, double angularFrequency,
                                          double phaseOffset, int damage, String owner) {
        return createSineBullet(startX, startY, targetX, targetY, speed, amplitude, angularFrequency,
                phaseOffset, 0.0, damage, owner);
    }

    /**
     * Tạo viên đạn trong dải hình sin với độ trễ xuất phát `spawnDelay` (giây).
     */
    public static Bullet createSineBullet(double startX, double startY, double targetX, double targetY,
                                          double speed, double amplitude, double angularFrequency,
                                          double phaseOffset, double spawnDelay, int damage, String owner) {
        double dx = targetX - startX;
        double dy = targetY - startY;
        double len = Math.hypot(dx, dy);
        if (len < 1e-5) {
            dx = -1.0;
            dy = 0.0;
            len = 1.0;
        }
        double ux = dx / len;
        double uy = dy / len;

        Bullet b = new Bullet(startX, startY, ux * speed, uy * speed, damage, owner);
        b.sineWave = true;
        b.originX = startX;
        b.originY = startY;
        b.dirX = ux;
        b.dirY = uy;
        b.perpX = -uy;
        b.perpY = ux;
        b.travelSpeed = speed;
        b.sineAmplitude = amplitude;
        b.sineFrequency = angularFrequency;
        b.sinePhaseOffset = phaseOffset;
        b.spawnDelay = Math.max(0.0, spawnDelay);
        return b;
    }

    /**
     * Di chuyển viên đạn theo vận tốc (hoặc quỹ đạo hình sin) mỗi frame.
     */
    @Override
    public void update(double deltaTime) {
        if (!active) return;

        if (spawnDelay > 0.0) {
            spawnDelay -= deltaTime;
            if (spawnDelay > 0.0) {
                return;
            }
            deltaTime = -spawnDelay;
            spawnDelay = 0.0;
        }

        if (sineWave) {
            elapsedTime += deltaTime;
            double forward = travelSpeed * elapsedTime;
            double waveOffset = sineAmplitude * Math.sin(sineFrequency * elapsedTime + sinePhaseOffset);
            x = originX + dirX * forward + perpX * waveOffset;
            y = originY + dirY * forward + perpY * waveOffset;
        } else {
            x += velocityX * deltaTime;
            y += velocityY * deltaTime;
        }

        // Tự động vô hiệu hóa đạn nếu bay ra ngoài màn hình
        if (Collision.isOutOfBounds(this, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT)) {
            active = false;
        }
    }

    /**
     * Vẽ viên đạn lên Canvas: màu vàng/xanh lam cho Player, viên tròn đỏ/vàng cho Boss.
     */
    @Override
    public void render(GraphicsContext gc) {
        if (!active || spawnDelay > 0.0) return;
        if (fromPlayer) {
            Image bulletImg = AssetManager.getImage(Constants.IMG_PLAYER_BULLET);
            if (bulletImg != null) {
                boolean prevSmoothing = gc.isImageSmoothing();
                gc.setImageSmoothing(false);
                gc.drawImage(bulletImg, x, y, width, height);
                gc.setImageSmoothing(prevSmoothing);
            } else {
                gc.setFill(Color.CYAN);
                gc.fillOval(x, y, width, height);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(1.5);
                gc.strokeOval(x, y, width, height);
            }
        } else {
            String bossBulletPath = sineWave ? Constants.IMG_BOSS_1_SKILL2_BULLET : Constants.IMG_BOSS_1_SKILL1;
            Image bossBulletImg = AssetManager.getImage(bossBulletPath);
            if (bossBulletImg != null) {
                double renderSize = sineWave ? 14.0 : 18.0;
                double drawX = x + (width - renderSize) / 2.0;
                double drawY = y + (height - renderSize) / 2.0;
                boolean prevSmoothing = gc.isImageSmoothing();
                gc.setImageSmoothing(false);
                gc.drawImage(bossBulletImg, drawX, drawY, renderSize, renderSize);
                gc.setImageSmoothing(prevSmoothing);
            } else {
                gc.setFill(sineWave ? Color.GOLD : Color.ORANGERED);
                gc.fillOval(x, y, width, height);
                gc.setStroke(sineWave ? Color.ORANGERED : Color.YELLOW);
                gc.setLineWidth(1.8);
                gc.strokeOval(x, y, width, height);
            }
        }
    }

    /**
     * Kiểm tra va chạm giữa viên đạn và mục tiêu (khớp UML Projectile.checkCollision).
     */
    public boolean checkCollision(Entity target) {
        if (spawnDelay > 0.0) {
            return false;
        }
        return Collision.check(this, target);
    }

    // --- Getters & Setters ---
    public double getVelocityX() { return velocityX; }
    public void setVelocityX(double velocityX) { this.velocityX = velocityX; }

    public double getVelocityY() { return velocityY; }
    public void setVelocityY(double velocityY) { this.velocityY = velocityY; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) {
        this.owner = owner;
        this.fromPlayer = "PLAYER".equalsIgnoreCase(owner);
    }

    public boolean isFromPlayer() { return fromPlayer; }
    public void setFromPlayer(boolean fromPlayer) {
        this.fromPlayer = fromPlayer;
        this.owner = fromPlayer ? "PLAYER" : "BOSS";
    }

    public boolean isSineWave() { return sineWave; }
    public double getDirX() { return dirX; }
    public double getDirY() { return dirY; }
    public double getSpawnDelay() { return spawnDelay; }
}
