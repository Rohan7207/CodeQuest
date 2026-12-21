package com.codequest.ui;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Primary application window for CodeQuest, managing screen navigation and centralized shutdown.
 */
public class MainFrame extends JFrame {

    private static final String WINDOW_TITLE = "CodeQuest";
    private static final int DEFAULT_WIDTH = 960;
    private static final int DEFAULT_HEIGHT = 640;
    private static final int MIN_WIDTH = 720;
    private static final int MIN_HEIGHT = 500;

    private final CardLayout cardLayout;
    private final JPanel screenContainer;
    private final Map<Screen, JPanel> screens;
    private final List<Timer> activeTimers;
    private final List<Runnable> shutdownHooks;

    private final MainMenuPanel mainMenuPanel;
    private final GamePanel gamePanel;

    private Screen currentScreen;
    private boolean shuttingDown;

    /**
     * Constructs and initializes the main CodeQuest application window.
     */
    public MainFrame() {
        super(WINDOW_TITLE);
        this.cardLayout = new CardLayout();
        this.screenContainer = new JPanel(cardLayout);
        this.screens = new EnumMap<>(Screen.class);
        this.activeTimers = new ArrayList<>();
        this.shutdownHooks = new ArrayList<>();

        this.mainMenuPanel = new MainMenuPanel(
                this::startNewGame,
                () -> showPlaceholderDialog("Load Game"),
                () -> showPlaceholderDialog("Leaderboard"),
                this::shutdown
        );
        this.gamePanel = new GamePanel(() -> showScreen(Screen.MAIN_MENU));

        registerScreen(Screen.MAIN_MENU, mainMenuPanel);
        registerScreen(Screen.GAME, gamePanel);
        registerShutdownHook(gamePanel::cleanup);

        initializeWindow();
        showScreen(Screen.MAIN_MENU);
    }

    private void initializeWindow() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
            }
        });

        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));
        setLayout(new BorderLayout());
        add(screenContainer, BorderLayout.CENTER);
        setLocationRelativeTo(null);
    }

    /**
     * Registers a screen panel with the CardLayout navigation container.
     *
     * @param screen logical screen identifier
     * @param panel  Swing panel representing the screen
     */
    public final void registerScreen(Screen screen, JPanel panel) {
        Objects.requireNonNull(screen, "screen must not be null");
        Objects.requireNonNull(panel, "panel must not be null");

        screens.put(screen, panel);
        screenContainer.add(panel, screen.name());
    }

    /**
     * Switches the visible screen in the CardLayout container on the EDT.
     *
     * @param screen target screen identifier
     */
    public void showScreen(Screen screen) {
        Objects.requireNonNull(screen, "screen must not be null");
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> showScreen(screen));
            return;
        }

        JPanel target = screens.get(screen);
        if (target == null) {
            throw new IllegalArgumentException("Screen is not registered: " + screen);
        }

        if (currentScreen == Screen.GAME && screen != Screen.GAME) {
            gamePanel.stop();
        }

        cardLayout.show(screenContainer, screen.name());
        currentScreen = screen;

        if (screen == Screen.GAME) {
            gamePanel.start();
        }
        target.requestFocusInWindow();
    }

    /**
     * Registers a Swing {@link Timer} to be stopped automatically during shutdown.
     *
     * @param timer Swing timer to manage
     */
    public void registerTimer(Timer timer) {
        Objects.requireNonNull(timer, "timer must not be null");
        activeTimers.add(timer);
    }

    /**
     * Registers a cleanup task to execute before disposing the window.
     *
     * @param hook cleanup task
     */
    public void registerShutdownHook(Runnable hook) {
        Objects.requireNonNull(hook, "hook must not be null");
        shutdownHooks.add(hook);
    }

    /**
     * Stops active timers, runs registered cleanup hooks, and disposes the window.
     */
    public void shutdown() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::shutdown);
            return;
        }
        if (shuttingDown) {
            return;
        }
        shuttingDown = true;

        for (Timer timer : activeTimers) {
            if (timer.isRunning()) {
                timer.stop();
            }
        }
        activeTimers.clear();

        for (Runnable hook : shutdownHooks) {
            try {
                hook.run();
            } catch (RuntimeException ignored) {
                // Ensure remaining cleanup hooks and window disposal still run
            }
        }
        shutdownHooks.clear();

        dispose();
    }

    private void startNewGame() {
        gamePanel.resetGame();
        showScreen(Screen.GAME);
    }

    private void showPlaceholderDialog(String featureName) {
        JOptionPane.showMessageDialog(
                this,
                featureName + " is a placeholder and will be implemented in a future milestone.",
                WINDOW_TITLE,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public MainMenuPanel getMainMenuPanel() {
        return mainMenuPanel;
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }

    public Screen getCurrentScreen() {
        return currentScreen;
    }
}
