/*
 * Công dụng: Tải, lưu đệm (cache) và cung cấp hình ảnh, font chữ từ thư mục resources.
 * Lưu ý: Nên tải trước tài nguyên để tránh giật lag trong quá trình chơi; hỗ trợ tạo ảnh phủ đỏ khi dính sát thương.
 * Dependencies: javafx.scene.image.Image, javafx.scene.image.PixelReader/PixelWriter/WritableImage, javafx.scene.text.Font.
 */
package com.SOOP.husterfight.utils;

import com.SOOP.husterfight.core.Constants;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public final class AssetManager {

    private static final Map<String, Image> images = new HashMap<>();
    private static final Map<String, Image> redTintedImages = new HashMap<>(); // phủ đỏ
    private static final Map<String, String> loadedFontFamilies = new HashMap<>(); //check done font?
    private static final Map<String, Font> fonts = new HashMap<>();

    private AssetManager() { //ngăn ko cho kế thừa or khởi tạo
    }

    // =========================================================================
    // 1. QUẢN LÝ HÌNH ẢNH (PNG, JPG)
    // =========================================================================

    public static Image getImage(String path) {
        if (images.containsKey(path)) {
            return images.get(path);
        }
        try (InputStream is = AssetManager.class.getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("[AssetManager] Khong tim thay anh: " + path);
                images.put(path, null);
                return null;
            }
            Image img = new Image(is);
            images.put(path, img);
            return img;
        } catch (Exception e) {
            System.err.println("[AssetManager] Loi khi load anh " + path + ": " + e.getMessage());
            images.put(path, null);
            return null;
        }
    }

    /**
     * Trả về phiên bản phủ sắc đỏ toàn thân của ảnh `path` (dùng khi Player mất máu).
     */
    public static Image getRedTintedImage(String path) {
        if (redTintedImages.containsKey(path)) {
            return redTintedImages.get(path);
        } // quá lười đấy
        Image base = getImage(path);
        if (base == null || base.getPixelReader() == null) {
            redTintedImages.put(path, null);
            return null;
        }
        int w = (int) Math.round(base.getWidth());
        int h = (int) Math.round(base.getHeight());
        if (w <= 0 || h <= 0) {
            redTintedImages.put(path, null);
            return null;
        }

        WritableImage tinted = new WritableImage(w, h);
        PixelReader reader = base.getPixelReader();
        PixelWriter writer = tinted.getPixelWriter();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = reader.getColor(x, y);
                if (c.getOpacity() <= 0.01) {
                    writer.setColor(x, y, c);
                } else {
                    double r = Math.min(1.0, c.getRed() * 0.35 + 0.65);
                    double g = c.getGreen() * 0.20;
                    double b = c.getBlue() * 0.20;
                    writer.setColor(x, y, new Color(r, g, b, c.getOpacity()));
                }
            }
        }
        redTintedImages.put(path, tinted);
        return tinted;
    }

    // =========================================================================
    // 2. QUẢN LÝ FONT CHỮ TÙY CHỈNH (TTF)
    // =========================================================================

    /**
     * Trả về font pixel chính của game (`FVF Fernando 08`) đã điều chỉnh kích thước phù hợp.
     */
    public static Font getGameFont(double size) {
        return getFont(Constants.FONT_MAIN, Math.max(10.0, size * 0.80));
    }

    public static Font getFont(String path, double size) {
        String cacheKey = path + "@" + Math.round(size * 2.0);
        if (fonts.containsKey(cacheKey)) {
            return fonts.get(cacheKey);
        }

        String family = loadedFontFamilies.get(path);
        if (family == null && !loadedFontFamilies.containsKey(path)) {
            try (InputStream is = AssetManager.class.getResourceAsStream(path)) {
                if (is == null) {
                    System.err.println("[AssetManager] Khong tim thay font: " + path + " -> Dung font mac dinh.");
                    loadedFontFamilies.put(path, null);
                } else {
                    Font loaded = Font.loadFont(is, size);
                    if (loaded != null) {
                        family = loaded.getFamily();
                        loadedFontFamilies.put(path, family);
                        fonts.put(cacheKey, loaded);
                        return loaded;
                    }
                    loadedFontFamilies.put(path, null);
                }
            } catch (Exception e) {
                loadedFontFamilies.put(path, null);
            }
        }

        Font resolved = (family != null) ? Font.font(family, size) : Font.font("System", size);
        fonts.put(cacheKey, resolved);
        return resolved;
    }

    /**
     * Giải phóng bộ nhớ đệm tài nguyên khi thoát game.
     */
    public static void dispose() {
        images.clear();
        redTintedImages.clear();
        fonts.clear();
    }
}
