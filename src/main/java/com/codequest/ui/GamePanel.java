package com.codequest.ui;

import com.codequest.engine.GameEngine;
import com.codequest.model.InputState;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Playable 2D game panel running a Swing {@link Timer} loop and Java2D rendering.
 */
public class GamePanel extends JPanel {

    private static final int FRAME_DELAY_MS = 16;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private static final Color BUTTON_BACKGROUND = new Color(30, 41, 59, 220);
    private static final Color BUTTON_FOREGROUND = new Color(248, 250, 252);
    private static final Color BUTTON_BORDER = new Color(100, 116, 139);

    private final GameEngine engine;
    private final WorldRenderer renderer;
    private final Timer gameTimer;
    private final JButton backToMenuButton;

    private long lastUpdateNanos;

    /**
     * Creates the playable game panel with a callback to return to the main menu.
     *
     * @param onBackToMenu action executed when returning to the main menu
     */
    public GamePanel(Runnable onBackToMenu) {
        Objects.requireNonNull(onBackToMenu, "onBackToMenu callback must not be null");

        this.engine = new GameEngine();
        this.renderer = new WorldRenderer();
        this.gameTimer = new Timer(FRAME_DELAY_MS, e -> onTick());

        setLayout(new BorderLayout());
        setOpaque(true);
        setDoubleBuffered(true);
        setFocusable(true);

        this.backToMenuButton = createBackButton(onBackToMenu);
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        topBar.setOpaque(false);
        topBar.add(backToMenuButton);
        add(topBar, BorderLayout.NORTH);

        configureKeyBindings(onBackToMenu);
    }

    private JButton createBackButton(Runnable onBackToMenu) {
        JButton button = new JButton("Main Menu (Esc)") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                    Color bg = getModel().isRollover() ? new Color(46, 70, 82, 235) : BUTTON_BACKGROUND;
                    g2.setColor(bg);
                    g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);

                    g2.setColor(BUTTON_BORDER);
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);

                    g2.setFont(getFont());
                    g2.setColor(BUTTON_FOREGROUND);
                    java.awt.FontMetrics fm = g2.getFontMetrics();
                    int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                    int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(getText(), textX, textY);
                } finally {
                    g2.dispose();
                }
            }
        };
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        button.setFocusable(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setForeground(BUTTON_FOREGROUND);
        button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> onBackToMenu.run());
        return button;
    }

    private void configureKeyBindings(Runnable onBackToMenu) {
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();
        InputState input = engine.getInputState();

        bindDirectionKey(inputMap, actionMap, "W", input::setUp);
        bindDirectionKey(inputMap, actionMap, "UP", input::setUp);
        bindDirectionKey(inputMap, actionMap, "S", input::setDown);
        bindDirectionKey(inputMap, actionMap, "DOWN", input::setDown);
        bindDirectionKey(inputMap, actionMap, "A", input::setLeft);
        bindDirectionKey(inputMap, actionMap, "LEFT", input::setLeft);
        bindDirectionKey(inputMap, actionMap, "D", input::setRight);
        bindDirectionKey(inputMap, actionMap, "RIGHT", input::setRight);

        inputMap.put(KeyStroke.getKeyStroke("pressed ESCAPE"), "backToMenu");
        actionMap.put("backToMenu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onBackToMenu.run();
            }
        });
    }

    private void bindDirectionKey(
            InputMap inputMap,
            ActionMap actionMap,
            String keyName,
            Consumer<Boolean> setter
    ) {
        String pressAction = "press_" + keyName;
        String releaseAction = "release_" + keyName;

        inputMap.put(KeyStroke.getKeyStroke("pressed " + keyName), pressAction);
        inputMap.put(KeyStroke.getKeyStroke("released " + keyName), releaseAction);

        actionMap.put(pressAction, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setter.accept(true);
            }
        });
        actionMap.put(releaseAction, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setter.accept(false);
            }
        });
    }

    private void onTick() {
        long now = System.nanoTime();
        double deltaSeconds = (now - lastUpdateNanos) / NANOS_PER_SECOND;
        lastUpdateNanos = now;

        engine.update(deltaSeconds);
        repaint();
    }

    /**
     * Starts or resumes the game loop timer and clears stale input state.
     */
    public void start() {
        engine.getInputState().reset();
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
}
