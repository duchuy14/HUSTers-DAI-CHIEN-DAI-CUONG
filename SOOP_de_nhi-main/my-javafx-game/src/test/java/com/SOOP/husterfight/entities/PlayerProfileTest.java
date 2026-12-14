package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerProfileTest {

    @Test
    @DisplayName("Constructor mặc định khởi tạo tên HUSTer và maxHp từ Constants")
    void defaultConstructorInitializesFields() {
        PlayerProfile profile = new PlayerProfile();
        assertEquals("HUSTer", profile.getPlayerName());
        assertEquals(Constants.PLAYER_MAX_HP, profile.getMaxHp());
        assertTrue(profile.getRetakeCounts().isEmpty());
    }

    @Test
    @DisplayName("upgradeHp tăng tối đa đến 200 HP")
    void upgradeHpStopsAt200() {
        PlayerProfile profile = new PlayerProfile("Minh");
        profile.setMaxHp(185);

        assertTrue(profile.upgradeHp());
        assertEquals(195, profile.getMaxHp());

        assertTrue(profile.upgradeHp());
        assertEquals(205, profile.getMaxHp());

        assertFalse(profile.upgradeHp());
        assertEquals(205, profile.getMaxHp());
    }

    @Test
    @DisplayName("setMaxHp luôn giữ giá trị tối thiểu là 1")
    void setMaxHpClampsMinimumToOne() {
        PlayerProfile profile = new PlayerProfile();
        profile.setMaxHp(0);
        assertEquals(1, profile.getMaxHp());

        profile.setMaxHp(-50);
        assertEquals(1, profile.getMaxHp());
    }

    @Test
    @DisplayName("Ghi nhận số lần học lại độc lập theo từng môn học")
    void retakeCountsTrackedPerSubject() {
        PlayerProfile profile = new PlayerProfile();
        assertEquals(0, profile.getRetakeCount("GiaiTich1"));

        profile.addRetake("GiaiTich1");
        profile.addRetake("GiaiTich1");
        profile.addRetake("DaiSo");

        assertEquals(2, profile.getRetakeCount("GiaiTich1"));
        assertEquals(1, profile.getRetakeCount("DaiSo"));
        assertEquals(0, profile.getRetakeCount("VatLy"));
    }
}
