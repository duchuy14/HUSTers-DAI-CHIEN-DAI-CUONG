package com.SOOP.husterfight.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    @Test
    @DisplayName("Chỉ trạng thái PLAYING mới kích hoạt logic chiến đấu")
    void onlyPlayingIsCombatActive() {
        assertFalse(GameState.MENU.isCombatActive());
        assertTrue(GameState.PLAYING.isCombatActive());
        assertFalse(GameState.PAUSED.isCombatActive());
        assertFalse(GameState.GAME_OVER.isCombatActive());
    }

    @Test
    @DisplayName("GameState có đầy đủ 4 trạng thái chính")
    void containsAllExpectedStates() {
        GameState[] states = GameState.values();
        assertEquals(4, states.length);
        assertArrayEquals(
                new GameState[]{GameState.MENU, GameState.PLAYING, GameState.PAUSED, GameState.GAME_OVER},
                states
        );
    }
}
