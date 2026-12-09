/*
 * Công dụng: Lớp cơ sở trừu tượng cho mọi thực thể trong game (tương ứng GameObject & Character trong UML).
 * Lưu ý: Quản lý tọa độ (x, y), kích thước (width, height), máu (hp, maxHp), tốc độ (speed), sát thương (damage),
 *        trạng thái (state) và hitbox hình chữ nhật để kiểm tra va chạm.
 * Dependencies: javafx.geometry.Rectangle2D, javafx.scene.canvas.GraphicsContext, core.Constants.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

public abstract class Entity {

    // --- Thuộc tính theo UML GameObject & Character ---
    protected double x;
    protected double y;
    protected double width;
    protected double height;
    protected int hp;
    protected int maxHp;
    protected double speed;
    protected int damage;
    protected int state;
    protected boolean active;

    /**
     * Khởi tạo thực thể với vị trí, kích thước và máu ban đầu.
     */
    public Entity(double x, double y, double width, double height, int hp) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.hp = hp;
        this.maxHp = Math.max(1, hp);
        this.active = true;
    }

    /**
     * Cập nhật vị trí, vật lý và logic của thực thể theo thời gian giữa 2 frame.
     * @param deltaTime Thời gian trôi qua (tính bằng giây)
     */
    public abstract void update(double deltaTime);

    /**
     * Phiên bản update() không tham số theo chuẩn UML GameObject (+ update(): void).
     * Mặc định chạy theo bước thời gian 1 / TARGET_FPS.
     */
    public void update() {
        update(1.0 / Constants.TARGET_FPS);
    }

    /**
     * Vẽ thực thể lên Canvas bằng GraphicsContext.
     * @param gc Đối tượng vẽ của JavaFX Canvas
     */
    public abstract void render(GraphicsContext gc);

    /**
     * Trả về vùng va chạm hình chữ nhật (Hitbox) hiện tại của thực thể.
     */
    public Rectangle2D getHitbox() {
        return new Rectangle2D(x, y, width, height);
    }

    /**
     * Dịch chuyển thực thể một đoạn (dx, dy) — khớp phương thức move() trong UML Character.
     */
    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    /**
     * Trừ máu khi trúng đòn; nếu máu về 0 thì đánh dấu thực thể không còn hoạt động (chết).
     * @param amount Lượng sát thương nhận vào
     */
    public void takeDamage(int amount) {
        if (amount <= 0 || !active) {
            return;
        }
        this.hp = Math.max(0, this.hp - amount);
        if (this.hp == 0) {
            this.active = false;
        }
    }

    /**
     * Kiểm tra thực thể đã bị tiêu diệt hay chưa (khớp UML Character.isDead()).
     */
    public boolean isDead() {
        return hp <= 0 || !active;
    }

    /**
     * Phương thức tấn công mặc định (khớp UML Character.attack()).
     * Các lớp con (Player, Enemy/Boss) có thể ghi đè để thực hiện đòn đánh cụ thể.
     */
    public void attack() {
        // Mặc định để trống cho các thực thể không tấn công (ví dụ: Bullet)
    }

    // --- Getters & Setters ---
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getWidth() { return width; }
    public void setWidth(double width) { this.width = width; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = Math.max(0, hp); }

    public int getMaxHp() { return maxHp; }
    public void setMaxHp(int maxHp) { this.maxHp = Math.max(1, maxHp); }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }

    public int getState() { return state; }
    public void setState(int state) { this.state = state; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
