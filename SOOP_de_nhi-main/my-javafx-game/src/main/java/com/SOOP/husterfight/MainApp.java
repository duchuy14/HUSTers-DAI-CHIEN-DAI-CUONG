/*
 * Công dụng: Lớp khởi tạo cửa sổ chính JavaFX (Stage, Scene, Canvas), hỗ trợ resize giữ tỷ lệ 16:9
 *            với kích thước min-max và chuyển tiếp input phím/chuột vào GameLoop.
 * Lưu ý: Dùng Canvas duy nhất đặt trong StackPane nền đen để khi resize cửa sổ vẫn giữ chuẩn 16:9 mượt mà.
 * Dependencies: javafx.application.Application, core.Constants, core.GameLoop, utils.AssetManager.
 */
package com.SOOP.husterfight;

import com.SOOP.husterfight.core.Constants;
import com.SOOP.husterfight.core.GameLoop;
import com.SOOP.husterfight.utils.AssetManager;
import javafx.application.Application;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        Canvas canvas = new Canvas(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Nền đen cho phần viền (letterbox) khi cửa sổ không khớp đúng tỷ lệ 16:9
        StackPane root = new StackPane(canvas);
        root.setStyle("-fx-background-color: #000000;");

        Scene scene = new Scene(root, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        // Giữ tỷ lệ hiển thị 16:9 khi người chơi resize cửa sổ
        scene.widthProperty().addListener((obs, oldW, newW) -> updateCanvasScale(canvas, scene));
        scene.heightProperty().addListener((obs, oldH, newH) -> updateCanvasScale(canvas, scene));

        GameLoop gameLoop = new GameLoop(gc);

        // Lắng nghe bàn phím (WASD / Mũi tên / X / Space / Shift / ESC)
        scene.setOnKeyPressed(e -> gameLoop.onKeyPressed(e.getCode()));
        scene.setOnKeyReleased(e -> gameLoop.onKeyReleased(e.getCode()));

        // Lắng nghe chuột và quy đổi tọa độ màn hình về tọa độ logic 1280x720 của Canvas
        scene.setOnMouseMoved(e -> {
            Point2D pt = canvas.sceneToLocal(e.getSceneX(), e.getSceneY());
            gameLoop.onMouseMoved(pt.getX(), pt.getY());
        });
        scene.setOnMouseDragged(e -> {
            Point2D pt = canvas.sceneToLocal(e.getSceneX(), e.getSceneY());
            gameLoop.onMouseMoved(pt.getX(), pt.getY());
        });
        scene.setOnMousePressed(e -> {
            Point2D pt = canvas.sceneToLocal(e.getSceneX(), e.getSceneY());
            gameLoop.onMousePressed(pt.getX(), pt.getY(), e.getButton() == MouseButton.PRIMARY);
        });
        scene.setOnMouseReleased(e -> gameLoop.onMouseReleased(e.getButton() == MouseButton.PRIMARY));

        // Cấu hình cửa sổ có thể resize, đặt min - max theo tỷ lệ 16:9
        primaryStage.setTitle(Constants.GAME_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(Constants.MIN_SCREEN_WIDTH);
        primaryStage.setMinHeight(Constants.MIN_SCREEN_HEIGHT);
        primaryStage.setMaxWidth(Constants.MAX_SCREEN_WIDTH);
        primaryStage.setMaxHeight(Constants.MAX_SCREEN_HEIGHT);
        primaryStage.setOnCloseRequest(e -> AssetManager.dispose());

        primaryStage.show();
        updateCanvasScale(canvas, scene);
        gameLoop.start();
    }

    /**
     * Phóng to / thu nhỏ Canvas đồng đều theo cạnh nhỏ hơn để luôn giữ đúng tỷ lệ 16:9.
     */
    private void updateCanvasScale(Canvas canvas, Scene scene) {
        double scaleX = scene.getWidth() / Constants.SCREEN_WIDTH;
        double scaleY = scene.getHeight() / Constants.SCREEN_HEIGHT;
        double scale = Math.min(scaleX, scaleY);
        canvas.setScaleX(scale);
        canvas.setScaleY(scale);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
