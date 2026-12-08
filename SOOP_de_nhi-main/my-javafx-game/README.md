<!--
Công dụng: [BẮT BUỘC] Hướng dẫn cài đặt, chạy game & giới thiệu tổng quan.
Lưu ý: Sơ đồ cây thư mục chi tiết đã được tách ra file `FILE_HIERARCHY.md`.
Dependencies: JDK 21, Maven 3.9+ (hoặc IDE hỗ trợ Maven), JavaFX 21.
-->
# Đại Chiến Đại Cương — JavaFX 21 Game Framework

Bộ khung game hành động đối kháng Boss 2D viết bằng **Java 21 + JavaFX 21** theo kiến trúc **1 Canvas + `AnimationTimer`** gọn nhẹ, bám sát sơ đồ UML và dễ đọc/tinh chỉnh.

## Tính năng chính
- **Main Menu:** 2 lựa chọn **CHƠI** và **THOÁT**.
- **2 Map (2 Level with 3 phases):** Mỗi map có bệ nhảy đặt ngẫu nhiên (hitbox 4 phía) và 1 Boss riêng ở phía bên trái/phải màn hình di chuyển lên-xuống, trái-phải:
  - Map 1: `Boss Giải Tích` (`BossGiaiTich`)
  - Map 2: `Boss Đại Số Đại Cương` (`BossDaiSo`)
- **Điều khiển:**
  - `A / D` hoặc `← / →`: Di chuyển trái / phải
  - `W` hoặc `↑`: Nhảy / **Double Jump** (nhấn tối đa 2 lần)
  - `S` hoặc `↓`: Ngồi (chỉ thu nhỏ chiều cao, không tụt qua bệ đỡ)
  - `Space`: **Parry** (bật khiên đỡ hoàn toàn đạn/đòn của Boss)
  - `Shift`: Dash nhanh
  - `X`: Bắn đạn/chiêu theo hướng di chuyển (nhấn hoặc giữ, theo `PLAYER_FIRE_RATE`)
  - `ESC` hoặc nút **`MENU [ESC]`**: Mở Menu tạm dừng (Quay trở lại, Chọn Map 1/2/3, Main Menu, Thoát game); ở Main Menu nhấn `ESC` để thoát nhanh.
- **Màn hình:** Hỗ trợ kéo resize giữ tỷ lệ **16:9** (`800x450` đến `1920x1080`, chuẩn logic `1280x720`).

## Cách chạy
```bash
# Chạy game
mvn clean javafx:run
