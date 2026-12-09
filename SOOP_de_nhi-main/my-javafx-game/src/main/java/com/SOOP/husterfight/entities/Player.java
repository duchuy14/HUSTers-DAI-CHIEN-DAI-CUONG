/*
 * Công dụng: Đại diện cho nhân vật người chơi (di chuyển WASD/mũi tên, double jump, ngồi thu nhỏ chiều cao,
 *            parry đỡ đòn bằng Space, bắn theo fire rate bằng phím X theo hướng di chuyển, dash).
 * Lưu ý: Ngồi (S / DOWN) chỉ làm giảm chiều cao của Player (giữ nguyên vị trí chân trên bệ), KHÔNG rơi xuyên bệ đỡ.
 *        Các thuộc tính/phương thức giữ nguyên cấu trúc của class Player trong file UML.
 * Dependencies: entities.Entity, entities.Bullet, entities.PlayerProfile, core.Constants, utils.AssetManager.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Player extends Entity {

    // --- Thuộc tính theo UML Player ---
    private boolean isParrying = false;
    private PlayerProfile profile;

    // --- Thông số di chuyển & nhảy (Double Jump + Ngồi) ---
    private double velocityX = 0.0;
    private double velocityY = 0.0;
    private boolean onGround = false;
    private int jumpCount = 0;
    private int maxJumps = Constants.PLAYER_MAX_JUMPS;

    private boolean isCrouching = false;
    private final double normalHeight;
    private final double crouchHeight;
    private double downTapTimer = 0.0;
    private double lastDownTapY = Double.NaN;
    private double dropThroughTimer = 0.0;
    private double dropThroughSurfaceY = Double.NaN;

    // --- Thông số chiến đấu (Fire rate, Parry, Dash) ---
    private double fireRate = Constants.PLAYER_FIRE_RATE; // Số phát bắn mỗi giây
    private double shootCooldownTimer = 0.0;

    private double parryTimer = 0.0;
    private double parryCooldownTimer = 0.0;
    private double invincibilityTimer = 0.0;
    private double hurtFlashTimer = 0.0;
    private double hurtFlashBlinkTimer = 0.0;
    private boolean touchingLava = false;

    private double dashTimer = 0.0;
    private double dashCooldownTimer = 0.0;
    private int facingDir = 1; // 1: hướng phải (về phía Boss), -1: hướng trái

    // --- Trạng thái & bộ đếm Animation ---
    private enum AnimState {
        IDLE,
        STAND_SHOOT,
        RUN,
        RUN_SHOOT,
        RUN_SHOOT_BACKWARD,
        JUMP,
        JUMP_SHOOT,
        FALL,
        FALL_SHOOT,
        CROUCH
    }

    private AnimState animState = AnimState.IDLE;
    private double animTimer = 0.0;
    private int animFrame = 0;
    private double airTimer = 0.0;
    private double shootAnimTimer = 0.0;

    // --- Hiệu ứng nổi "+x HP" màu xanh lá cây khi ăn tim ---
    private static final class HealPopup {
        final int amount;
        double timer = 0.0;
        final double duration;
        final double offsetX;

        HealPopup(int amount, double duration, double offsetX) {
            this.amount = amount;
            this.duration = duration;
            this.offsetX = offsetX;
        }
    }

    private final List<HealPopup> healPopups = new ArrayList<>();

    /**
     * Khởi tạo Player mặc định với thông số từ Constants.
     */
    public Player(double x, double y) {
        this(x, y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT, Constants.PLAYER_MAX_HP);
    }

    /**
     * Khởi tạo Player tùy chỉnh kích thước và máu (tiện lợi cho Unit Test).
     */
    public Player(double x, double y, double width, double height, int hp) {
        super(x, y, width, height, hp);
        this.normalHeight = height;
        this.crouchHeight = Math.max(16.0, height * 0.56);
        this.speed = Constants.PLAYER_SPEED;
        this.damage = Constants.PLAYER_DAMAGE;
        this.profile = new PlayerProfile();
        this.profile.setMaxHp(hp);
    }

    /**
     * Phiên bản handleInput() không tham số theo UML (reset vận tốc ngang nếu không có input).
     */
    public void handleInput() {
        if (dashTimer <= 0) {
            this.velocityX = 0;
        }
    }

    /**
     * Xử lý phím điều khiển di chuyển ngang và ngồi (WASD hoặc phím mũi tên).
     * @param moveLeft  Nhấn A hoặc Left
     * @param moveRight Nhấn D hoặc Right
     * @param crouch    Nhấn S hoặc Down
     */
    public void handleInput(boolean moveLeft, boolean moveRight, boolean crouch) {
        if (dashTimer <= 0) {
            if (moveLeft && !moveRight) {
                velocityX = -speed;
                facingDir = -1;
            } else if (moveRight && !moveLeft) {
                velocityX = speed;
                facingDir = 1;
            } else {
                velocityX = 0;
            }
        }
        setCrouching(crouch);
    }

    /**
     * Nhảy và Double Jump: cho phép nhảy tối đa `maxJumps` lần (mặc định = 2).
     */
    public void jump() {
        if (jumpCount < maxJumps) {
            velocityY = Constants.PLAYER_JUMP_FORCE;
            jumpCount++;
            onGround = false;
            airTimer = 0.0;
            downTapTimer = 0.0;
            lastDownTapY = Double.NaN;
            dropThroughTimer = 0.0;
            dropThroughSurfaceY = Double.NaN;
        }
    }

    /**
     * Xử lý khi vừa nhấn phím xuống (S hoặc Mũi tên xuống).
     * Khi đang đứng trên bục và nhấn 2 lần liên tiếp trong khoảng thời gian ngắn,
     * kích hoạt trạng thái rơi xuyên qua bục đó.
     */
    public void onDownPressed() {
        if (!onGround) {
            downTapTimer = 0.0;
            lastDownTapY = Double.NaN;
            return;
        }

        double feetY = this.y + this.height;
        if (downTapTimer > 0 && !Double.isNaN(lastDownTapY) && Math.abs(feetY - lastDownTapY) <= 4.0) {
            downTapTimer = 0.0;
            lastDownTapY = Double.NaN;
            dropThroughTimer = Constants.PLAYER_DROP_THROUGH_DURATION;
            dropThroughSurfaceY = feetY;
            onGround = false;
        } else {
            downTapTimer = Constants.PLAYER_DROP_THROUGH_TAP_WINDOW;
            lastDownTapY = feetY;
        }
    }

    /**
     * Kiểm tra Player có đang trong trạng thái bỏ qua bục tại `surfaceTopY` để tụt xuống hay không.
     */
    public boolean shouldIgnorePlatform(double surfaceTopY) {
        return dropThroughTimer > 0
                && !Double.isNaN(dropThroughSurfaceY)
                && Math.abs(surfaceTopY - dropThroughSurfaceY) <= 4.0;
    }

    /**
     * Đổi trạng thái ngồi: CHỈ thu nhỏ chiều cao hitbox và giữ nguyên vị trí bàn chân,
     * KHÔNG làm nhân vật rơi xuống khỏi bệ đỡ.
     */
    public void setCrouching(boolean crouching) {
        if (this.isCrouching == crouching) {
            return;
        }
        this.isCrouching = crouching;
        if (crouching) {
            double diff = normalHeight - crouchHeight;
            this.y += diff;
            this.height = crouchHeight;
        } else {
            double diff = normalHeight - crouchHeight;
            this.y = Math.max(0, this.y - diff);
            this.height = normalHeight;
        }
    }

    /**
     * Lướt nhanh theo hướng đang nhìn (theo phương thức dash() trong UML).
     */
    public void dash() {
        if (dashCooldownTimer <= 0) {
            dashTimer = Constants.PLAYER_DASH_DURATION;
            dashCooldownTimer = Constants.PLAYER_DASH_COOLDOWN;
            velocityX = facingDir * Constants.PLAYER_DASH_SPEED;
        }
    }

    /**
     * Kích hoạt khiên Parry bằng phím Space để đỡ đòn đánh / đạn của Boss.
     */
    public void parry() {
        if (parryCooldownTimer <= 0 && !isParrying) {
            isParrying = true;
            parryTimer = Constants.PLAYER_PARRY_DURATION;
            parryCooldownTimer = Constants.PLAYER_PARRY_COOLDOWN;
        }
    }

    /**
     * Thực hiện đòn đánh mặc định theo UML (bắn về hướng đang di chuyển/nhìn).
     */
    @Override
    public void attack() {
        shoot();
    }

    /**
     * Bắn đạn theo hướng di chuyển/đang nhìn hiện tại (`facingDir`: -1 trái, 1 phải)
     * nếu đã hết thời gian hồi theo fireRate.
     * @return Đối tượng Bullet mới tạo, hoặc null nếu chưa hồi kịp theo fireRate.
     */
    public Bullet shoot() {
        if (shootCooldownTimer > 0 || !active) {
            return null;
        }
        shootCooldownTimer = 1.0 / fireRate;

        double startX = x + width / 2.0 + facingDir * (width * 0.35) - Constants.BULLET_SIZE / 2.0;
        double startY = y + height * 0.4 - Constants.BULLET_SIZE / 2.0;
        double vx = facingDir * Constants.BULLET_SPEED;
        double vy = 0.0;

        shootAnimTimer = Constants.PLAYER_SHOOT_POSE_DURATION;
        return new Bullet(startX, startY, vx, vy, damage, "PLAYER");
    }

    /**
     * Bắn đạn về phía tọa độ chỉ định (targetX, targetY) nếu đã hết thời gian hồi theo fireRate.
     * @return Đối tượng Bullet mới tạo, hoặc null nếu chưa hồi kịp theo fireRate.
     */
    public Bullet shoot(double targetX, double targetY) {
        if (shootCooldownTimer > 0 || !active) {
            return null;
        }
        shootCooldownTimer = 1.0 / fireRate;

        double startX = x + width / 2.0 - Constants.BULLET_SIZE / 2.0;
        double startY = y + height * 0.4 - Constants.BULLET_SIZE / 2.0;
        double dx = targetX - (x + width / 2.0);
        double dy = targetY - (y + height * 0.4);
        double length = Math.hypot(dx, dy);
        if (length < 1e-5) {
            dx = facingDir;
            dy = 0;
            length = 1.0;
        }

        double vx = (dx / length) * Constants.BULLET_SPEED;
        double vy = (dy / length) * Constants.BULLET_SPEED;
        facingDir = (dx >= 0) ? 1 : -1;
        shootAnimTimer = Constants.PLAYER_SHOOT_POSE_DURATION;

        return new Bullet(startX, startY, vx, vy, damage, "PLAYER");
    }

    /**
     * Nhận sát thương: nếu đang bật Parry hoặc đang trong trạng thái bất tử sau trúng đòn thì bỏ qua sát thương.
     */
    @Override
    public void takeDamage(int amount) {
        if (isParrying || isInvincible()) {
            // Đỡ đòn hoặc đang bất tử tạm thời, không mất máu
            return;
        }
        int hpBefore = this.hp;
        super.takeDamage(amount);
        if (amount > 0 && active && this.hp < hpBefore) {
            invincibilityTimer = Constants.PLAYER_INVINCIBILITY_DURATION;
            triggerHurtFlash();
        }
    }

    /**
     * Nhận sát thương môi trường từ mặt đất lava (trừ máu từ từ, không kích hoạt 2.5s bất tử).
     */
    public void takeLavaDamage(int amount) {
        if (amount <= 0 || !active) {
            return;
        }
        int hpBefore = this.hp;
        super.takeDamage(amount);
        if (this.hp < hpBefore) {
            triggerHurtFlash();
        }
    }

    /**
     * Cập nhật trạng thái đang chạm mặt đất lava (Map 2) để nhân vật nhấp nháy đỏ ngay khi tiếp xúc.
     */
    public void setTouchingLava(boolean touchingLava) {
        if (touchingLava && !this.touchingLava) {
            triggerHurtFlash();
        }
        this.touchingLava = touchingLava;
    }

    private void triggerHurtFlash() {
        boolean wasFlashing = isHurtFlashing();
        hurtFlashTimer = Constants.PLAYER_HURT_FLASH_DURATION;
        if (!wasFlashing) {
            hurtFlashBlinkTimer = 0.0;
        }
    }

    /**
     * Hồi máu khi ăn vật phẩm Tim và tạo hiệu ứng chữ `+x HP` màu xanh lá cây nổi trên đầu Player.
     */
    public void heal(int amount) {
        if (amount <= 0 || !active) {
            return;
        }
        this.hp = Math.min(this.maxHp, this.hp + amount);
        double offsetX = ((healPopups.size() % 3) - 1) * 14.0;
        healPopups.add(new HealPopup(amount, Constants.PLAYER_HEAL_POPUP_DURATION, offsetX));
    }

    /**
     * Cập nhật bộ đếm thời gian, trọng lực, vị trí và giới hạn biên màn hình mỗi frame.
     */
    @Override
    public void update(double deltaTime) {
        if (!active) return;

        // Cập nhật các bộ đếm hồi chiêu
        if (shootCooldownTimer > 0) shootCooldownTimer = Math.max(0, shootCooldownTimer - deltaTime);
        if (shootAnimTimer > 0) shootAnimTimer = Math.max(0.0, shootAnimTimer - deltaTime);
        if (parryCooldownTimer > 0) parryCooldownTimer = Math.max(0, parryCooldownTimer - deltaTime);
        if (dashCooldownTimer > 0) dashCooldownTimer = Math.max(0, dashCooldownTimer - deltaTime);
        if (invincibilityTimer > 0) invincibilityTimer = Math.max(0.0, invincibilityTimer - deltaTime);
        if (hurtFlashTimer > 0) hurtFlashTimer = Math.max(0.0, hurtFlashTimer - deltaTime);
        if (isHurtFlashing()) {
            hurtFlashBlinkTimer += deltaTime;
        } else {
            hurtFlashBlinkTimer = 0.0;
        }
        Iterator<HealPopup> popupIt = healPopups.iterator();
        while (popupIt.hasNext()) {
            HealPopup popup = popupIt.next();
            popup.timer += deltaTime;
            if (popup.timer >= popup.duration) {
                popupIt.remove();
            }
        }
        if (downTapTimer > 0) {
            downTapTimer = Math.max(0.0, downTapTimer - deltaTime);
            if (downTapTimer == 0.0) {
                lastDownTapY = Double.NaN;
            }
        }
        if (dropThroughTimer > 0) {
            dropThroughTimer = Math.max(0.0, dropThroughTimer - deltaTime);
            if (dropThroughTimer == 0.0) {
                dropThroughSurfaceY = Double.NaN;
            }
        }

        if (isParrying) {
            parryTimer -= deltaTime;
            if (parryTimer <= 0) {
                isParrying = false;
            }
        }

        if (dashTimer > 0) {
            dashTimer -= deltaTime;
            if (dashTimer <= 0) {
                velocityX = 0;
            }
        }

        // Áp dụng trọng lực
        velocityY += Constants.GRAVITY * deltaTime;

        // Cập nhật vị trí
        x += velocityX * deltaTime;
        y += velocityY * deltaTime;

        // Giả định rời mặt đất cho đến khi Level.checkBounds() xác nhận đứng trên bệ
        onGround = false;

        // Giới hạn không vượt quá 2 mép trái/phải và mép trên màn hình
        clampToScreen();
    }

    /**
     * Giữ Player luôn nằm trong khung màn hình chuẩn 1280x720.
     */
    public void clampToScreen() {
        clampHorizontalBounds(0.0, Constants.SCREEN_WIDTH);

        if (y < 0) {
            y = 0;
            if (velocityY < 0) velocityY = 0;
        } else if (y + height > Constants.SCREEN_HEIGHT) {
            y = Constants.SCREEN_HEIGHT - height;
            velocityY = 0;
            onGround = true;
            jumpCount = 0;
        }
    }

    /**
     * Giới hạn Player trong phạm vi ranh giới trái/phải `[minX, maxX]` (dùng cho 2 thanh rào ma trận ở Map 2).
     */
    public void clampHorizontalBounds(double minX, double maxX) {
        if (x < minX) {
            x = minX;
            if (velocityX < 0) velocityX = 0;
        } else if (x + width > maxX) {
            x = maxX - width;
            if (velocityX > 0) velocityX = 0;
        }
    }

    /**
     * Thông báo cho Player biết đã chạm mặt trên của mặt đất hoặc bệ đỡ (reset số lần nhảy).
     */
    public void landOnSurface(double surfaceTopY) {
        this.y = surfaceTopY - this.height;
        this.velocityY = 0;
        this.onGround = true;
        this.jumpCount = 0;
        this.dropThroughTimer = 0.0;
        this.dropThroughSurfaceY = Double.NaN;
    }

    /**
     * Cập nhật trạng thái và frame animation sau khi đã xử lý va chạm mặt đất/bệ đỡ.
     */
    public void updateAnimation(double deltaTime) {
        AnimState nextState = resolveAnimState();
        if (nextState != animState) {
            boolean keepRunStride = isRunAnimState(animState) && isRunAnimState(nextState);
            animState = nextState;
            if (!keepRunStride) {
                animTimer = 0.0;
                animFrame = 0;
            }
        }

        if (animState == AnimState.JUMP) {
            airTimer += deltaTime;
            if (airTimer < 0.06) {
                animFrame = 0;
            } else if (velocityY < -140.0) {
                animFrame = 1;
            } else {
                animFrame = 2;
            }
            return;
        }

        if (animState == AnimState.JUMP_SHOOT) {
            airTimer += deltaTime;
            animTimer += deltaTime;
            if (airTimer < 0.06) {
                animFrame = 0;
            } else {
                int cycleIdx = (int) (animTimer / Constants.PLAYER_SHOOT_FRAME_DURATION) % 3;
                animFrame = 2 + cycleIdx; // Frames 2..4: giơ tay + bắn trên không
            }
            return;
        }

        if (animState == AnimState.FALL) {
            animFrame = 0; // Frame rơi giơ 2 tay lên trời (player_fall_final.png)
            return;
        }

        airTimer = 0.0;
        int frameCount = getFrameCount(animState);
        if (frameCount <= 1) {
            animFrame = 0;
            return;
        }

        double frameDuration = getFrameDuration(animState);
        animTimer += deltaTime;
        while (animTimer >= frameDuration) {
            animTimer -= frameDuration;
            animFrame = (animFrame + 1) % frameCount;
        }
    }

    private AnimState resolveAnimState() {
        if (isCrouching) {
            return AnimState.CROUCH;
        }
        if (!onGround) {
            if (velocityY > 80.0) {
                return (shootAnimTimer > 0) ? AnimState.FALL_SHOOT : AnimState.FALL;
            }
            return (shootAnimTimer > 0) ? AnimState.JUMP_SHOOT : AnimState.JUMP;
        }
        int moveDir = getHorizontalMoveDir();
        if (moveDir != 0) {
            if (shootAnimTimer > 0) {
                return (moveDir == facingDir) ? AnimState.RUN_SHOOT : AnimState.RUN_SHOOT_BACKWARD;
            }
            return AnimState.RUN;
        }
        if (shootAnimTimer > 0) {
            return AnimState.STAND_SHOOT;
        }
        return AnimState.IDLE;
    }

    private int getHorizontalMoveDir() {
        if (velocityX > 1e-3) return 1;
        if (velocityX < -1e-3) return -1;
        return 0;
    }

    private boolean isRunAnimState(AnimState s) {
        return s == AnimState.RUN || s == AnimState.RUN_SHOOT || s == AnimState.RUN_SHOOT_BACKWARD;
    }

    private int getFrameCount(AnimState s) {
        return switch (s) {
            case IDLE -> 2;
            case STAND_SHOOT, FALL_SHOOT -> 3;
            case RUN, RUN_SHOOT, RUN_SHOOT_BACKWARD, JUMP_SHOOT -> 6;
            case JUMP -> 4;
            case FALL, CROUCH -> 1;
        };
    }

    private double getFrameDuration(AnimState s) {
        return switch (s) {
            case IDLE -> Constants.PLAYER_IDLE_FRAME_DURATION;
            case RUN, RUN_SHOOT, RUN_SHOOT_BACKWARD -> Constants.PLAYER_RUN_FRAME_DURATION;
            case STAND_SHOOT, FALL_SHOOT, JUMP_SHOOT -> Constants.PLAYER_SHOOT_FRAME_DURATION;
            default -> 0.1;
        };
    }

    private String getSpriteSheetPath(AnimState s) {
        return switch (s) {
            case IDLE -> Constants.IMG_PLAYER_IDLE;
            case STAND_SHOOT -> Constants.IMG_PLAYER_STAND_SHOOT;
            case RUN -> Constants.IMG_PLAYER_RUN;
            case RUN_SHOOT -> Constants.IMG_PLAYER_RUN_SHOOT;
            case RUN_SHOOT_BACKWARD -> Constants.IMG_PLAYER_RUN_SHOOT_BACKWARD;
            case JUMP -> Constants.IMG_PLAYER_JUMP;
            case JUMP_SHOOT -> Constants.IMG_PLAYER_JUMP_SHOOT;
            case FALL -> Constants.IMG_PLAYER_FALL;
            case FALL_SHOOT -> Constants.IMG_PLAYER_FALL_SHOOT;
            case CROUCH -> Constants.IMG_PLAYER_CROUCH;
        };
    }

    private int resolveDrawFacingDir() {
        int moveDir = getHorizontalMoveDir();
        if (animState == AnimState.RUN && moveDir != 0) {
            return moveDir;
        }
        if ((animState == AnimState.JUMP || animState == AnimState.FALL) && moveDir != 0 && shootAnimTimer <= 0) {
            return moveDir;
        }
        return facingDir;
    }

    private void drawSpriteFrame(GraphicsContext gc, Image img,
                                 double sx, double sy, double sw, double sh,
                                 double dx, double dy, double dw, double dh,
                                 boolean flipHorizontal) {
        boolean prevSmoothing = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        if (flipHorizontal) {
            gc.save();
            gc.translate(dx + dw, dy);
            gc.scale(-1, 1);
            gc.drawImage(img, sx, sy, sw, sh, 0, 0, dw, dh);
            gc.restore();
        } else {
            gc.drawImage(img, sx, sy, sw, sh, dx, dy, dw, dh);
        }
        gc.setImageSmoothing(prevSmoothing);
    }

    /**
     * Vẽ nhân vật theo trạng thái motion (đứng yên, chạy, chạy bắn, nhảy, ngồi); nếu thiếu ảnh thì vẽ khối mặc định.
     */
    @Override
    public void render(GraphicsContext gc) {
        if (!active) return;

        double prevAlpha = gc.getGlobalAlpha();
        if (isInvincible() && ((int) (invincibilityTimer * 12.0) % 2 == 0)) {
            gc.setGlobalAlpha(0.4);
        }

        boolean showRedFlash = isHurtRedFrameVisible();
        boolean flipLeft = resolveDrawFacingDir() < 0;
        String sheetPath = getSpriteSheetPath(animState);
        Image sheet = showRedFlash
                ? AssetManager.getRedTintedImage(sheetPath)
                : AssetManager.getImage(sheetPath);
        if (sheet != null) {
            int frameW = Constants.PLAYER_SPRITE_FRAME_WIDTH;
            int frameH = Constants.PLAYER_SPRITE_FRAME_HEIGHT;
            int totalFrames = Math.max(1, (int) (sheet.getWidth() / frameW));
            int frameIdx = Math.floorMod(animFrame, totalFrames);
            double sx = frameIdx * frameW;

            double renderHeight = normalHeight;
            double renderWidth = renderHeight * ((double) frameW / frameH);
            double drawX = x + (width - renderWidth) / 2.0;
            double drawY = (y + height) - renderHeight;

            drawSpriteFrame(gc, sheet, sx, 0, frameW, frameH,
                    drawX, drawY, renderWidth, renderHeight, flipLeft);
        } else {
            Image fallback = showRedFlash
                    ? AssetManager.getRedTintedImage(Constants.IMG_PLAYER)
                    : AssetManager.getImage(Constants.IMG_PLAYER);
            if (fallback != null) {
                drawSpriteFrame(gc, fallback, 0, 0, fallback.getWidth(), fallback.getHeight(),
                        x, y, width, height, flipLeft);
            } else {
                // Thân nhân vật (nhấp nháy đỏ toàn thân khi mất máu / chạm lava)
                gc.setFill(showRedFlash ? Color.CRIMSON : (isCrouching ? Color.DEEPSKYBLUE : Color.DODGERBLUE));
                gc.fillRoundRect(x, y, width, height, 8, 8);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2);
                gc.strokeRoundRect(x, y, width, height, 8, 8);

                // Mắt / hướng nhìn
                double eyeX = (facingDir < 0) ? x + 8 : x + width - 16;
                gc.setFill(Color.WHITE);
                gc.fillOval(eyeX, y + 10, 8, 8);
            }
        }

        // Vẽ vòng khiên sáng khi đang bật Parry (Space)
        if (isParrying) {
            gc.setStroke(Color.AQUA);
            gc.setLineWidth(4);
            gc.strokeOval(x - 10, y - 8, width + 20, height + 16);
        }
        gc.setGlobalAlpha(prevAlpha);

        // Vẽ hiệu ứng chữ "+x HP" màu xanh lá cây bay lên trên đầu Player
        if (!healPopups.isEmpty()) {
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(AssetManager.getGameFont(18));
            for (HealPopup popup : healPopups) {
                double progress = Math.min(1.0, popup.timer / popup.duration);
                double drawX = x + width / 2.0 + popup.offsetX;
                double drawY = y - 10.0 - progress * 38.0;
                double alpha = Math.max(0.0, 1.0 - progress * 0.85);
                String text = "+" + popup.amount + " HP";

                gc.setGlobalAlpha(alpha);
                gc.setStroke(Color.DARKGREEN);
                gc.setLineWidth(3.0);
                gc.strokeText(text, drawX, drawY);
                gc.setFill(Color.LIME);
                gc.fillText(text, drawX, drawY);
            }
            gc.setGlobalAlpha(prevAlpha);
            gc.setTextAlign(TextAlignment.LEFT);
        }
    }

    // --- Getters & Setters ---
    public boolean isParrying() { return isParrying; }
    public boolean isInvincible() { return invincibilityTimer > 0.0; }
    public double getInvincibilityRemaining() { return invincibilityTimer; }
    public boolean isHurtFlashing() { return touchingLava || hurtFlashTimer > 0.0; }
    public boolean isTouchingLava() { return touchingLava; }
    public boolean isHurtRedFrameVisible() {
        if (!isHurtFlashing()) {
            return false;
        }
        int phase = (int) (hurtFlashBlinkTimer / Constants.PLAYER_HURT_FLASH_BLINK_INTERVAL);
        return phase % 2 == 0;
    }
    public double getHurtFlashRemaining() { return hurtFlashTimer; }
    public boolean isCrouching() { return isCrouching; }
    public boolean isOnGround() { return onGround; }
    public void setOnGround(boolean onGround) { this.onGround = onGround; }

    public int getJumpCount() { return jumpCount; }
    public int getMaxJumps() { return maxJumps; }

    public double getVelocityX() { return velocityX; }
    public void setVelocityX(double velocityX) { this.velocityX = velocityX; }

    public double getVelocityY() { return velocityY; }
    public void setVelocityY(double velocityY) { this.velocityY = velocityY; }

    public double getFireRate() { return fireRate; }
    public void setFireRate(double fireRate) { this.fireRate = Math.max(0.2, fireRate); }

    public double getParryCooldownRemaining() { return parryCooldownTimer; }
    public int getActiveHealPopupCount() { return healPopups.size(); }
    public int getFacingDir() { return facingDir; }
    public void setFacingDir(int facingDir) { this.facingDir = (facingDir >= 0) ? 1 : -1; }
    public String getAnimStateName() { return animState.name(); }
    public int getAnimFrame() { return animFrame; }
    public PlayerProfile getProfile() { return profile; }
    public void setProfile(PlayerProfile profile) { this.profile = profile; }
}
