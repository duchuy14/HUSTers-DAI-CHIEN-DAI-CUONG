/*
 * Công dụng: Vẽ và xử lý tương tác chuột cho Giao diện Chính (màn hình Tiêu đề có hiệu ứng hover phát sáng
 *            phóng to mượt -> nhấn vào mở 4 nút gỗ MAP 1 / MAP 2 / CÀI ĐẶT / THOÁT, khóa tối Map 2 khi
 *            chưa qua Map 1), Menu tạm dừng (ESC) và màn hình Kết thúc.
 * Dependencies: core.Constants, core.GameState, utils.AssetManager, javafx.geometry.Rectangle2D.
 */
package com.SOOP.husterfight.ui;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.core.GameState;
import com.SOOP.husterfight.utils.AssetManager;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class MenuView {

    // Các hành động trả về khi người chơi click vào nút trên Menu
    public enum Action {
        NONE,
        RESUME,
        SELECT_MAP_1,
        SELECT_MAP_2,
        NEXT_MAP,
        MAIN_MENU,
        RETRY,
        EXIT,
        SELECT_GENDER_MALE,
        SELECT_GENDER_FEMALE
    }

    public enum MainSubScreen {
        TITLE,
        MENU_BUTTONS,
        OPTIONS
    }

    private boolean pauseOptionsOpen = false;
    private MainSubScreen mainSubScreen = MainSubScreen.TITLE;
    private int selectedMap = 1;

    // Biến nội suy cho hiệu ứng hover & chuyển màn mượt
    private double animTime = 0.0;
    private double titleHoverProgress = 0.0;
    private double menuRevealProgress = 1.0;
    private double optionsRevealProgress = 1.0;
    private final double[] woodBtnHover = new double[4];
    private double optBackHover = 0.0;
    private double victoryAnimTime = 0.0;
    private double victoryContinueHover = 0.0;
    private double defeatRetryHover = 0.0;
    private double defeatMenuHover = 0.0;

    // --- Vùng bấm Giao diện Chính ---
    private final Rectangle2D titleHitBox = new Rectangle2D(200, 200, 880, 280);
    private final Rectangle2D btnBackToTitle = new Rectangle2D(24, 20, 140, 38);
    private final Rectangle2D btnMainMap1 = new Rectangle2D(460, 172, 360, 74);
    private final Rectangle2D btnMainMap2 = new Rectangle2D(460, 268, 360, 74);
    private final Rectangle2D btnMainOptions = new Rectangle2D(460, 364, 360, 74);
    private final Rectangle2D btnMainExit = new Rectangle2D(460, 460, 360, 74);
    private final Rectangle2D btnOptionsBack = new Rectangle2D(460, 422, 360, 72);

    // Tọa độ tương đối các ngôi sao lấp lánh quanh Tiêu đề khi hover
    private static final double[][] TITLE_SPARKLES = {
            {-0.46, -0.40, 0.0}, {-0.32, -0.48, 1.1}, {-0.12, -0.45, 2.3}, {0.14, -0.47, 0.7},
            {0.34, -0.44, 1.9}, {0.47, -0.34, 3.1}, {0.50, -0.04, 0.4}, {0.48, 0.28, 2.6},
            {0.36, 0.46, 1.4}, {0.12, 0.49, 2.9}, {-0.10, 0.48, 0.9}, {-0.35, 0.45, 2.1},
            {-0.49, 0.26, 3.4}, {-0.50, -0.05, 1.6}, {-0.23, 0.06, 2.5}, {0.25, 0.04, 0.2}
    };

    // --- Vùng bấm màn hình Game Over / Victory ---
    private final Rectangle2D btnVictoryContinue = new Rectangle2D(460, 586, 360, 74);
    private final Rectangle2D btnDefeatRetry = new Rectangle2D(460, 326, 360, 74);
    private final Rectangle2D btnDefeatMainMenu = new Rectangle2D(460, 424, 360, 74);

    // Tọa độ tương đối các đốm sao vàng/xanh bay quanh +100 DRL khi chiến thắng
    private static final double[][] VICTORY_SPARKLES = {
            {-0.46, -0.45, 0.0, 1.0}, {-0.26, -0.58, 1.2, 0.0}, {0.02, -0.54, 2.5, 1.0}, {0.28, -0.56, 0.8, 0.0},
            {0.47, -0.38, 1.9, 1.0}, {0.50, 0.08, 3.1, 0.0}, {0.42, 0.48, 0.6, 1.0}, {-0.43, 0.45, 2.2, 0.0},
            {-0.51, 0.05, 1.5, 1.0}, {-0.14, 0.56, 2.9, 1.0}, {0.18, 0.54, 0.3, 0.0}, {0.36, -0.18, 2.1, 1.0}
    };

    /**
     * Cập nhật nội suy mượt cho hiệu ứng hover Tiêu đề, phát sáng, mở danh sách nút và màn hình Chiến thắng.
     */
    public void update(double deltaTime, GameState state, boolean map2Unlocked, double mouseX, double mouseY) {
        double dt = Math.max(0.0, Math.min(0.05, deltaTime));
        animTime += dt;

        double smoothFactor = 1.0 - Math.exp(-dt * 11.0);
        if (state == GameState.GAME_OVER) {
            victoryAnimTime += dt;
            double contTarget = btnVictoryContinue.contains(mouseX, mouseY) ? 1.0 : 0.0;
            victoryContinueHover = clamp01(victoryContinueHover + (contTarget - victoryContinueHover) * smoothFactor);
            double retryTarget = btnDefeatRetry.contains(mouseX, mouseY) ? 1.0 : 0.0;
            double menuTarget = btnDefeatMainMenu.contains(mouseX, mouseY) ? 1.0 : 0.0;
            defeatRetryHover = clamp01(defeatRetryHover + (retryTarget - defeatRetryHover) * smoothFactor);
            defeatMenuHover = clamp01(defeatMenuHover + (menuTarget - defeatMenuHover) * smoothFactor);
            return;
        }

        if (state == GameState.PAUSED) {
            if (pauseOptionsOpen) {
                optionsRevealProgress = Math.min(1.0, optionsRevealProgress + dt * 4.0);
                double backTarget = btnOptionsBack.contains(mouseX, mouseY) ? 1.0 : 0.0;
                optBackHover = clamp01(optBackHover + (backTarget - optBackHover) * smoothFactor);
            } else {
                menuRevealProgress = Math.min(1.0, menuRevealProgress + dt * 3.6);
                Rectangle2D[] boxes = {btnMainMap1, btnMainMap2, btnMainOptions, btnMainExit};
                for (int i = 0; i < boxes.length; i++) {
                    boolean locked = (i == 1 && !map2Unlocked);
                    double target = (!locked && boxes[i].contains(mouseX, mouseY)) ? 1.0 : 0.0;
                    woodBtnHover[i] = clamp01(woodBtnHover[i] + (target - woodBtnHover[i]) * smoothFactor);
                }
            }
            return;
        }

        if (state != GameState.MENU) {
            return;
        }

        double titleTarget = (mainSubScreen == MainSubScreen.TITLE && titleHitBox.contains(mouseX, mouseY)) ? 1.0 : 0.0;
        titleHoverProgress = clamp01(titleHoverProgress + (titleTarget - titleHoverProgress) * smoothFactor);

        if (mainSubScreen == MainSubScreen.MENU_BUTTONS) {
            menuRevealProgress = Math.min(1.0, menuRevealProgress + dt * 3.6);
            Rectangle2D[] boxes = {btnMainMap1, btnMainMap2, btnMainOptions, btnMainExit};
            for (int i = 0; i < boxes.length; i++) {
                boolean locked = (i == 1 && !map2Unlocked);
                double target = (!locked && boxes[i].contains(mouseX, mouseY)) ? 1.0 : 0.0;
                woodBtnHover[i] = clamp01(woodBtnHover[i] + (target - woodBtnHover[i]) * smoothFactor);
            }
        } else if (mainSubScreen == MainSubScreen.OPTIONS) {
            optionsRevealProgress = Math.min(1.0, optionsRevealProgress + dt * 4.0);
            double backTarget = btnOptionsBack.contains(mouseX, mouseY) ? 1.0 : 0.0;
            optBackHover = clamp01(optBackHover + (backTarget - optBackHover) * smoothFactor);
        }
    }

    /**
     * Vẽ màn hình Menu tương ứng với GameState hiện tại.
     */
    public void render(GraphicsContext gc, GameState state, int currentLevelId, int currentPhase,
                       boolean victory, boolean map2Unlocked, double mouseX, double mouseY) {
        if (state == GameState.MENU) {
            renderMainUI(gc, map2Unlocked, mouseX, mouseY);
        } else if (state == GameState.PAUSED) {
            renderPauseMenu(gc, map2Unlocked, mouseX, mouseY);
        } else if (state == GameState.GAME_OVER) {
            renderGameOverMenu(gc, currentLevelId, currentPhase, victory, mouseX, mouseY);
        }
    }

    private void renderMainUI(GraphicsContext gc, boolean map2Unlocked, double mouseX, double mouseY) {
        drawSunburstBackground(gc);

        switch (mainSubScreen) {
            case TITLE -> renderTitleSubScreen(gc);
            case MENU_BUTTONS -> renderMenuButtonsSubScreen(gc, map2Unlocked, mouseX, mouseY);
            case OPTIONS -> renderOptionsSubScreen(gc);
        }
    }

    private void renderTitleSubScreen(GraphicsContext gc) {
        double eased = easeOutCubic(titleHoverProgress);
        double scale = 1.0 + 0.12 * eased;
        double floatY = Math.sin(animTime * 2.2) * 5.0 * (1.0 - 0.5 * eased);

        double baseW = 860.0;
        Image titleImg = AssetManager.getImage(Constants.IMG_MENU_TITLE);
        double aspect = (titleImg != null && titleImg.getWidth() > 0)
                ? (titleImg.getHeight() / titleImg.getWidth())
                : (383.0 / 1040.0);
        double baseH = baseW * aspect;
        double centerX = Constants.SCREEN_WIDTH / 2.0;
        double centerY = 340.0 + floatY;
        double drawW = baseW * scale;
        double drawH = baseH * scale;
        double drawX = centerX - drawW / 2.0;
        double drawY = centerY - drawH / 2.0;

        boolean prevSmoothing = gc.isImageSmoothing();
        double prevAlpha = gc.getGlobalAlpha();
        gc.setImageSmoothing(true);

        // Vầng sáng vàng tỏa quanh Tiêu đề khi hover
        Image glowImg = AssetManager.getImage(Constants.IMG_MENU_TITLE_GLOW);
        if (eased > 0.005) {
            double pulse = 0.85 + 0.15 * Math.sin(animTime * 6.5);
            gc.setGlobalAlpha(clamp01(eased * pulse));
            if (glowImg != null) {
                gc.drawImage(glowImg, drawX, drawY, drawW, drawH);
            }
        }

        gc.setGlobalAlpha(1.0);
        if (titleImg != null) {
            gc.drawImage(titleImg, drawX, drawY, drawW, drawH);
        } else {
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 64 * scale));
            gc.setFill(Color.web("#3f1215"));
            gc.fillText("HUSTERS", centerX + 3, centerY - 24);
            gc.setFill(Color.web("#dc2626"));
            gc.fillText("HUSTERS", centerX, centerY - 27);
            gc.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 34 * scale));
            gc.setFill(Color.web("#3f1215"));
            gc.fillText("ĐẠI CHIẾN ĐẠI CƯƠNG", centerX + 2, centerY + 34);
            gc.setFill(Color.web("#ef4444"));
            gc.fillText("ĐẠI CHIẾN ĐẠI CƯƠNG", centerX, centerY + 32);
        }

        // Các đốm sao vàng lấp lánh quanh Tiêu đề khi hover
        if (eased > 0.02) {
            renderTitleSparkles(gc, centerX, centerY, drawW * 0.88, drawH * 0.72, eased);
        }

        gc.setGlobalAlpha(prevAlpha);
        gc.setImageSmoothing(prevSmoothing);

        // Gợi ý nhẹ phía dưới Tiêu đề
        double promptAlpha = (0.58 + 0.35 * Math.sin(animTime * 3.0)) * (1.0 - 0.15 * eased);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(AssetManager.getGameFont(16));
        gc.setFill(Color.rgb(15, 23, 42, clamp01(promptAlpha * 0.45)));
        gc.fillText("NHẤN VÀO TIÊU ĐỀ ĐỂ BẮT ĐẦU", centerX + 1.5, 566.5);
        gc.setFill(Color.rgb(255, 255, 255, clamp01(promptAlpha + 0.1)));
        gc.fillText("NHẤN VÀO TIÊU ĐỀ ĐỂ BẮT ĐẦU", centerX, 565.0);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void renderTitleSparkles(GraphicsContext gc, double cx, double cy, double spanW, double spanH, double eased) {
        for (double[] sp : TITLE_SPARKLES) {
            double twinkle = 0.5 + 0.5 * Math.sin(animTime * 5.2 + sp[2] * 2.1);
            double alpha = clamp01(eased * (0.35 + 0.65 * twinkle));
            double driftY = Math.sin(animTime * 2.4 + sp[2]) * 4.0;
            double sx = cx + sp[0] * spanW;
            double sy = cy + sp[1] * spanH + driftY;
            double r = (4.0 + 5.0 * twinkle) * (0.75 + 0.25 * eased);

            gc.setFill(Color.rgb(254, 249, 195, alpha));
            // Hình thoi 4 cánh kiểu pixel star
            double[] xs = {sx, sx + r * 0.28, sx + r, sx + r * 0.28, sx, sx - r * 0.28, sx - r, sx - r * 0.28};
            double[] ys = {sy - r, sy - r * 0.28, sy, sy + r * 0.28, sy + r, sy + r * 0.28, sy, sy - r * 0.28};
            gc.fillPolygon(xs, ys, 8);
        }
    }

    private void renderMenuButtonsSubScreen(GraphicsContext gc, boolean map2Unlocked, double mouseX, double mouseY) {
        drawBackChipButton(gc, btnBackToTitle, "< TIÊU ĐỀ", mouseX, mouseY);

        Rectangle2D[] boxes = {btnMainMap1, btnMainMap2, btnMainOptions, btnMainExit};
        String[] labels = {"MAP 1", "MAP 2", "CÀI ĐẶT", "THOÁT"};
        boolean[] lockedFlags = {false, !map2Unlocked, false, false};

        double prevAlpha = gc.getGlobalAlpha();
        for (int i = 0; i < boxes.length; i++) {
            double localT = clamp01((menuRevealProgress - i * 0.08) / 0.65);
            double eased = easeOutCubic(localT);
            double offsetY = (1.0 - eased) * 26.0;
            gc.setGlobalAlpha(eased);

            Rectangle2D animBox = new Rectangle2D(
                    boxes[i].getMinX(),
                    boxes[i].getMinY() + offsetY,
                    boxes[i].getWidth(),
                    boxes[i].getHeight());
            drawWoodButton(gc, animBox, labels[i], lockedFlags[i], woodBtnHover[i]);
        }
        gc.setGlobalAlpha(prevAlpha);

        if (!map2Unlocked) {
            double hintAlpha = easeOutCubic(menuRevealProgress);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(AssetManager.getGameFont(14));
            gc.setFill(Color.rgb(15, 23, 42, 0.45 * hintAlpha));
            gc.fillText("Hoàn thành Map 1 để mở khóa Map 2", Constants.SCREEN_WIDTH / 2.0 + 1.5, 573.5);
            gc.setFill(Color.rgb(255, 255, 255, 0.92 * hintAlpha));
            gc.fillText("Hoàn thành Map 1 để mở khóa Map 2", Constants.SCREEN_WIDTH / 2.0, 572.0);
            gc.setTextAlign(TextAlignment.LEFT);
        }
    }

    private void renderOptionsSubScreen(GraphicsContext gc) {
        double eased = easeOutCubic(optionsRevealProgress);
        double scale = 0.94 + 0.06 * eased;
        double panelW = 580.0 * scale;
        double panelH = 320.0 * scale;
        double panelX = Constants.SCREEN_WIDTH / 2.0 - panelW / 2.0;
        double panelY = 368.0 - panelH / 2.0;

        double prevAlpha = gc.getGlobalAlpha();
        gc.setGlobalAlpha(eased);

        // Khung gỗ cổ điển đồng bộ với bộ nút gỗ
        gc.setFill(Color.rgb(15, 23, 42, 0.32));
        gc.fillRoundRect(panelX + 6, panelY + 8, panelW, panelH, 14, 14);
        gc.setFill(Color.web("#e9c99b"));
        gc.fillRoundRect(panelX, panelY, panelW, panelH, 14, 14);
        gc.setStroke(Color.web("#29160a"));
        gc.setLineWidth(4);
        gc.strokeRoundRect(panelX, panelY, panelW, panelH, 14, 14);
        gc.setStroke(Color.web("#f7dfb8"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(panelX + 5, panelY + 5, panelW - 10, panelH - 10, 10, 10);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(AssetManager.getGameFont(30));
        gc.setFill(Color.web("#29160a"));
        gc.fillText("CÀI ĐẶT", Constants.SCREEN_WIDTH / 2.0, panelY + 56);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#3f2614"));
        gc.setFont(AssetManager.getGameFont(14));
        gc.fillText("Di chuyển: [A / D] hoặc [Left / Right]  •  Nhảy x2: [W / Up]", Constants.SCREEN_WIDTH / 2.0, panelY + 128);
        gc.fillText("Ngồi / Tụt bục: [S / Down]  •  Bắn: [X]  •  Parry: [SPACE]  •  Dash: [SHIFT]",
                Constants.SCREEN_WIDTH / 2.0, panelY + 160);

        drawWoodButton(gc, btnOptionsBack, "BACK", false, optBackHover);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setGlobalAlpha(prevAlpha);
    }

    private void renderPauseMenu(GraphicsContext gc, boolean map2Unlocked, double mouseX, double mouseY) {
        drawSunburstBackground(gc);

        if (pauseOptionsOpen) {
            renderOptionsSubScreen(gc);
            return;
        }

        drawBackChipButton(gc, btnBackToTitle, "< QUAY LẠI", mouseX, mouseY);

        Rectangle2D[] boxes = {btnMainMap1, btnMainMap2, btnMainOptions, btnMainExit};
        String[] labels = {"MAP 1", "MAP 2", "CÀI ĐẶT", "THOÁT"};
        boolean[] lockedFlags = {false, !map2Unlocked, false, false};

        double prevAlpha = gc.getGlobalAlpha();
        for (int i = 0; i < boxes.length; i++) {
            double localT = clamp01((menuRevealProgress - i * 0.08) / 0.65);
            double eased = easeOutCubic(localT);
            double offsetY = (1.0 - eased) * 26.0;
            gc.setGlobalAlpha(eased);

            Rectangle2D animBox = new Rectangle2D(
                    boxes[i].getMinX(),
                    boxes[i].getMinY() + offsetY,
                    boxes[i].getWidth(),
                    boxes[i].getHeight());
            drawWoodButton(gc, animBox, labels[i], lockedFlags[i], woodBtnHover[i]);
        }
        gc.setGlobalAlpha(prevAlpha);

        if (!map2Unlocked) {
            double hintAlpha = easeOutCubic(menuRevealProgress);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(AssetManager.getGameFont(14));
            gc.setFill(Color.rgb(15, 23, 42, 0.45 * hintAlpha));
            gc.fillText("Hoàn thành Map 1 để mở khóa Map 2", Constants.SCREEN_WIDTH / 2.0 + 1.5, 573.5);
            gc.setFill(Color.rgb(255, 255, 255, 0.92 * hintAlpha));
            gc.fillText("Hoàn thành Map 1 để mở khóa Map 2", Constants.SCREEN_WIDTH / 2.0, 572.0);
            gc.setTextAlign(TextAlignment.LEFT);
        }
    }

    private void renderGameOverMenu(GraphicsContext gc, int currentLevelId, int currentPhase, boolean victory,
                                    double mouseX, double mouseY) {
        if (victory) {
            renderVictoryMenu(gc, currentLevelId);
            return;
        }
        renderDefeatMenu(gc, currentLevelId, currentPhase);
    }

    private void renderDefeatMenu(GraphicsContext gc, int currentLevelId, int currentPhase) {
        drawSunburstBackground(gc);

        double centerX = Constants.SCREEN_WIDTH / 2.0;
        gc.setTextAlign(TextAlignment.CENTER);

        // Tiêu đề THẤT BẠI! nổi bật với viền đậm đồng bộ theme gỗ
        gc.setFont(AssetManager.getGameFont(54));
        gc.setFill(Color.web("#1b0f08"));
        gc.fillText("THẤT BẠI!", centerX + 3, 188);
        gc.setStroke(Color.web("#1b0f08"));
        gc.setLineWidth(5);
        gc.strokeText("THẤT BẠI!", centerX, 185);
        gc.setFill(Color.web("#ef4444"));
        gc.fillText("THẤT BẠI!", centerX, 185);

        gc.setFont(AssetManager.getGameFont(24));
        gc.setFill(Color.rgb(255, 255, 255, 0.7));
        gc.fillText("Bạn có muốn chơi lại không?", centerX + 1.5, 246.5);
        gc.setFill(Color.web("#29160a"));
        gc.fillText("Bạn có muốn chơi lại không?", centerX, 245);

        String sub = (currentLevelId == 1)
                ? "Map 1 - Giải Tích (Phase " + currentPhase + ")"
                : "Map 2 - Đại Số";
        gc.setFont(AssetManager.getGameFont(16));
        gc.setFill(Color.web("#475569"));
        gc.fillText(sub, centerX, 282);

        drawWoodButton(gc, btnDefeatRetry, "CHƠI LẠI", false, defeatRetryHover);
        drawWoodButton(gc, btnDefeatMainMenu, "MAIN MENU", false, defeatMenuHover);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void renderVictoryMenu(GraphicsContext gc, int currentLevelId) {
        double prevAlpha = gc.getGlobalAlpha();
        boolean prevSmoothing = gc.isImageSmoothing();

        Image bg = AssetManager.getImage(Constants.IMG_VICTORY_BG);
        if (bg != null) {
            gc.setImageSmoothing(true);
            gc.drawImage(bg, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        } else {
            gc.setFill(Color.web("#160d2c"));
            gc.fillRect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(Color.web("#f97316"));
            gc.setFont(AssetManager.getGameFont(44));
            gc.fillText("CHIẾN THẮNG!", Constants.SCREEN_WIDTH / 2.0, 360);
        }

        // Hiệu ứng +100 DRL bật nảy & nhấp nhô mượt mà
        double popT = clamp01(victoryAnimTime / 0.45);
        double popScale = easeOutCubic(popT) * (1.0 + 0.14 * Math.sin(popT * Math.PI));
        double bounceY = -Math.abs(Math.sin(victoryAnimTime * 3.8)) * 14.0;
        double pulseScale = 1.0 + 0.055 * Math.sin(victoryAnimTime * 4.6);
        double tiltDeg = Math.sin(victoryAnimTime * 2.6) * 2.2;
        double totalScale = Math.max(0.1, popScale * pulseScale);

        double centerX = Constants.SCREEN_WIDTH / 2.0;
        double centerY = 222.0 + bounceY;

        Image drlImg = AssetManager.getImage(Constants.IMG_VICTORY_100DRL);
        double baseW = 620.0;
        double aspect = (drlImg != null && drlImg.getWidth() > 0)
                ? (drlImg.getHeight() / drlImg.getWidth())
                : (147.0 / 672.0);
        double baseH = baseW * aspect;

        gc.save();
        gc.translate(centerX, centerY);
        gc.rotate(tiltDeg);
        gc.setGlobalAlpha(easeOutCubic(popT));
        gc.setImageSmoothing(true);
        if (drlImg != null) {
            double w = baseW * totalScale;
            double h = baseH * totalScale;
            gc.drawImage(drlImg, -w / 2.0, -h / 2.0, w, h);
        } else {
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(AssetManager.getGameFont(74 * totalScale));
            gc.setFill(Color.web("#facc15"));
            gc.fillText("+100 DRL", 0, 24);
        }
        gc.restore();

        // Đốm sao vàng & xanh lấp lánh quanh +100 DRL
        if (popT > 0.15) {
            renderVictorySparkles(gc, centerX, centerY, baseW * totalScale * 0.92, baseH * totalScale * 1.1, popT);
        }

        gc.setGlobalAlpha(1.0);
        gc.setImageSmoothing(prevSmoothing);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(AssetManager.getGameFont(18));
        String statusText = (currentLevelId == 1)
                ? "Bạn đã hạ Boss Giải Tích • Map 2: Đại Số đã được mở khóa!"
                : "Bạn đã hạ Boss Đại Số và chinh phục toàn bộ màn chơi!";
        gc.setFill(Color.rgb(0, 0, 0, 0.55));
        gc.fillText(statusText, centerX + 1.5, 563.5);
        gc.setFill(Color.web("#fef08a"));
        gc.fillText(statusText, centerX, 562.0);

        drawWoodButton(gc, btnVictoryContinue, "TIẾP TỤC", false, victoryContinueHover);

        gc.setGlobalAlpha(prevAlpha);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void renderVictorySparkles(GraphicsContext gc, double cx, double cy,
                                       double spanW, double spanH, double revealAlpha) {
        for (double[] sp : VICTORY_SPARKLES) {
            double twinkle = 0.5 + 0.5 * Math.sin(victoryAnimTime * 5.6 + sp[2] * 2.0);
            double alpha = clamp01(revealAlpha * (0.35 + 0.65 * twinkle));
            double driftY = Math.sin(victoryAnimTime * 2.8 + sp[2]) * 6.0;
            double sx = cx + sp[0] * spanW;
            double sy = cy + sp[1] * spanH + driftY;
            double r = (5.0 + 6.0 * twinkle);

            gc.setFill(sp[3] > 0.5
                    ? Color.rgb(254, 240, 138, alpha)
                    : Color.rgb(56, 189, 248, alpha));
            double[] xs = {sx, sx + r * 0.28, sx + r, sx + r * 0.28, sx, sx - r * 0.28, sx - r, sx - r * 0.28};
            double[] ys = {sy - r, sy - r * 0.28, sy, sy + r * 0.28, sy + r, sy + r * 0.28, sy, sy - r * 0.28};
            gc.fillPolygon(xs, ys, 8);
        }
    }

    /**
     * Kiểm tra tọa độ click chuột rơi vào nút nào để GameLoop xử lý chuyển trạng thái.
     */
    public Action handleClick(GameState state, boolean victory, int currentLevelId, int currentPhase,
                              boolean map2Unlocked, double mx, double my) {
        if (state == GameState.MENU) {
            if (mainSubScreen == MainSubScreen.TITLE) {
                if (titleHitBox.contains(mx, my)) {
                    showMenuButtons();
                }
                return Action.NONE;
            } else if (mainSubScreen == MainSubScreen.MENU_BUTTONS) {
                if (btnBackToTitle.contains(mx, my)) {
                    mainSubScreen = MainSubScreen.TITLE;
                    titleHoverProgress = 0.0;
                    return Action.NONE;
                }
                if (btnMainMap1.contains(mx, my)) {
                    selectedMap = 1;
                    return Action.SELECT_MAP_1;
                }
                if (btnMainMap2.contains(mx, my)) {
                    if (map2Unlocked) {
                        selectedMap = 2;
                        return Action.SELECT_MAP_2;
                    }
                    return Action.NONE;
                }
                if (btnMainOptions.contains(mx, my)) {
                    mainSubScreen = MainSubScreen.OPTIONS;
                    optionsRevealProgress = 0.0;
                    optBackHover = 0.0;
                    return Action.NONE;
                }
                if (btnMainExit.contains(mx, my)) {
                    return Action.EXIT;
                }
            } else if (mainSubScreen == MainSubScreen.OPTIONS) {
                if (btnOptionsBack.contains(mx, my)) {
                    showMenuButtons();
                    return Action.NONE;
                }
            }
        } else if (state == GameState.PAUSED) {
            if (pauseOptionsOpen) {
                if (btnOptionsBack.contains(mx, my)) {
                    pauseOptionsOpen = false;
                    return Action.NONE;
                }
                return Action.NONE;
            }
            if (btnBackToTitle.contains(mx, my)) return Action.RESUME;
            if (btnMainMap1.contains(mx, my)) {
                selectedMap = 1;
                return Action.SELECT_MAP_1;
            }
            if (btnMainMap2.contains(mx, my)) {
                if (map2Unlocked) {
                    selectedMap = 2;
                    return Action.SELECT_MAP_2;
                }
                return Action.NONE;
            }
            if (btnMainOptions.contains(mx, my)) {
                pauseOptionsOpen = true;
                optionsRevealProgress = 0.0;
                optBackHover = 0.0;
                return Action.NONE;
            }
            if (btnMainExit.contains(mx, my)) return Action.EXIT;
        } else if (state == GameState.GAME_OVER) {
            if (victory) {
                return btnVictoryContinue.contains(mx, my) ? Action.MAIN_MENU : Action.NONE;
            }
            if (btnDefeatRetry.contains(mx, my)) {
                return Action.RETRY;
            }
            if (btnDefeatMainMenu.contains(mx, my)) return Action.MAIN_MENU;
        }
        return Action.NONE;
    }

    /**
     * Hỗ trợ phím ESC khi đang ở Giao diện Chính để luôn đưa về màn hình 4 nút (MAP 1 / MAP 2 / OPTIONS / EXIT).
     */
    public boolean handleEscapeInMenu() {
        if (mainSubScreen == MainSubScreen.TITLE || mainSubScreen == MainSubScreen.OPTIONS) {
            showMenuButtons();
            return true;
        }
        return true;
    }

    /**
     * Hỗ trợ phím ESC khi đang tạm dừng: đóng bảng Options (nếu đang mở) hoặc báo về để tiếp tục chơi.
     */
    public boolean handleEscapeInPause() {
        if (pauseOptionsOpen) {
            pauseOptionsOpen = false;
            return true;
        }
        return false;
    }

    /**
     * Mở Menu tạm dừng với giao diện 4 nút gỗ đồng bộ.
     */
    public void openPauseMenu() {
        pauseOptionsOpen = false;
        menuRevealProgress = 0.0;
        for (int i = 0; i < woodBtnHover.length; i++) {
            woodBtnHover[i] = 0.0;
        }
    }

    /**
     * Chuyển Giao diện Chính sang trạng thái hiển thị 4 nút gỗ với hiệu ứng trượt lên.
     */
    public void showMenuButtons() {
        mainSubScreen = MainSubScreen.MENU_BUTTONS;
        menuRevealProgress = 0.0;
        for (int i = 0; i < woodBtnHover.length; i++) {
            woodBtnHover[i] = 0.0;
        }
    }

    /**
     * Đưa Giao diện Chính trở lại màn hình Tiêu đề đầu tiên (HUSTERS ĐẠI CHIẾN ĐẠI CƯƠNG).
     */
    public void showTitleScreen() {
        mainSubScreen = MainSubScreen.TITLE;
        titleHoverProgress = 0.0;
        menuRevealProgress = 0.0;
        for (int i = 0; i < woodBtnHover.length; i++) {
            woodBtnHover[i] = 0.0;
        }
    }

    /**
     * Đặt lại bộ đếm chuyển động cho màn hình Chiến thắng (+100 DRL).
     */
    public void resetVictoryAnimation() {
        victoryAnimTime = 0.0;
        victoryContinueHover = 0.0;
    }

    private void drawSunburstBackground(GraphicsContext gc) {
        Image bg = AssetManager.getImage(Constants.IMG_MENU_BG);
        if (bg != null) {
            boolean prevSmoothing = gc.isImageSmoothing();
            gc.setImageSmoothing(true);
            gc.drawImage(bg, 0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
            gc.setImageSmoothing(prevSmoothing);
        } else {
            RadialGradient grad = new RadialGradient(
                    0, 0, 0.5, 0.5, 0.85, true, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#93dcff")),
                    new Stop(1.0, Color.web("#67b8ff")));
            gc.setFill(grad);
            gc.fillRect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        }
    }

    private void drawWoodButton(GraphicsContext gc, Rectangle2D box, String label,
                                boolean locked, double hoverProgress) {
        double easedHover = locked ? 0.0 : easeOutCubic(hoverProgress);
        double scale = 1.0 + 0.06 * easedHover;
        double w = box.getWidth() * scale;
        double h = box.getHeight() * scale;
        double x = box.getMinX() + (box.getWidth() - w) / 2.0;
        double y = box.getMinY() + (box.getHeight() - h) / 2.0;

        // Bóng đổ nhẹ bên dưới tấm gỗ
        gc.setFill(Color.rgb(15, 23, 42, locked ? 0.25 : (0.28 + 0.12 * easedHover)));
        gc.fillRoundRect(x + 4, y + 6, w, h, 8, 8);

        String spritePath = locked
                ? Constants.IMG_MENU_WOOD_BTN_LOCKED
                : (easedHover > 0.35 ? Constants.IMG_MENU_WOOD_BTN_HOVER : Constants.IMG_MENU_WOOD_BTN);
        Image plank = AssetManager.getImage(spritePath);

        if (plank != null) {
            boolean prevSmoothing = gc.isImageSmoothing();
            gc.setImageSmoothing(false);
            gc.drawImage(plank, x, y, w, h);
            gc.setImageSmoothing(prevSmoothing);
        } else {
            gc.setFill(locked ? Color.web("#44372f") : (easedHover > 0.35 ? Color.web("#e5b176") : Color.web("#d2965c")));
            gc.fillRoundRect(x, y, w, h, 6, 6);
            gc.setStroke(Color.web("#1b1008"));
            gc.setLineWidth(3);
            gc.strokeRoundRect(x, y, w, h, 6, 6);
        }

        double centerX = x + w / 2.0;
        double centerY = y + h / 2.0;
        int fontSize = (int) Math.round(25 * scale);
        gc.setFont(AssetManager.getGameFont(fontSize));

        if (locked) {
            // Vẽ ổ khóa pixel nhỏ bên trái chữ MAP 2
            drawPixelPadlock(gc, centerX - 66, centerY - 2);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(Color.web("#1a1412"));
            gc.fillText(label, centerX + 12 + 1.5, centerY + fontSize * 0.34 + 1.5);
            gc.setFill(Color.web("#8c7c72"));
            gc.fillText(label, centerX + 12, centerY + fontSize * 0.34);
        } else {
            gc.setTextAlign(TextAlignment.CENTER);
            // Viền chữ đậm phong cách pixel gỗ như ảnh 4
            gc.setFill(Color.web("#1b0f08"));
            gc.fillText(label, centerX + 2.0, centerY + fontSize * 0.34 + 2.0);
            gc.setStroke(Color.web("#1b0f08"));
            gc.setLineWidth(3.2);
            gc.strokeText(label, centerX, centerY + fontSize * 0.34);
            gc.setFill(easedHover > 0.35 ? Color.web("#fffbeb") : Color.web("#fde8b4"));
            gc.fillText(label, centerX, centerY + fontSize * 0.34);
        }
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void drawPixelPadlock(GraphicsContext gc, double cx, double cy) {
        // Quai khóa (màu xám tối)
        gc.setStroke(Color.web("#9ca3af"));
        gc.setLineWidth(3);
        gc.strokeArc(cx - 7, cy - 12, 14, 14, 0, 180, javafx.scene.shape.ArcType.OPEN);
        // Thân khóa
        gc.setFill(Color.web("#6b7280"));
        gc.fillRect(cx - 9, cy - 4, 18, 15);
        gc.setStroke(Color.web("#1b1008"));
        gc.setLineWidth(2);
        gc.strokeRect(cx - 9, cy - 4, 18, 15);
        // Lỗ khóa
        gc.setFill(Color.web("#1b1008"));
        gc.fillRect(cx - 2, cy + 1, 4, 6);
    }

    private void drawBackChipButton(GraphicsContext gc, Rectangle2D box, String label, double mouseX, double mouseY) {
        boolean hovered = box.contains(mouseX, mouseY);
        gc.setFill(hovered ? Color.web("#fef3c7") : Color.rgb(30, 41, 59, 0.78));
        gc.fillRoundRect(box.getMinX(), box.getMinY(), box.getWidth(), box.getHeight(), 8, 8);
        gc.setStroke(Color.web("#29160a"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(box.getMinX(), box.getMinY(), box.getWidth(), box.getHeight(), 8, 8);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(hovered ? Color.web("#29160a") : Color.WHITE);
        gc.setFont(AssetManager.getGameFont(14));
        gc.fillText(label, box.getMinX() + box.getWidth() / 2.0, box.getMinY() + box.getHeight() / 2.0 + 5);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static double easeOutCubic(double t) {
        double inv = 1.0 - clamp01(t);
        return 1.0 - inv * inv * inv;
    }

    public MainSubScreen getMainSubScreen() { return mainSubScreen; }
    public double getTitleHoverProgress() { return titleHoverProgress; }
    public int getSelectedMap() { return selectedMap; }
}
