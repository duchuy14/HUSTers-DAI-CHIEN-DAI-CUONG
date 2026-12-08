# Toàn bộ đoạn chat

## User

```text
Hãy giúp tôi tạo các thư mục như sau, lưu ý chỉ tạo chứ không viết thêm hay chỉnh sửa gì khác
my-javafx-game/
├── README.md                        # [BẮT BUỘC] Hướng dẫn cài đặt, chạy game & giới thiệu tổng quan
├── DESIGN.md                        # [QUAN TRỌNG] Luật chơi, thông số game & quy chuẩn kích thước ảnh/âm thanh
├── CONTRIBUTING.md                  # [QUAN TRỌNG] Quy tắc chia nhánh Git, đặt tên biến/class cho cả nhóm
├── .gitignore                       # Bỏ qua thư mục build (target/), file cấu hình IDE (.idea/, .vscode/)
├── pom.xml                          # Khai báo Java 21, JavaFX (controls, media) và JUnit 5 (để test)
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/yourname/game/
    │   │       ├── Launcher.java
    │   │       ├── MainApp.java
    │   │       ├── core/
    │   │       │   ├── GameLoop.java
    │   │       │   ├── GameState.java
    │   │       │   └── Constants.java
    │   │       ├── entities/
    │   │       │   ├── Entity.java
    │   │       │   ├── Player.java
    │   │       │   ├── Enemy.java
    │   │       │   └── Bullet.java
    │   │       ├── ui/
    │   │       │   ├── MenuView.java
    │   │       │   └── HudOverlay.java
    │   │       └── utils/
    │   │           ├── AssetManager.java
    │   │           └── Collision.java
    │   └── resources/
    │       ├── images/
    │       ├── sounds/
    │       ├── fonts/
    │       └── maps/
    │
    └── test/                        # Thư mục kiểm thử tự động (chạy bằng lệnh `mvn test`)
        ├── java/
        │   └── com/yourname/game/   # Cấu trúc package phản chiếu y hệt src/main/java
        │       ├── core/
        │       │   └── GameStateTest.java     # Test chuyển trạng thái (Menu -> Playing -> GameOver)
        │       ├── entities/
        │       │   ├── PlayerTest.java        # Test di chuyển, giới hạn biên màn hình, trừ máu
        │       │   └── CombatLogicTest.java   # Test sát thương đạn bắn trúng quái
        │       └── utils/
        │           └── CollisionTest.java     # Test thuật toán va chạm AABB / Hitbox
        └── resources/
            └── test-map.txt         # File map giả lập nhỏ gọn dùng riêng cho việc chạy test

Mỗi đầu file hãy viết thêm đoạn miêu tả công dụng của file, lưu ý, dependencies
Còn folder hãy thêm 1 file .md mô tả
Hãy viết thêm 1 file md chứa toàn bộ đoạn chat (không được tự ý chỉnh sửa)
```
