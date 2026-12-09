/*
 * Công dụng: Lưu trữ hồ sơ người chơi (tên, máu tối đa, số lần chơi lại theo môn học) theo đúng class PlayerProfile trong UML.
 * Lưu ý: Đã bỏ qua cơ chế nhận thưởng theo yêu cầu, chỉ giữ lại các thuộc tính và phương thức theo UML.
 * Dependencies: core.Constants, java.util.HashMap, java.util.Map.
 */
package com.SOOP.husterfight.entities;

import com.SOOP.husterfight.core.Constants;
import java.util.HashMap;
import java.util.Map;

public class PlayerProfile {

    private String playerName;
    private int maxHp = Constants.PLAYER_MAX_HP;
    private final Map<String, Integer> retakeCounts = new HashMap<>();

    public PlayerProfile() {
        this("HUSTer");
    }

    public PlayerProfile(String playerName) {
        this.playerName = playerName;
    }

    /**
     * Tăng máu tối đa thêm 10 điểm (giữ lại phương thức theo UML, giới hạn tối đa 200).
     */
    public boolean upgradeHp() {
        if (maxHp >= 200) {
            return false;
        }
        maxHp += 10;
        return true;
    }

    /**
     * Ghi nhận thêm 1 lần "học lại" (thua) ở màn/môn học tương ứng.
     */
    public void addRetake(String subject) {
        retakeCounts.put(subject, getRetakeCount(subject) + 1);
    }

    /**
     * Lấy số lần học lại ở một màn/môn học.
     */
    public int getRetakeCount(String subject) {
        return retakeCounts.getOrDefault(subject, 0);
    }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public int getMaxHp() { return maxHp; }
    public void setMaxHp(int maxHp) { this.maxHp = Math.max(1, maxHp); }

    public Map<String, Integer> getRetakeCounts() { return retakeCounts; }
}
