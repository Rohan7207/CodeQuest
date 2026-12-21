package com.codequest.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PlayerHealthTest {

    @Test
    void healthStartsAtMaximumAndClampsAtZeroAndMax() {
        Player player = new Player(64, 64, 32, 32, 150.0, 100);

        assertEquals(100, player.getMaxHealth());
        assertEquals(100, player.getCurrentHealth());
        assertTrue(player.isAlive());

        player.takeDamage(35);
        assertEquals(65, player.getCurrentHealth());
        assertTrue(player.isAlive());

        // Healing beyond max clamps at maxHealth
        player.heal(80);
        assertEquals(100, player.getCurrentHealth());

        // Damage beyond zero clamps at 0
        player.takeDamage(150);
        assertEquals(0, player.getCurrentHealth());
        assertFalse(player.isAlive());
    }

    @Test
    void negativeDamageOrHealIsRejected() {
        Player player = new Player(64, 64, 32, 32, 150.0, 50);

        assertThrows(IllegalArgumentException.class, () -> player.takeDamage(-1));
        assertThrows(IllegalArgumentException.class, () -> player.heal(-5));
    }

    @Test
    void healDoesNotRevivePlayerAtZeroHealth() {
        Player player = new Player(64, 64, 32, 32, 150.0, 50);

        player.takeDamage(50);
        assertEquals(0, player.getCurrentHealth());
        assertFalse(player.isAlive());

        player.heal(25);
        assertEquals(0, player.getCurrentHealth());
        assertFalse(player.isAlive());
    }

    @Test
    void extremelyLargeHealingDoesNotCauseIntegerOverflow() {
        Player player = new Player(64, 64, 32, 32, 150.0, 100);

        player.takeDamage(50);
        player.heal(Integer.MAX_VALUE);

        assertEquals(100, player.getCurrentHealth());
    }
}
