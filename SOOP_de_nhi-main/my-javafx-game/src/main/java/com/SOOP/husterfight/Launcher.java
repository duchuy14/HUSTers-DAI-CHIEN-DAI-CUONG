/*
 * Công dụng: Điểm khởi chạy phụ (entry point) gọi MainApp.main(args) để tránh lỗi JavaFX runtime
 *            khi chạy trực tiếp từ IDE hoặc đóng gói file JAR.
 * Lưu ý: Không kế thừa javafx.application.Application trong class này.
 * Dependencies: com.SOOP.husterfight.MainApp.
 */
package com.SOOP.husterfight;

public class Launcher {

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
