package com.codequest.ui;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainFrameTest {

    @Test
    void navigatesBetweenMainMenuAndGameAndShutsDownCleanly() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Requires a displayable window");

        AtomicBoolean hookExecuted = new AtomicBoolean(false);
        AtomicBoolean timerRunningAfterShutdown = new AtomicBoolean(true);
        AtomicBoolean displayableAfterShutdown = new AtomicBoolean(true);

        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame();
            Timer timer = new Timer(1000, e -> {});
            timer.start();
            frame.registerTimer(timer);
            frame.registerShutdownHook(() -> hookExecuted.set(true));

            assertEquals(Screen.MAIN_MENU, frame.getCurrentScreen());
            assertFalse(frame.getGamePanel().isRunning());

            frame.getMainMenuPanel().getStartGameButton().doClick();
            assertEquals(Screen.GAME, frame.getCurrentScreen());
            assertTrue(frame.getGamePanel().isRunning());

            frame.getGamePanel().getBackToMenuButton().doClick();
            assertEquals(Screen.MAIN_MENU, frame.getCurrentScreen());
            assertFalse(frame.getGamePanel().isRunning());

            frame.getMainMenuPanel().getExitButton().doClick();
            assertFalse(frame.getGamePanel().isRunning());
            timerRunningAfterShutdown.set(timer.isRunning());
            displayableAfterShutdown.set(frame.isDisplayable());
        });

        assertTrue(hookExecuted.get());
        assertFalse(timerRunningAfterShutdown.get());
        assertFalse(displayableAfterShutdown.get());
    }
}
