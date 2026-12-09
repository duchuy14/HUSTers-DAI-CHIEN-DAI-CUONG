/*
 * Công dụng: Lưu trữ toàn bộ hằng số toàn cục của game (màn hình 16:9, vật lý, thông số Player/Boss/Đạn, đường dẫn asset).
 * Lưu ý: Chỉ chứa các hằng số `public static final` để dễ cân bằng game ở một nơi duy nhất mà không cần sửa logic bên trong class.
 * Dependencies: Không phụ thuộc package khác.
 */
package com.SOOP.husterfight.core;

public final class Constants {

    private Constants() {
        // Ngăn khởi tạo instance từ lớp hằng số
    }

    // =========================================================================
    // 1. CẤU HÌNH MÀN HÌNH & TỶ LỆ 16:9 (Dùng trong MainApp & GameLoop)
    // =========================================================================
    public static final String GAME_TITLE = "Huster Đại Chiến - JavaFX 21";

    // Độ phân giải logic chuẩn 16:9 (mọi tọa độ vật lý tính theo hệ quy chiếu này)
    public static final int SCREEN_WIDTH = 1280;
    public static final int SCREEN_HEIGHT = 720;

    // Giới hạn kích thước cửa sổ khi người chơi kéo resize (giữ tỷ lệ 16:9)
    public static final int MIN_SCREEN_WIDTH = 800;
    public static final int MIN_SCREEN_HEIGHT = 450;
    public static final int MAX_SCREEN_WIDTH = 1920;
    public static final int MAX_SCREEN_HEIGHT = 1080;

    public static final int TARGET_FPS = 60;

    // =========================================================================
    // 2. THÔNG SỐ THẾ GIỚI & VẬT LÝ (Dùng trong Level, Player)
    // =========================================================================
    public static final double GRAVITY = 1250.0;        // Gia tốc trọng trường (pixel/giây^2)
    public static final double GROUND_Y = 640.0;        // Tọa độ Y mặt đất (tính từ trên xuống)
    public static final double GROUND_HEIGHT = 80.0;    // Chiều cao nền đất

    // =========================================================================
    // 3. THÔNG SỐ PLAYER (Dùng trong Player, GameLoop, PlayerTest)
    // =========================================================================
    public static final double PLAYER_START_X = 286.0;
    public static final double PLAYER_START_Y = 500.0;
    public static final double PLAYER_WIDTH = 44.0;
    public static final double PLAYER_HEIGHT = 64.0;
    public static final double PLAYER_CROUCH_HEIGHT = 36.0; // Chiều cao khi ngồi (chỉ thu nhỏ chiều cao, không tụt khỏi bệ)
    public static final double PLAYER_DROP_THROUGH_TAP_WINDOW = 0.30; // Thời gian tối đa giữa 2 lần nhấn xuống để tụt qua bục (giây)
    public static final double PLAYER_DROP_THROUGH_DURATION = 0.25;   // Thời gian bỏ qua va chạm bục đang đứng khi tụt xuống (giây)

    public static final double PLAYER_SPEED = 320.0;        // Tốc độ chạy ngang (pixel/giây)
    public static final double PLAYER_JUMP_FORCE = -540.0;  // Vận tốc nhảy (âm là hướng lên)
    public static final int PLAYER_MAX_JUMPS = 2;           // Cho phép Double Jump (nhảy tối đa 2 lần)

    public static final int PLAYER_MAX_HP = 100;
    public static final int PLAYER_DAMAGE = 10;          // Sát thương khi bắn trúng địch
    public static final double PLAYER_FIRE_RATE = 4.0;      // Tốc độ bắn: 4 phát/giây (cooldown = 1 / 4.0 = 0.25s)

    public static final double PLAYER_PARRY_DURATION = 0.35; // Thời gian khiên Parry có hiệu lực (giây)
    public static final double PLAYER_PARRY_COOLDOWN = 1.0;  // Thời gian hồi chiêu Parry (giây)
    public static final double PLAYER_INVINCIBILITY_DURATION = 2.0; // Thời gian bất tử sau khi trúng đạn (giây)
    public static final double PLAYER_HURT_FLASH_DURATION = 0.5;    // Thời gian nháy đỏ toàn thân khi mất máu (giây)
    public static final double PLAYER_HURT_FLASH_BLINK_INTERVAL = 0.08; // Chu kỳ đảo màu đỏ/bình thường khi nhấp nháy đỏ (giây)

    public static final double PLAYER_DASH_SPEED = 650.0;
    public static final double PLAYER_DASH_DURATION = 0.15;
    public static final double PLAYER_DASH_COOLDOWN = 0.8;

    // Thông số sprite sheet & animation của Player (mỗi frame 32x40)
    public static final int PLAYER_SPRITE_FRAME_WIDTH = 32;
    public static final int PLAYER_SPRITE_FRAME_HEIGHT = 40;
    public static final double PLAYER_IDLE_FRAME_DURATION = 0.35;
    public static final double PLAYER_RUN_FRAME_DURATION = 0.09;
    public static final double PLAYER_SHOOT_FRAME_DURATION = 0.08;
    public static final double PLAYER_SHOOT_POSE_DURATION = 0.22;
    public static final double PLAYER_HEAL_POPUP_DURATION = 0.9;

    // =========================================================================
    // 4. THÔNG SỐ BOSS & ĐẠN (Dùng trong Enemy, Boss*, Bullet, Level)
    // =========================================================================
    public static final double BOSS_START_X = 1040.0;
    public static final double BOSS_START_Y = 180.0;
    public static final double BOSS_MIN_X = 920.0;          // Boss hoạt động ở nửa bên phải map
    public static final double BOSS_MAX_X = 1240.0;
    public static final double BOSS_MIN_Y = 50.0;
    public static final double BOSS_MAX_Y = 590.0;
    public static final double BOSS_WIDTH = 184.0;          // Giữ nguyên kích thước hiển thị
    public static final double BOSS_HEIGHT = 320;
    public static final double BOSS_HITBOX_SCALE = 1.0 / 1.5; // Hitbox nhỏ hơn kích thước hiển thị ~1.5x
    public static final int BOSS1_SPRITE_FRAME_WIDTH = 92;
    public static final int BOSS1_SPRITE_FRAME_HEIGHT = 160;
    public static final double BOSS1_IDLE_FRAME_DURATION = 0.12;
    public static final double BOSS1_PREPARE_FRAME_DURATION = 0.11;
    public static final double BOSS1_PREPARE_LEAD_TIME = 0.45;
    public static final int BOSS_GIAI_TICH_HP = 180;
    public static final int BOSS_GIAI_TICH_MAX_PHASE = 3;

    // --- Boss 2 (Boss Đại Số — bên trái màn hình) & Ma trận 4x4 (Map 2) ---
    public static final double BOSS2_START_X = 100.0;
    public static final double BOSS2_START_Y = 180.0;
    public static final double BOSS2_WIDTH = 225.0;  // 90 * 2.5 (giữ đúng tỷ lệ 90x98)
    public static final double BOSS2_HEIGHT = 245.0; // 98 * 2.5
    public static final int BOSS2_SPRITE_FRAME_WIDTH = 90;
    public static final int BOSS2_SPRITE_FRAME_HEIGHT = 98;
    public static final double BOSS2_IDLE_FRAME_DURATION = 0.12;
    public static final double BOSS2_PREPARE_FRAME_DURATION = 0.11;
    public static final double BOSS2_PREPARE_LEAD_TIME = 0.55;
    public static final double BOSS2_MIN_X = 40.0;
    public static final double BOSS2_MAX_X = 360.0;
    public static final int BOSS_DAI_SO_HP = 180;
    public static final int BOSS_DAI_SO_MAX_PHASE = 3;
    public static final double BOSS2_EXPLOSION_INTERVAL = 2.4;
    public static final double BOSS2_EXPLOSION_WARNING_DURATION = 1.15;
    public static final double BOSS2_EXPLOSION_ACTIVE_DURATION = 0.54; // 6 frames * 0.09s
    public static final int BOSS2_EXPLOSION_DAMAGE = 15;
    public static final int BOSS2_WARNING_FRAME_WIDTH = 32;
    public static final int BOSS2_WARNING_FRAME_HEIGHT = 24;
    public static final int BOSS2_EXPLODE_FRAME_WIDTH = 32;
    public static final int BOSS2_EXPLODE_FRAME_HEIGHT = 30;

    // --- Boss 2 - Phase 1 (Thêm hằng số Phase 1 tại đây) ---
    public static final int BOSS2_PHASE1_DAMAGE = 12;
    public static final double BOSS2_PHASE1_ATTACK_INTERVAL = 1.35;

    // --- Boss 2 - Phase 2 (Thêm hằng số Phase 2 tại đây) ---
    public static final int BOSS2_PHASE2_DAMAGE = 14;
    public static final double BOSS2_PHASE2_ATTACK_INTERVAL = 1.25;

    // --- Boss 2 - Phase 3 (Thêm hằng số Phase 3 tại đây) ---
    public static final int BOSS2_PHASE3_DAMAGE = 16;
    public static final double BOSS2_PHASE3_ATTACK_INTERVAL = 1.15;

    public static final int MAP2_MATRIX_ROWS = 4;
    public static final int MAP2_MATRIX_COLS = 4;
    public static final double MAP2_LEFT_WALL_X = 390.0;
    public static final double MAP2_WALL_Y = 100.0;
    public static final double MAP2_WALL_WIDTH = 48.0;
    public static final double MAP2_WALL_HEIGHT = 528.0;
    public static final double MAP2_RIGHT_WALL_X = 1200.0;
    public static final double MAP2_PLAY_MIN_X = MAP2_LEFT_WALL_X + MAP2_WALL_WIDTH; // 438.0
    public static final double MAP2_PLAY_MAX_X = MAP2_RIGHT_WALL_X;                  // 1200.0
    public static final double MAP2_CELL_PLATFORM_WIDTH = 96.0;  // 32*3 (tạo khoảng trống giữa các ô để rơi xuống khi bước ra ngoài)
    public static final double MAP2_CELL_PLATFORM_HEIGHT = 18.0; // 6*3
    public static final double[] MAP2_ROW_Y = {200.0, 315.0, 430.0, 545.0};

    public static final int MAP2_LAVA_DAMAGE = 5;
    public static final double MAP2_LAVA_TICK_INTERVAL = 0.45;
    public static final int MAP2_LAVA_FRAME_COUNT = 8;
    public static final int MAP2_LAVA_FRAME_WIDTH = 640;
    public static final int MAP2_LAVA_FRAME_HEIGHT = 96;
    public static final double MAP2_LAVA_FRAME_DURATION = 0.09;

    // --- Tim hồi máu (Random vị trí & thời gian) ---
    public static final double HEART_SIZE = 36.0;
    public static final int HEART_HEAL_AMOUNT = 8;
    public static final double HEART_LIFETIME = 5.0; // Tồn tại 5 giây sau khi hiện xong
    public static final double HEART_SPAWN_MIN_INTERVAL = 3.0;
    public static final double HEART_SPAWN_MAX_INTERVAL = 6.5;
    public static final double HEART_SPAWN_FRAME_DURATION = 0.09;
    public static final double HEART_SPIN_FRAME_DURATION = 0.11;
    public static final double HEART_DESTROY_FRAME_DURATION = 0.08;
    public static final double HEART_BOB_AMPLITUDE = 8.0;
    public static final double HEART_BOB_FREQUENCY = 4.5;
    public static final int HEART_SPRITE_FRAME_SIZE = 32;

    public static final double BULLET_SPEED = 560.0;        // Tốc độ đạn Player
    public static final double BOSS_BULLET_SPEED = 340.0;   // Tốc độ đạn Boss
    public static final double BULLET_SIZE = 12.0;          // Kích thước hitbox đạn

    public static final double BOSS_SINE_AMPLITUDE = 46.0;       // Biên độ sóng sin (pixel)
    public static final double BOSS_SINE_FREQUENCY = 10.0;       // Tần số góc sóng sin (rad/giây)
    public static final int BOSS_SINE_STREAM_COUNT = 9;          // Số viên tròn trên mỗi dải sóng sin
    public static final double BOSS_SINE_BULLET_DELAY = 0.065;   // Độ trễ giữa các viên trong dải sin (giây)
    public static final double BOSS_PHASE2_SINE_SPEED_MULTIPLIER = 1.1 * 0.95; // Chậm hơn 5% so với mức 1.1x ban đầu
    public static final double BOSS_PHASE2_ATTACK_INTERVAL = 2.5 * 0.95;       // Ngắn đi 5% (2.375s) giữa 2 chiêu Phase 2
    public static final double BOSS_PHASE3_ATTACK_INTERVAL = 2.0; // Thời gian giãn cách xuất chiêu ở Phase 3 (giây)
    public static final double BOSS_TAN_WARNING_DURATION = 1.25; // Thời gian nhấp nháy cảnh báo trước khi đường tan gây sát thương
    public static final double BOSS_TAN_ACTIVE_DURATION = 1.05;  // Thời gian đường tan tồn tại và gây sát thương
    public static final double BOSS_TAN_INTERVAL = 2.6;          // Chu kỳ xuất hiện đường tan ở Phase 3
    public static final double BOSS_TAN_THICKNESS = 6.0;         // Bán kính va chạm của đường tan (pixel)
    public static final int BOSS_TAN_DAMAGE = 16;                // Sát thương khi chạm đường tan

    // =========================================================================
    // 5. ĐƯỜNG DẪN TÀI NGUYÊN (Đặt file vào src/main/resources/...)
    // Lưu ý: Nếu không có file ảnh thật, game sẽ tự vẽ hình khối mặc định để vẫn chạy mượt.
    // =========================================================================
    public static final String IMG_PLAYER = "/images/player_final.png";
    public static final String IMG_PLAYER_IDLE = "/images/player_idle_final.png";
    public static final String IMG_PLAYER_STAND_SHOOT = "/images/player_stand_shoot_final.png";
    public static final String IMG_PLAYER_RUN = "/images/player_run_final.png";
    public static final String IMG_PLAYER_RUN_SHOOT = "/images/player_run_shoot_final.png";
    public static final String IMG_PLAYER_RUN_SHOOT_BACKWARD = "/images/player_run_shoot_backward_final.png";
    public static final String IMG_PLAYER_JUMP = "/images/player_jump_final.png";
    public static final String IMG_PLAYER_JUMP_SHOOT = "/images/player_jump_shoot_final.png";
    public static final String IMG_PLAYER_FALL = "/images/player_fall_final.png";
    public static final String IMG_PLAYER_FALL_SHOOT = "/images/player_fall_shoot_final.png";
    public static final String IMG_PLAYER_CROUCH = "/images/player_crouch_final.png";
    public static final String IMG_PLAYER_BULLET = "/images/player_bullet_final.png";

    public static final String IMG_BOSS_1 = "/images/boss_1_final.png";
    public static final String IMG_BOSS_1_IDLE = "/images/boss1_idle_final.png";
    public static final String IMG_BOSS_1_PREPARE = "/images/boss1_prepare_final.png";
    public static final String IMG_BOSS_1_SKILL1 = "/images/boss_1_skill1_final.png";
    public static final String IMG_BOSS_1_SKILL2_BULLET = "/images/boss_1_skill2_bullet_final.png";
    public static final String IMG_BOSS_1_SKILL3 = "/images/boss1_skill3_final.png";
    public static final String IMG_BOSS_1_SKILL3_WARNING = "/images/boss1_skill3_warning_final.png";

    public static final String IMG_BG_1 = "/images/cong_parabol_final.png";
    public static final String IMG_GROUND_1 = "/images/ground_final.png";
    public static final String[] IMG_MAP1_PLATFORMS = {
        "/images/platform_blue.png",
        "/images/platform_brown.png",
        "/images/platform_green.png",
        "/images/platform_orange.png",
        "/images/platform_pink.png"
    };

    // Map 2: Đại Số Tuyến Tính & Boss Đại Số
    public static final String IMG_BG_2 = "/images/nha_c1_final.png";
    public static final String IMG_GROUND_LAVA = "/images/ground_lava.png";
    public static final String IMG_MATRIX_CELL_PLATFORM = "/images/matrix_cell_platform_final.png";
    public static final String IMG_MATRIX_LEFT_SIGN = "/images/matrix_left_sign_final.png";
    public static final String IMG_MATRIX_RIGHT_SIGN = "/images/matrix_right_sign_final.png";
    public static final String IMG_BOSS_2 = "/images/boss2_final.png";
    public static final String IMG_BOSS_2_IDLE = "/images/boss2_idle_final.png";
    public static final String IMG_BOSS_2_PREPARE = "/images/boss2_prepare_final.png";
    public static final String IMG_BOSS_2_SKILL1_WARNING = "/images/boss2_skill1_warning_final.png";
    public static final String IMG_BOSS_2_SKILL1_EXPLODE_CENTER = "/images/boss2_skill1_explode_center_final.png";
    public static final String IMG_BOSS_2_SKILL1_EXPLODE_SURROUND = "/images/boss2_skill1_explode_surround_final.png";
    public static final String IMG_BOSS_2_SKILL2_WARNING = "/images/boss2_skill2_warning_final.png";
    public static final String IMG_BOSS_2_SKILL2_SHOOT_CENTER = "/images/boss2_skill2_shoot_center_final.png";
    public static final String IMG_BOSS_2_SKILL2_SHOOT_HORIZONTAL = "/images/boss2_skill2_shoot_horizontal_final.png";
    public static final String IMG_BOSS_2_SKILL2_SHOOT_VERTICAL = "/images/boss2_skill2_shoot_vertical_final.png";
    public static final String IMG_BOSS_2_SKILL2_EXPLODE = "/images/boss2_skill2_explode_final.png";
    public static final String IMG_BOSS_2_SKILL3_WARNING = "/images/boss2_skill3_warning_final.png";
    public static final String IMG_BOSS_2_SKILL3_SHOOT = "/images/boss2_skill3_shoot_final.png";

    // Tim hồi máu
    public static final String IMG_HEART_SPAWN = "/images/heart_spawn.png";
    public static final String IMG_HEART_SPIN = "/images/heart_spin.png";
    public static final String IMG_HEART_DESTROY = "/images/heart_destroy.png";

    // Menu Theme
    public static final String IMG_MENU_BG = "/images/background_map_choice_final.png";
    public static final String IMG_MENU_TITLE = "/images/menu_title.png";
    public static final String IMG_MENU_TITLE_GLOW = "/images/menu_title_glow.png";
    public static final String IMG_MENU_WOOD_BTN = "/images/menu_wood_button.png";
    public static final String IMG_MENU_WOOD_BTN_HOVER = "/images/menu_wood_button_hover.png";
    public static final String IMG_MENU_WOOD_BTN_LOCKED = "/images/menu_wood_button_locked.png";
    public static final String IMG_VICTORY_BG = "/images/victory_bg.png";
    public static final String IMG_VICTORY_100DRL = "/images/victory_100drl.png";

    public static final String FONT_MAIN = "/fonts/game_font.ttf";
}
