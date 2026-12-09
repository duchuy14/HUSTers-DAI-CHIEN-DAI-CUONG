/*
 * Công dụng: Quản lý màn chơi (Map 1: Giải Tích I và Map 2: Đại Số Tuyến Tính), các bệ nhảy một chiều,
 *            Boss tương ứng, danh sách đạn và bẫy trong màn (khớp class Level trong file UML).
 * Lưu ý:
 * - Map 1: Boss Giải Tích bên phải, 5 bệ nhảy bố cục 2-1-2 ở khu vực bên trái.
 * - Map 2: Boss Đại Số bên trái, ma trận bệ nhảy 4x4 bị kẹp giữa 2 thanh [ ] hai bên (không thể nhảy qua)
 *          và mặt đất lava gây mất máu từ từ khi đứng xuống.
 * Dependencies: entities.*, core.Constants, utils.AssetManager, javafx.geometry.Rectangle2D.
 */
package com.SOOP.husterfight.core;

import com.SOOP.husterfight.entities.BossDaiSo;
import com.SOOP.husterfight.entities.BossGiaiTich;
import com.SOOP.husterfight.entities.Bullet;
import com.SOOP.husterfight.entities.Enemy;
import com.SOOP.husterfight.entities.Entity;
import com.SOOP.husterfight.entities.HeartPickup;
import com.SOOP.husterfight.entities.MatrixExplosionHazard;
import com.SOOP.husterfight.entities.Player;
import com.SOOP.husterfight.entities.TanHazard;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Level {

    private final int levelId;
    private String levelName;
    private Image background;
    private Image groundImage;
    private Image matrixLeftWallImage;
    private Image matrixRightWallImage;

    private final List<Rectangle2D> interactableZones = new ArrayList<>(); // Mặt đất + các bệ nhảy
    private final List<String> platformTexturePaths = new ArrayList<>();   // Ảnh từng bệ nhảy (index >= 1)
    private final List<Rectangle2D> matrixCellPlatforms = new ArrayList<>(); // 16 ô ma trận 4x4 của Map 2

    private Enemy boss;
    private final List<Bullet> projectiles = new ArrayList<>();
    private final List<TanHazard> hazards = new ArrayList<>();
    private final List<MatrixExplosionHazard> matrixExplosions = new ArrayList<>();
    private final List<HeartPickup> hearts = new ArrayList<>();

    private double playMinX = 0.0;
    private double playMaxX = Constants.SCREEN_WIDTH;
    private boolean lavaGround = false;
    private double lavaAnimTime = 0.0;
    private double heartSpawnTimer = 6.0;

    private Color skyColor = Color.web("#16213e");
    private Color platformColor = Color.web("#4e6e81");
    private Color groundColor = Color.web("#2c3e50");
    private final Random random = new Random();

    public Level() {
        this(1);
    }

    public Level(int levelId) {
        this.levelId = (levelId == 2) ? 2 : 1;
        loadLevel();
    }

    /**
     * Khởi tạo lại bản đồ, Boss và các bệ nhảy tương ứng với Map 1 hoặc Map 2.
     */
    public final void loadLevel() {
        interactableZones.clear();
        platformTexturePaths.clear();
        matrixCellPlatforms.clear();
        projectiles.clear();
        hazards.clear();
        matrixExplosions.clear();
        hearts.clear();
        heartSpawnTimer = nextHeartSpawnDelay();

        // 1. Thêm mặt đất chính (bounding box toàn chiều ngang đáy màn hình)
        interactableZones.add(new Rectangle2D(0, Constants.GROUND_Y, Constants.SCREEN_WIDTH, Constants.GROUND_HEIGHT));

        if (levelId == 2) {
            loadMap2();
        } else {
            loadMap1();
        }
    }

    private void loadMap1() {
        levelName = "Map 1: Giải Tích I";
        skyColor = Color.web("#16213e");
        platformColor = Color.web("#3b6978");
        groundColor = Color.web("#204051");
        background = AssetManager.getImage(Constants.IMG_BG_1);
        groundImage = AssetManager.getImage(Constants.IMG_GROUND_1);
        matrixLeftWallImage = null;
        matrixRightWallImage = null;
        playMinX = 0.0;
        playMaxX = Constants.SCREEN_WIDTH;
        lavaGround = false;
        boss = new BossGiaiTich(Constants.BOSS_START_X, Constants.BOSS_START_Y);

        generateMap1Platforms();
    }

    private void loadMap2() {
        levelName = "Map 2: Đại Số Tuyến Tính";
        skyColor = Color.web("#1e1b2e");
        platformColor = Color.web("#8b5cf6");
        groundColor = Color.web("#9a3412");
        background = AssetManager.getImage(Constants.IMG_BG_2);
        if (background == null) {
            background = AssetManager.getImage(Constants.IMG_BG_1);
        }
        groundImage = AssetManager.getImage(Constants.IMG_GROUND_LAVA);
        matrixLeftWallImage = AssetManager.getImage(Constants.IMG_MATRIX_LEFT_SIGN);
        matrixRightWallImage = AssetManager.getImage(Constants.IMG_MATRIX_RIGHT_SIGN);

        playMinX = Constants.MAP2_PLAY_MIN_X;
        playMaxX = Constants.MAP2_PLAY_MAX_X;
        lavaGround = true;
        boss = new BossDaiSo(Constants.BOSS2_START_X, Constants.BOSS2_START_Y);

        generateMatrixPlatforms();
    }

    /**
     * Sinh 5 bệ nhảy cho Map 1 theo bố cục 3 tầng:
     * - Tầng 1: 2 bục (trái & phải)
     * - Tầng 2: 1 bục nằm chính giữa
     * - Tầng 3: 2 bục giống tầng 1
     */
    private void generateMap1Platforms() {
        double[] tierY = {515.0, 390.0, 265.0};
        double playAreaWidth = Constants.BOSS_MIN_X - 10.0; // 910 px
        double playCenterX = playAreaWidth / 2.0;           // 455 px
        double platWidth = 176.0;
        double platHeight = 24.0;
        double leftX = 130.0;
        double rightX = playAreaWidth - leftX - platWidth;  // 604 px
        double centerX = playCenterX - platWidth / 2.0;     // 367 px

        List<String> textures = new ArrayList<>(List.of(Constants.IMG_MAP1_PLATFORMS));
        Collections.shuffle(textures, random);

        int texIdx = 0;
        interactableZones.add(new Rectangle2D(leftX, tierY[0], platWidth, platHeight));
        platformTexturePaths.add(textures.get(texIdx++));
        interactableZones.add(new Rectangle2D(rightX, tierY[0], platWidth, platHeight));
        platformTexturePaths.add(textures.get(texIdx++));

        interactableZones.add(new Rectangle2D(centerX, tierY[1], platWidth, platHeight));
        platformTexturePaths.add(textures.get(texIdx++));

        interactableZones.add(new Rectangle2D(leftX, tierY[2], platWidth, platHeight));
        platformTexturePaths.add(textures.get(texIdx++));
        interactableZones.add(new Rectangle2D(rightX, tierY[2], platWidth, platHeight));
        platformTexturePaths.add(textures.get(texIdx));
    }

    /**
     * Sinh lưới bệ nhảy ma trận 4x4 (16 ô) nằm gọn giữa 2 thanh ranh giới `[` và `]` của Map 2.
     */
    private void generateMatrixPlatforms() {
        double arenaWidth = Constants.MAP2_PLAY_MAX_X - Constants.MAP2_PLAY_MIN_X;
        double colSpan = arenaWidth / Constants.MAP2_MATRIX_COLS;
        double cellW = Constants.MAP2_CELL_PLATFORM_WIDTH;
        double cellH = Constants.MAP2_CELL_PLATFORM_HEIGHT;

        for (int r = 0; r < Constants.MAP2_MATRIX_ROWS; r++) {
            double py = Constants.MAP2_ROW_Y[r];
            for (int c = 0; c < Constants.MAP2_MATRIX_COLS; c++) {
                double colCenterX = Constants.MAP2_PLAY_MIN_X + (c + 0.5) * colSpan;
                double px = colCenterX - cellW / 2.0;
                Rectangle2D cell = new Rectangle2D(px, py, cellW, cellH);
                interactableZones.add(cell);
                matrixCellPlatforms.add(cell);
                platformTexturePaths.add(Constants.IMG_MATRIX_CELL_PLATFORM);
            }
        }
    }

    public double getPlayerStartX() {
        if (levelId == 2 && matrixCellPlatforms.size() >= 15) {
            Rectangle2D startCell = matrixCellPlatforms.get(3 * Constants.MAP2_MATRIX_COLS + 2);
            return startCell.getMinX() + (startCell.getWidth() - Constants.PLAYER_WIDTH) / 2.0;
        }
        return Constants.PLAYER_START_X;
    }

    public double getPlayerStartY() {
        if (levelId == 2 && matrixCellPlatforms.size() >= 15) {
            Rectangle2D startCell = matrixCellPlatforms.get(3 * Constants.MAP2_MATRIX_COLS + 2);
            return startCell.getMinY() - Constants.PLAYER_HEIGHT;
        }
        return Constants.PLAYER_START_Y;
    }

    public int getPlayerStartFacingDir() {
        return (levelId == 2) ? -1 : 1;
    }

    public void updateEnvironment(double deltaTime) {
        if (lavaGround) {
            lavaAnimTime += deltaTime;
        }

        heartSpawnTimer -= deltaTime;
        if (heartSpawnTimer <= 0.0) {
            heartSpawnTimer = nextHeartSpawnDelay();
            spawnRandomHeart();
        }
    }

    private double nextHeartSpawnDelay() {
        return Constants.HEART_SPAWN_MIN_INTERVAL
                + random.nextDouble() * (Constants.HEART_SPAWN_MAX_INTERVAL - Constants.HEART_SPAWN_MIN_INTERVAL);
    }

    private void spawnRandomHeart() {
        double hx;
        double hy;
        if (levelId == 2 && !matrixCellPlatforms.isEmpty()) {
            Rectangle2D cell = matrixCellPlatforms.get(random.nextInt(matrixCellPlatforms.size()));
            hx = cell.getMinX() + (cell.getWidth() - Constants.HEART_SIZE) / 2.0;
            hy = cell.getMinY() - Constants.HEART_SIZE - 14.0;
        } else {
            double minX = 90.0;
            double maxX = Math.max(minX + 20.0, Constants.BOSS_MIN_X - Constants.HEART_SIZE - 40.0);
            double minY = 210.0;
            double maxY = Constants.GROUND_Y - Constants.HEART_SIZE - 26.0;
            hx = minX + random.nextDouble() * (maxX - minX);
            hy = minY + random.nextDouble() * (maxY - minY);
        }
        hearts.add(new HeartPickup(hx, hy));
    }

    /**
     * Kiểm tra Player có đang đứng trên mặt đất lava ở Map 2 hay không.
     */
    public boolean isPlayerOnLava(Player player) {
        if (!lavaGround || player == null || !player.isActive() || !player.isOnGround()) {
            return false;
        }
        return (player.getY() + player.getHeight()) >= Constants.GROUND_Y - 2.0;
    }

    /**
     * Phiên bản checkBounds(Entity) theo chữ ký UML Level.
     */
    public void checkBounds(Entity obj) {
        if (obj instanceof Player player) {
            checkBounds(player, player.getX(), player.getY(), player.getHeight());
        }
    }

    /**
     * Kiểm tra và xử lý va chạm giữa Player với ranh giới 2 bên, mặt đất và các bệ nhảy (bệ một chiều).
     */
    public void checkBounds(Player player, double prevX, double prevY, double prevHeight) {
        if (player == null || interactableZones.isEmpty()) {
            return;
        }

        // 0. Chặn cứng 2 biên trái/phải của màn chơi (đặc biệt là 2 thanh [ ] ở Map 2)
        player.clampHorizontalBounds(playMinX, playMaxX);

        // 1. Bảo vệ mặt đất chính (index 0): không bao giờ lọt xuống dưới đất
        Rectangle2D ground = interactableZones.get(0);
        double currentBottom = player.getY() + player.getHeight();
        if (currentBottom > ground.getMinY()
                || (currentBottom >= ground.getMinY() && player.getVelocityY() >= 0)) {
            player.landOnSurface(ground.getMinY());
            return;
        }

        // 2. Bệ nhảy một chiều (index >= 1): khi đang bay lên (velocityY < 0) thì đi xuyên hoàn toàn
        if (player.getVelocityY() < 0) {
            return;
        }

        double prevBottom = prevY + prevHeight;
        double footInset = (levelId == 2) ? 8.0 : 0.0;
        double playerLeft = player.getX() + footInset;
        double playerRight = player.getX() + player.getWidth() - footInset;
        double bestSurfaceY = Double.POSITIVE_INFINITY;

        for (int i = 1; i < interactableZones.size(); i++) {
            Rectangle2D plat = interactableZones.get(i);
            if (player.shouldIgnorePlatform(plat.getMinY())) {
                continue;
            }
            boolean overlapsX = playerRight > plat.getMinX() && playerLeft < plat.getMaxX();
            boolean wasAbove = prevBottom <= plat.getMinY() + 4.0;
            boolean reachedTop = currentBottom >= plat.getMinY();

            if (overlapsX && wasAbove && reachedTop && plat.getMinY() < bestSurfaceY) {
                bestSurfaceY = plat.getMinY();
            }
        }

        if (bestSurfaceY < Double.POSITIVE_INFINITY) {
            player.landOnSurface(bestSurfaceY);
        }
    }

    /**
     * Vẽ nền màn chơi, ranh giới/ma trận, mặt đất (hoặc lava) và toàn bộ bệ nhảy.
     */
    public void renderBackground(GraphicsContext gc) {
        boolean prevSmoothing = gc.isImageSmoothing();
        gc.setImageSmoothing(false);

        if (background != null) {
            gc.drawImage(background, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        } else {
            gc.setFill(skyColor);
            gc.fillRect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        }

        if (levelId == 2) {
            renderMap2Brackets(gc);
        }

        // Vẽ mặt đất (index 0) và các bệ nhảy (index >= 1)
        for (int i = 0; i < interactableZones.size(); i++) {
            Rectangle2D zone = interactableZones.get(i);
            if (i == 0) {
                renderGround(gc, zone);
            } else {
                String texPath = (i - 1 < platformTexturePaths.size()) ? platformTexturePaths.get(i - 1) : null;
                Image platImg = (texPath != null) ? AssetManager.getImage(texPath) : null;
                if (platImg != null) {
                    gc.drawImage(platImg, zone.getMinX(), zone.getMinY(), zone.getWidth(), zone.getHeight());
                } else {
                    gc.setFill(platformColor);
                    gc.fillRoundRect(zone.getMinX(), zone.getMinY(), zone.getWidth(), zone.getHeight(), 6, 6);
                    gc.setStroke(Color.LIGHTGRAY);
                    gc.setLineWidth(2);
                    gc.strokeRoundRect(zone.getMinX(), zone.getMinY(), zone.getWidth(), zone.getHeight(), 6, 6);
                }
            }
        }

        gc.setImageSmoothing(prevSmoothing);
    }

    private void renderMap2Brackets(GraphicsContext gc) {
        // Phủ nền tối nhẹ phía sau ma trận để các ô 4x4 và hiệu ứng nổ nổi bật trên nền nhà C1
        gc.setFill(Color.rgb(15, 23, 42, 0.32));
        gc.fillRect(Constants.MAP2_PLAY_MIN_X, Constants.MAP2_WALL_Y,
                Constants.MAP2_PLAY_MAX_X - Constants.MAP2_PLAY_MIN_X, Constants.MAP2_WALL_HEIGHT);

        if (matrixLeftWallImage != null) {
            gc.drawImage(matrixLeftWallImage, Constants.MAP2_LEFT_WALL_X, Constants.MAP2_WALL_Y,
                    Constants.MAP2_WALL_WIDTH, Constants.MAP2_WALL_HEIGHT);
        } else {
            gc.setFill(Color.SADDLEBROWN);
            gc.fillRect(Constants.MAP2_LEFT_WALL_X, Constants.MAP2_WALL_Y, 14, Constants.MAP2_WALL_HEIGHT);
        }

        if (matrixRightWallImage != null) {
            gc.drawImage(matrixRightWallImage, Constants.MAP2_RIGHT_WALL_X, Constants.MAP2_WALL_Y,
                    Constants.MAP2_WALL_WIDTH, Constants.MAP2_WALL_HEIGHT);
        } else {
            gc.setFill(Color.SADDLEBROWN);
            gc.fillRect(Constants.MAP2_RIGHT_WALL_X + 34, Constants.MAP2_WALL_Y, 14, Constants.MAP2_WALL_HEIGHT);
        }
    }

    private void renderGround(GraphicsContext gc, Rectangle2D zone) {
        if (lavaGround && groundImage != null) {
            int frameW = Constants.MAP2_LAVA_FRAME_WIDTH;
            int frameH = Constants.MAP2_LAVA_FRAME_HEIGHT;
            int frameCount = Math.max(1, (int) (groundImage.getHeight() / frameH));
            int frameIdx = ((int) (lavaAnimTime / Constants.MAP2_LAVA_FRAME_DURATION)) % frameCount;
            double crestMargin = 16.0; // Phần sóng/bọt lava nhô nhẹ lên trên mặt đất
            gc.drawImage(groundImage, 0, frameIdx * frameH, frameW, frameH,
                    zone.getMinX(), zone.getMinY() - crestMargin,
                    zone.getWidth(), zone.getHeight() + crestMargin);
            return;
        }
        if (groundImage != null) {
            gc.drawImage(groundImage, zone.getMinX(), zone.getMinY(), zone.getWidth(), zone.getHeight());
            return;
        }
        if (lavaGround) {
            // Mặt đất lava tạm thời (ảnh thêm sau) với sóng nhiệt cam/đỏ
            gc.setFill(Color.web("#7c2d12"));
            gc.fillRect(zone.getMinX(), zone.getMinY(), zone.getWidth(), zone.getHeight());
            gc.setFill(Color.web("#ea580c"));
            gc.fillRect(zone.getMinX(), zone.getMinY(), zone.getWidth(), 18);

            double waveOffset = (lavaAnimTime * 40.0) % 64.0;
            gc.setFill(Color.web("#facc15"));
            for (double lx = -64.0 + waveOffset; lx < Constants.SCREEN_WIDTH; lx += 64.0) {
                gc.fillOval(lx, zone.getMinY() + 3, 28, 8);
            }
            return;
        }

        gc.setFill(groundColor);
        gc.fillRect(zone.getMinX(), zone.getMinY(), zone.getWidth(), zone.getHeight());
        gc.setStroke(Color.LIGHTSLATEGRAY);
        gc.setLineWidth(2);
        gc.strokeLine(0, zone.getMinY(), Constants.SCREEN_WIDTH, zone.getMinY());
    }

    // --- Getters ---
    public int getLevelId() { return levelId; }
    public String getLevelName() { return levelName; }
    public List<Rectangle2D> getInteractableZones() { return interactableZones; }
    public List<String> getPlatformTexturePaths() { return platformTexturePaths; }
    public List<Rectangle2D> getMatrixCellPlatforms() { return matrixCellPlatforms; }
    public Enemy getBoss() { return boss; }
    public List<Bullet> getProjectiles() { return projectiles; }
    public List<TanHazard> getHazards() { return hazards; }
    public List<MatrixExplosionHazard> getMatrixExplosions() { return matrixExplosions; }
    public List<HeartPickup> getHearts() { return hearts; }
    public boolean isLavaGround() { return lavaGround; }
    public double getPlayMinX() { return playMinX; }
    public double getPlayMaxX() { return playMaxX; }
}
