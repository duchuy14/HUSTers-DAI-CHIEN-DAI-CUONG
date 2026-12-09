<!--
Công dụng: Lưu sơ đồ cây thư mục (File Hierarchy) đầy đủ của dự án `my-javafx-game` và vai trò từng file.
Lưu ý: Cập nhật file này mỗi khi thêm hoặc đổi tên file/package trong dự án.
Dependencies: Không có (tài liệu Markdown).
-->
# File Hierarchy — `my-javafx-game`

```text
my-javafx-game/
├── README.md                                  # Hướng dẫn cài đặt, chạy game & tổng quan dự án
├── DESIGN.md                                  # Luật chơi, thông số game, điều khiển & quy chuẩn asset
├── CONTRIBUTING.md                            # Quy tắc Git, đặt tên biến/class cho cả nhóm
├── GUIDE.md                                   # Hướng dẫn thêm assets, sửa thuộc tính/phương thức/tính chất đối tượng
├── FILE_HIERARCHY.md                          # File riêng chứa sơ đồ cây thư mục dự án
├── .gitignore                                 # Bỏ qua target/, .idea/, .vscode/
├── pom.xml                                    # Cấu hình Maven: Java 21, JavaFX 21 (controls, media), JUnit 5
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/SOOP/husterfight/
    │   │       ├── Launcher.java              # Entry point phụ gọi MainApp.main(args)
    │   │       ├── MainApp.java               # Khởi tạo Stage/Scene/Canvas, resize 16:9 (min-max), bắt phím/chuột
    │   │       ├── core/
    │   │       │   ├── Constants.java         # Toàn bộ hằng số (màn hình 16:9, vật lý, Player, Boss, Đạn, Asset)
    │   │       │   ├── GameState.java         # Enum trạng thái: MENU, PLAYING, PAUSED, GAME_OVER
    │   │       │   ├── GameLoop.java          # AnimationTimer (SpaceFX-style): update + render + xử lý input
    │   │       │   └── Level.java             # Quản lý 3 Map, Boss bên trái, bệ nhảy random có hitbox 4 phía
    │   │       ├── entities/
    │   │       │   ├── Entity.java            # Lớp cha trừu tượng (khớp UML GameObject & Character)
    │   │       │   ├── PlayerProfile.java     # Hồ sơ người chơi (khớp UML PlayerProfile)
    │   │       │   ├── Player.java            # Nhân vật: WASD/Mũi tên, Double Jump, Ngồi, Parry (Space), Bắn, Dash
    │   │       │   ├── Enemy.java             # Lớp Boss cơ sở (khớp UML Boss), di chuyển lên-xuống/trái-phải bên trái
    │   │       │   ├── BossGiaiTich.java      # Boss Map 1 (chiêu spawnTichPhan)
    │   │       │   ├── BossTrietHoc.java      # Boss Map 2 (chiêu castIllusion)
    │   │       │   └── Bullet.java            # Viên đạn (khớp UML Projectile)
    │   │       ├── ui/
    │   │       │   ├── MenuView.java          # Main Menu (Chơi, Thoát), Pause Menu (Chọn 3 Map, Quay lại, Main Menu, Thoát)
    │   │       │   └── HudOverlay.java        # HUD thanh máu Player/Boss, trạng thái Parry, nút MENU [ESC]
    │   │       └── utils/
    │   │           ├── AssetManager.java      # Tải & cache ảnh, SFX, nhạc nền, font chữ
    │   │           └── Collision.java         # Hàm kiểm tra va chạm AABB & biên màn hình
    │   └── resources/
    │       ├── images/                        # Ảnh nhân vật, Boss, nền các Map (.png/.jpg)
    │       ├── sounds/                        # Hiệu ứng âm thanh & nhạc nền (.wav/.mp3)
    │       ├── fonts/                         # Font chữ tùy chỉnh (.ttf)
    │       └── maps/                          # Dữ liệu bản đồ mở rộng (nếu cần đọc từ file)
    │
    └── test/
        ├── java/
        │   └── com/SOOP/husterfight/
        │       ├── core/
        │       │   └── GameStateTest.java     # Unit test chuyển trạng thái GameState
        │       ├── entities/
        │       │   ├── PlayerTest.java        # Unit test di chuyển, biên, crouch, double jump, parry
        │       │   └── CombatLogicTest.java   # Unit test fire rate, bắn trúng Boss, trừ máu
        │       └── utils/
        │           └── CollisionTest.java     # Unit test va chạm AABB & out-of-bounds
        └── resources/
            └── test-map.txt                   # File map giả lập dùng cho test
```
