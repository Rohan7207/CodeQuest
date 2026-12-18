package com.codequest.ui;

import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainMenuPanelTest {

    @Test
    void mainMenuExposesExpectedButtonsAndInvokesInjectedCallbacksOnEdt() throws Exception {
        AtomicInteger startClicks = new AtomicInteger();
        AtomicInteger loadClicks = new AtomicInteger();
        AtomicInteger leaderboardClicks = new AtomicInteger();
        AtomicInteger exitClicks = new AtomicInteger();

        SwingUtilities.invokeAndWait(() -> {
            MainMenuPanel panel = new MainMenuPanel(
                    startClicks::incrementAndGet,
                    loadClicks::incrementAndGet,
                    leaderboardClicks::incrementAndGet,
                    exitClicks::incrementAndGet
            );

            assertEquals("Start Game", panel.getStartGameButton().getText());
            assertEquals("Load Game", panel.getLoadGameButton().getText());
            assertEquals("Leaderboard", panel.getLeaderboardButton().getText());
            assertEquals("Exit", panel.getExitButton().getText());

            panel.getStartGameButton().doClick();
            panel.getLoadGameButton().doClick();
            panel.getLeaderboardButton().doClick();
            panel.getExitButton().doClick();
        });

        assertEquals(1, startClicks.get());
        assertEquals(1, loadClicks.get());
        assertEquals(1, leaderboardClicks.get());
        assertEquals(1, exitClicks.get());
    }
}
