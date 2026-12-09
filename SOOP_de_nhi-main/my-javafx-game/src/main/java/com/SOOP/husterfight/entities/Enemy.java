/*
 * Công dụng: Lớp Boss cơ sở (tương ứng class Boss trong UML, đồng thời giữ tên Enemy để khớp cây thư mục).
 * Lưu ý: Boss đứng ở nửa bên phải bản đồ, tự động di chuyển lên-xuống và trái-phải trong vùng quy định,
 *        chuyển sang Phase 2 khi máu <= 50% và bắn đạn về phía người chơi.
 * Dependencies: entities.Entity, entities.Player, entities.Bullet, core.Constants, utils.AssetManager.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;

public class Enemy extends Entity {

    // --- Thuộc tính theo UML Boss ---
    protected String bossName;
    protected int phase = 1;
    protected int maxPhase = 1;
    protected double phaseTransitionTimer = 0.0;

    // --- Thuộc tính di chuyển trái/phải & lên/xuống ở phía bên phải màn hình ---
    protected double velocityX = 95.0;
    protected double velocityY = 135.0;
    protected double minX = Constants.BOSS_MIN_X;
    protected double maxX = Constants.BOSS_MAX_X;
    protected double minY = Constants.BOSS_MIN_Y;
    protected double maxY = Constants.BOSS_MAX_Y;

    // --- Bộ đếm tấn công ---
    protected double attackTimer = 0.8;
    protected double attackInterval = 1.4;
    protected Color bossColor = Color.CRIMSON;
    protected String spritePath = Constants.IMG_BOSS_1;

    /**
     * Constructor nhanh dùng cho Unit Test hoặc tạo Boss mặc định (Map 1: Giải Tích I).
     */
    public Enemy(double x, double y, double width, double height, int hp) {
        this("Boss Giải Tích", x, y, width, height, hp);
    }

    /**
     * Constructor đầy đủ để tạo từng loại Boss theo màn chơi.
     */
    public Enemy(String bossName, double x, double y, double width, double height, int hp) {
        super(x, y, width, height, hp);
        this.bossName = bossName;
        this.damage = 15;
        this.speed = 140.0;
    }

    /**
     * Hitbox của Boss nhỏ hơn kích thước hiển thị thực tế 1.5x (căn giữa theo thân Boss)
     * để tránh va chạm quá rộng ở phần viền ngoài.
     */
    @Override
    public Rectangle2D getHitbox() {
        double hitW = width * Constants.BOSS_HITBOX_SCALE;
        double hitH = height * Constants.BOSS_HITBOX_SCALE;
        double hitX = x + (width - hitW) / 2.0;
        double hitY = y + (height - hitH) / 2.0;
        return new Rectangle2D(hitX, hitY, hitW, hitH);
    }

    /**
     * Nhận sát thương: nếu Boss có nhiều phase (`maxPhase > 1`) và vẫn còn phase kế tiếp,
     * khi máu về 0 sẽ hồi sinh sang phase mới với đầy máu và mạnh mẽ hơn.
     */
    @Override
    public void takeDamage(int amount) {
        if (amount <= 0 || !active) {
            return;
        }
        this.hp = Math.max(0, this.hp - amount);
        if (this.hp == 0) {
            if (this.phase < this.maxPhase) {
                this.phase++;
                this.hp = this.maxHp;
                this.phaseTransitionTimer = 0.85;
                this.attackTimer = Math.max(this.attackTimer, 0.7);
                onPhaseChanged(this.phase);
            } else {
                this.active = false;
            }
        }
    }

    /**
     * Hook cho lớp con tùy biến thông số khi chuyển sang phase mới.
     */
    protected void onPhaseChanged(int newPhase) {
        // Lớp con có thể ghi đè
    }

    /**
     * Đặt Boss bắt đầu trực tiếp tại `targetPhase` với đầy máu (dùng cho hồi sinh tại phase đã chết hoặc test phase).
     */
    public void startAtPhase(int targetPhase) {
        this.phase = Math.max(1, Math.min(this.maxPhase, targetPhase));
        this.hp = this.maxHp;
        this.active = true;
        this.phaseTransitionTimer = 0.0;
        this.attackTimer = 0.8;
        onPhaseChanged(this.phase);
    }

    /**
     * Cập nhật vị trí di chuyển lên-xuống, trái-phải và kiểm tra chuyển Phase.
     */
    @Override
    public void update(double deltaTime) {
        if (!active) return;

        if (phaseTransitionTimer > 0.0) {
            phaseTransitionTimer = Math.max(0.0, phaseTransitionTimer - deltaTime);
        }

        // Chế độ mặc định (1 phase): tự chuyển sang Phase 2 khi máu còn <= 50%
        if (maxPhase == 1 && phase == 1 && hp <= maxHp / 2) {
            phase = 2;
        }

        double phaseMultiplier = switch (phase) {
            case 1 -> 1.0;
            case 2 -> 1.28;
            default -> 1.48;
        };
        x += velocityX * phaseMultiplier * deltaTime;
        y += velocityY * phaseMultiplier * deltaTime;

        // Giới hạn di chuyển ngang ở phía bên phải bản đồ
        if (x < minX) {
            x = minX;
            velocityX = Math.abs(velocityX);
        } else if (x + width > maxX) {
            x = maxX - width;
            velocityX = -Math.abs(velocityX);
        }

        // Giới hạn di chuyển dọc lên/xuống
        if (y < minY) {
            y = minY;
            velocityY = Math.abs(velocityY);
        } else if (y + height > maxY) {
            y = maxY - height;
            velocityY = -Math.abs(velocityY);
        }

        attackTimer -= deltaTime;
    }

    /**
     * Kiểm tra đã đến lúc Boss ra chiêu chưa, nếu rồi thì trả về danh sách đạn bắn ra.
     */
    public List<Bullet> tryAttack(Player target) {
        List<Bullet> spawned = new ArrayList<>();
        if (!active || target == null || attackTimer > 0 || phaseTransitionTimer > 0) {
            return spawned;
        }
        attackTimer = getEffectiveAttackInterval();
        return attackPattern(target);
    }

    /**
     * Thời gian hồi giữa các lần xuất chiêu theo Phase hiện tại.
     */
    protected double getEffectiveAttackInterval() {
        return switch (phase) {
            case 1 -> attackInterval;
            case 2 -> attackInterval * 0.85;
            default -> attackInterval * 0.72;
        };
    }

    /**
     * Sinh các bẫy đặc biệt trên sân (ví dụ đường hình tan ở Phase 3).
     */
    public List<TanHazard> trySpawnHazards(Player target) {
        return new ArrayList<>();
    }

    /**
     * Sinh chiêu nổ ô trên ma trận 4x4 (dành cho Boss Đại Số ở Map 2).
     */
    public List<MatrixExplosionHazard> trySpawnMatrixExplosions(Player target, List<Rectangle2D> matrixCells) {
        return new ArrayList<>();
    }

    /**
     * Phương thức attackPattern() không tham số theo UML Boss.
     */
    public void attackPattern() {
        attackPattern(null);
    }

    /**
     * Kiểu tấn công mặc định: bắn đạn nhắm thẳng về phía Player (Phase 2 bắn 3 tia).
     */
    public List<Bullet> attackPattern(Player target) {
        List<Bullet> bullets = new ArrayList<>();
        double startX = x - Constants.BULLET_SIZE;
        double startY = y + height / 2.0;

        double targetX = (target != null) ? target.getX() + target.getWidth() / 2.0 : 0.0;
        double targetY = (target != null) ? target.getY() + target.getHeight() / 2.0 : startY;

        double baseAngle = Math.atan2(targetY - startY, targetX - startX);
        bullets.add(createBossBullet(startX, startY, baseAngle));

        if (phase >= 2) {
            bullets.add(createBossBullet(startX, startY, baseAngle - 0.18));
            bullets.add(createBossBullet(startX, startY, baseAngle + 0.18));
        }
        return bullets;
    }

    /**
     * Tạo 1 viên đạn của Boss bay theo góc `angleRadians`.
     */
    protected Bullet createBossBullet(double startX, double startY, double angleRadians) {
        double vx = Math.cos(angleRadians) * Constants.BOSS_BULLET_SPEED;
        double vy = Math.sin(angleRadians) * Constants.BOSS_BULLET_SPEED;
        return new Bullet(startX, startY, vx, vy, damage, "BOSS");
    }

    /**
     * Vẽ Boss lên Canvas (ưu tiên ảnh từ AssetManager, nếu chưa có ảnh thì vẽ khối màu + tên).
     */
    @Override
    public void render(GraphicsContext gc) {
        if (!active) return;

        Image sprite = AssetManager.getImage(spritePath);
        if (sprite != null) {
            gc.drawImage(sprite, x, y, width, height);
        } else {
            Color phaseColor = switch (phase) {
                case 1 -> bossColor;
                case 2 -> Color.DARKORANGE;
                default -> Color.DARKVIOLET;
            };
            gc.setFill(phaseColor);
            gc.fillRoundRect(x, y, width, height, 14, 14);
            gc.setStroke(phase >= 3 ? Color.MAGENTA : Color.GOLD);
            gc.setLineWidth(2.5);
            gc.strokeRoundRect(x, y, width, height, 14, 14);

            // Vẽ mắt Boss nhìn sang trái
            gc.setFill(Color.YELLOW);
            gc.fillOval(x + 12, y + 18, 12, 12);
        }

        // Hiệu ứng hào quang khi Boss hồi sinh sang Phase mới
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

    // --- Getters & Setters ---
    public String getBossName() { return bossName; }
    public void setBossName(String bossName) { this.bossName = bossName; }

    public int getPhase() { return phase; }
    public void setPhase(int phase) { this.phase = phase; }

    public int getMaxPhase() { return maxPhase; }
    public boolean isInPhaseTransition() { return phaseTransitionTimer > 0.0; }

    public double getVelocityX() { return velocityX; }
    public void setVelocityX(double velocityX) { this.velocityX = velocityX; }

    public double getVelocityY() { return velocityY; }
    public void setVelocityY(double velocityY) { this.velocityY = velocityY; }
}
