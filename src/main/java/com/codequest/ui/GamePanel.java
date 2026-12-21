package com.codequest.ui;

import com.codequest.engine.GameEngine;
import com.codequest.model.GameState;
import com.codequest.model.InputState;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Playable 2D game panel running a Swing {@link Timer} loop, Java2D rendering,
 * Pause menu overlay, and Game Over screen.
 */
public class GamePanel extends JPanel {

    private static final int FRAME_DELAY_MS = 16;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private static final Color OVERLAY_BACKDROP = new Color(10, 16, 24, 175);
    private static final Color DIALOG_BG = new Color(22, 34, 44);
    private static final Color DIALOG_BORDER = new Color(212, 175, 55);
    private static final Color TITLE_COLOR = new Color(250, 240, 210);
    private static final Color GAME_OVER_COLOR = new Color(248, 113, 113);
    private static final Color SUBTITLE_COLOR = new Color(203, 213, 225);

    private static final Color BUTTON_BACKGROUND = new Color(34, 52, 62);
    private static final Color BUTTON_HOVER = new Color(46, 70, 82);
    private static final Color BUTTON_FOREGROUND = new Color(250, 245, 232);
    private static final Color BUTTON_BORDER = new Color(180, 146, 78);
    private static final Color BUTTON_FOCUS_BORDER = new Color(234, 192, 92);

    private final WorldRenderer renderer;
    private final Timer gameTimer;
    private final Runnable onBackToMenu;

    private final JButton backToMenuButton;
    private final JPanel overlayContainer;
    private final JPanel pauseOverlay;
    private final JPanel gameOverOverlay;
    private final JButton resumeButton;
    private final JButton pauseMenuReturnButton;
    private final JButton gameOverReturnButton;
    private final JLabel gameOverSummaryLabel;

    private GameEngine engine;
    private long lastUpdateNanos;

    /**
     * Creates the playable game panel with a callback to return to the main menu.
     *
     * @param onBackToMenu action executed when returning to the main menu
     */
    public GamePanel(Runnable onBackToMenu) {
        this.onBackToMenu = Objects.requireNonNull(onBackToMenu, "onBackToMenu callback must not be null");

        this.engine = new GameEngine();
        this.renderer = new WorldRenderer();
        this.gameTimer = new Timer(FRAME_DELAY_MS, e -> onTick());

        setLayout(new BorderLayout());
        setOpaque(true);
        setDoubleBuffered(true);
        setFocusable(true);

        this.backToMenuButton = createSmallButton("Main Menu", onBackToMenu);
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        topBar.setOpaque(false);
        topBar.add(backToMenuButton);
        add(topBar, BorderLayout.NORTH);

        this.resumeButton = createDialogButton("Resume", this::resumeGame);
        this.pauseMenuReturnButton = createDialogButton("Return to Main Menu", onBackToMenu);
        this.pauseOverlay = createPauseOverlay();

        this.gameOverSummaryLabel = new JLabel("Coins Collected: 0", SwingConstants.CENTER);
        this.gameOverReturnButton = createDialogButton("Return to Main Menu", onBackToMenu);
        this.gameOverOverlay = createGameOverOverlay();

        this.overlayContainer = new JPanel(new GridBagLayout());
        this.overlayContainer.setOpaque(false);
        this.overlayContainer.add(pauseOverlay);
        this.overlayContainer.add(gameOverOverlay);
        add(overlayContainer, BorderLayout.CENTER);

        pauseOverlay.setVisible(false);
        gameOverOverlay.setVisible(false);

        configureKeyBindings();
    }

    private JPanel createPauseOverlay() {
        JPanel card = createOverlayCard();

        JLabel title = new JLabel("Paused", SwingConstants.CENTER);
        title.setFont(new Font(Font.SERIF, Font.BOLD, 34));
        title.setForeground(TITLE_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Press Esc or Resume to continue", SwingConstants.CENTER);
        hint.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        hint.setForeground(SUBTITLE_COLOR);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(hint);
        card.add(Box.createVerticalStrut(24));
        card.add(resumeButton);
        card.add(Box.createVerticalStrut(12));
        card.add(pauseMenuReturnButton);
        return card;
    }

    private JPanel createGameOverOverlay() {
        JPanel card = createOverlayCard();

        JLabel title = new JLabel("Game Over", SwingConstants.CENTER);
        title.setFont(new Font(Font.SERIF, Font.BOLD, 36));
        title.setForeground(GAME_OVER_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        gameOverSummaryLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        gameOverSummaryLabel.setForeground(SUBTITLE_COLOR);
        gameOverSummaryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(gameOverSummaryLabel);
        card.add(Box.createVerticalStrut(24));
        card.add(gameOverReturnButton);
        return card;
    }

    private JPanel createOverlayCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(DIALOG_BG);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                    g2.setColor(DIALOG_BORDER);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                } finally {
                    g2.dispose();
                }
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        return card;
    }

    private JButton createSmallButton(String text, Runnable action) {
        JButton button = createStyledButton(text, new Font(Font.SANS_SERIF, Font.BOLD, 13), null);
        button.setFocusable(false);
        button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        button.addActionListener(e -> action.run());
        return button;
    }

    private JButton createDialogButton(String text, Runnable action) {
        JButton button = createStyledButton(text, new Font(Font.SANS_SERIF, Font.BOLD, 15), new Dimension(230, 42));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(e -> action.run());
        return button;
    }

    private JButton createStyledButton(String text, Font font, Dimension fixedSize) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                    Color bg = getModel().isRollover() ? BUTTON_HOVER : BUTTON_BACKGROUND;
                    boolean focused = isFocusOwner();
                    g2.setColor(bg);
                    g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);

                    g2.setColor(focused || getModel().isRollover() ? BUTTON_FOCUS_BORDER : BUTTON_BORDER);
                    g2.setStroke(new BasicStroke(focused ? 2f : 1.5f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);

                    g2.setFont(getFont());
                    g2.setColor(BUTTON_FOREGROUND);
                    FontMetrics fm = g2.getFontMetrics();
                    int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                    int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(getText(), textX, textY);
                } finally {
                    g2.dispose();
                }
            }
        };
        button.setFont(font);
        if (fixedSize != null) {
            button.setPreferredSize(fixedSize);
            button.setMaximumSize(fixedSize);
            button.setMinimumSize(fixedSize);
        }
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setForeground(BUTTON_FOREGROUND);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                button.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                button.repaint();
            }
        });
        return button;
    }

    private void configureKeyBindings() {
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        bindDirectionKey(inputMap, actionMap, "W", input -> input.setUp(true), input -> input.setUp(false));
        bindDirectionKey(inputMap, actionMap, "UP", input -> input.setUp(true), input -> input.setUp(false));
        bindDirectionKey(inputMap, actionMap, "S", input -> input.setDown(true), input -> input.setDown(false));
        bindDirectionKey(inputMap, actionMap, "DOWN", input -> input.setDown(true), input -> input.setDown(false));
        bindDirectionKey(inputMap, actionMap, "A", input -> input.setLeft(true), input -> input.setLeft(false));
        bindDirectionKey(inputMap, actionMap, "LEFT", input -> input.setLeft(true), input -> input.setLeft(false));
        bindDirectionKey(inputMap, actionMap, "D", input -> input.setRight(true), input -> input.setRight(false));
        bindDirectionKey(inputMap, actionMap, "RIGHT", input -> input.setRight(true), input -> input.setRight(false));

        inputMap.put(KeyStroke.getKeyStroke("pressed ESCAPE"), "togglePause");
        actionMap.put("togglePause", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                togglePause();
            }
        });
    }

    private void bindDirectionKey(
            InputMap inputMap,
            ActionMap actionMap,
            String keyName,
            Consumer<InputState> onPress,
            Consumer<InputState> onRelease
    ) {
        String pressAction = "press_" + keyName;
        String releaseAction = "release_" + keyName;

        inputMap.put(KeyStroke.getKeyStroke("pressed " + keyName), pressAction);
        inputMap.put(KeyStroke.getKeyStroke("released " + keyName), releaseAction);

        actionMap.put(pressAction, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onPress.accept(engine.getInputState());
            }
        });
        actionMap.put(releaseAction, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onRelease.accept(engine.getInputState());
            }
        });
    }

    private void onTick() {
        long now = System.nanoTime();
        double deltaSeconds = (now - lastUpdateNanos) / NANOS_PER_SECOND;
        lastUpdateNanos = now;

        engine.update(deltaSeconds);
        if (engine.getGameState() == GameState.GAME_OVER) {
            showGameOverOverlay();
        }
        repaint();
    }

    /**
     * Toggles between playing and paused states via keyboard or UI action.
     */
    public void togglePause() {
        if (engine.getGameState() == GameState.PLAYING) {
            pauseGame();
        } else if (engine.getGameState() == GameState.PAUSED) {
            resumeGame();
        }
    }

    /**
     * Pauses the simulation, stops the timer, and displays the pause menu overlay.
     */
    public void pauseGame() {
        if (engine.getGameState() != GameState.PLAYING) {
            return;
        }
        engine.pause();
        if (gameTimer.isRunning()) {
            gameTimer.stop();
        }
        pauseOverlay.setVisible(true);
        gameOverOverlay.setVisible(false);
        revalidate();
        repaint();
        SwingUtilities.invokeLater(resumeButton::requestFocusInWindow);
    }

    /**
     * Resumes the simulation, hides the pause overlay, restarts the timer, and restores focus.
     */
    public void resumeGame() {
        if (engine.getGameState() != GameState.PAUSED) {
            return;
        }
        engine.resume();
        pauseOverlay.setVisible(false);
        lastUpdateNanos = System.nanoTime();
        if (!gameTimer.isRunning()) {
            gameTimer.start();
        }
        requestFocusInWindow();
        revalidate();
        repaint();
    }

    private void showGameOverOverlay() {
        if (gameTimer.isRunning()) {
            gameTimer.stop();
        }
        pauseOverlay.setVisible(false);
        gameOverSummaryLabel.setText("Coins Collected: " + engine.getPlayer().getCoinsCollected());
        gameOverOverlay.setVisible(true);
        revalidate();
        repaint();
        SwingUtilities.invokeLater(gameOverReturnButton::requestFocusInWindow);
    }

    /**
     * Resets the game engine to a fresh {@link GameState#PLAYING} session.
     */
    public void resetGame() {
        stop();
        this.engine = new GameEngine();
        pauseOverlay.setVisible(false);
        gameOverOverlay.setVisible(false);
        revalidate();
        repaint();
    }

    /**
     * Starts or resumes the game loop timer when entering the game screen.
     */
    public void start() {
        if (engine.getGameState() == GameState.GAME_OVER) {
            showGameOverOverlay();
            repaint();
            return;
        }
        if (engine.getGameState() == GameState.PAUSED) {
            pauseOverlay.setVisible(true);
            repaint();
            return;
        }
        engine.getInputState().reset();
        pauseOverlay.setVisible(false);
        gameOverOverlay.setVisible(false);
        lastUpdateNanos = System.nanoTime();
        if (!gameTimer.isRunning()) {
            gameTimer.start();
        }
    }

    /**
     * Stops the game loop timer and clears active movement keys.
     */
    public void stop() {
        if (gameTimer.isRunning()) {
            gameTimer.stop();
        }
        engine.getInputState().reset();
    }

    /**
     * Releases resources and stops active timers before shutdown.
     */
    public void cleanup() {
        stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            renderer.render(g2, engine, getWidth(), getHeight());
            if (pauseOverlay.isVisible() || gameOverOverlay.isVisible()) {
                g2.setColor(OVERLAY_BACKDROP);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        } finally {
            g2.dispose();
        }
    }

    public boolean isRunning() {
        return gameTimer.isRunning();
    }

    public GameEngine getEngine() {
        return engine;
    }

    public JButton getBackToMenuButton() {
        return backToMenuButton;
    }

    public JButton getResumeButton() {
        return resumeButton;
    }

    public JButton getPauseMenuReturnButton() {
        return pauseMenuReturnButton;
    }

    public JButton getGameOverReturnButton() {
        return gameOverReturnButton;
    }

    public boolean isPauseOverlayVisible() {
        return pauseOverlay.isVisible();
    }

    public boolean isGameOverOverlayVisible() {
        return gameOverOverlay.isVisible();
    }
}
