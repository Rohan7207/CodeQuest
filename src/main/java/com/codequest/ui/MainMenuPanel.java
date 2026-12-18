package com.codequest.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Objects;

/**
 * Fantasy-themed main menu panel displaying navigation actions for CodeQuest.
 */
public class MainMenuPanel extends JPanel {

    private static final Color BACKGROUND_TOP = new Color(16, 28, 34);
    private static final Color BACKGROUND_BOTTOM = new Color(26, 44, 48);
    private static final Color GRID_LINE_COLOR = new Color(212, 175, 55, 16);
    private static final Color TITLE_COLOR = new Color(250, 240, 210);
    private static final Color SUBTITLE_COLOR = new Color(180, 204, 186);

    private static final Color BUTTON_BG = new Color(34, 52, 62);
    private static final Color BUTTON_BG_HOVER = new Color(46, 70, 82);
    private static final Color BUTTON_BG_PRESSED = new Color(24, 38, 46);
    private static final Color BUTTON_TEXT = new Color(250, 245, 232);
    private static final Color BUTTON_BORDER = new Color(128, 114, 78);
    private static final Color BUTTON_FOCUS_BORDER = new Color(234, 192, 92);

    private static final Dimension BUTTON_SIZE = new Dimension(250, 46);
    private static final int GRID_SPACING = 48;

    private final JButton startGameButton;
    private final JButton loadGameButton;
    private final JButton leaderboardButton;
    private final JButton exitButton;

    /**
     * Creates the main menu panel with injected navigation and exit callbacks.
     *
     * @param onStartGame   action executed when the user chooses Start Game
     * @param onLoadGame    action executed when the user chooses Load Game
     * @param onLeaderboard action executed when the user chooses Leaderboard
     * @param onExit        action executed when the user chooses Exit
     */
    public MainMenuPanel(
            Runnable onStartGame,
            Runnable onLoadGame,
            Runnable onLeaderboard,
            Runnable onExit
    ) {
        Objects.requireNonNull(onStartGame, "onStartGame callback must not be null");
        Objects.requireNonNull(onLoadGame, "onLoadGame callback must not be null");
        Objects.requireNonNull(onLeaderboard, "onLeaderboard callback must not be null");
        Objects.requireNonNull(onExit, "onExit callback must not be null");

        setLayout(new GridBagLayout());
        setOpaque(true);

        JPanel contentBox = new JPanel();
        contentBox.setLayout(new BoxLayout(contentBox, BoxLayout.Y_AXIS));
        contentBox.setOpaque(false);
        contentBox.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JLabel titleLabel = new JLabel("CodeQuest", SwingConstants.CENTER);
        titleLabel.setFont(new Font(Font.SERIF, Font.BOLD, 48));
        titleLabel.setForeground(TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("2D Logic-Based Adventure Game", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        subtitleLabel.setForeground(SUBTITLE_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.startGameButton = createMenuButton("Start Game", "Start a new CodeQuest adventure");
        this.loadGameButton = createMenuButton("Load Game", "Load a previously saved game");
        this.leaderboardButton = createMenuButton("Leaderboard", "View top player scores");
        this.exitButton = createMenuButton("Exit", "Exit CodeQuest");

        startGameButton.addActionListener(e -> onStartGame.run());
        loadGameButton.addActionListener(e -> onLoadGame.run());
        leaderboardButton.addActionListener(e -> onLeaderboard.run());
        exitButton.addActionListener(e -> onExit.run());

        contentBox.add(titleLabel);
        contentBox.add(Box.createVerticalStrut(8));
        contentBox.add(subtitleLabel);
        contentBox.add(Box.createVerticalStrut(36));
        contentBox.add(startGameButton);
        contentBox.add(Box.createVerticalStrut(14));
        contentBox.add(loadGameButton);
        contentBox.add(Box.createVerticalStrut(14));
        contentBox.add(leaderboardButton);
        contentBox.add(Box.createVerticalStrut(14));
        contentBox.add(exitButton);

        add(contentBox);
    }

    private JButton createMenuButton(String text, String accessibleDescription) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                    ButtonModel model = getModel();
                    Color bg = model.isPressed()
                            ? BUTTON_BG_PRESSED
                            : (model.isRollover() ? BUTTON_BG_HOVER : BUTTON_BG);
                    boolean focused = isFocusOwner();

                    g2.setColor(bg);
                    g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);

                    g2.setColor(focused || model.isRollover() ? BUTTON_FOCUS_BORDER : BUTTON_BORDER);
                    g2.setStroke(new BasicStroke(focused ? 2f : 1.5f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);

                    g2.setFont(getFont());
                    g2.setColor(BUTTON_TEXT);
                    FontMetrics fm = g2.getFontMetrics();
                    int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                    int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(getText(), textX, textY);
                } finally {
                    g2.dispose();
                }
            }
        };
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        button.setPreferredSize(BUTTON_SIZE);
        button.setMaximumSize(BUTTON_SIZE);
        button.setMinimumSize(BUTTON_SIZE);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setForeground(BUTTON_TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.getAccessibleContext().setAccessibleDescription(accessibleDescription);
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            GradientPaint gradient = new GradientPaint(0, 0, BACKGROUND_TOP, 0, height, BACKGROUND_BOTTOM);
            g2.setPaint(gradient);
            g2.fillRect(0, 0, width, height);

            g2.setColor(GRID_LINE_COLOR);
            for (int x = 0; x < width; x += GRID_SPACING) {
                g2.drawLine(x, 0, x, height);
            }
            for (int y = 0; y < height; y += GRID_SPACING) {
                g2.drawLine(0, y, width, y);
            }
        } finally {
            g2.dispose();
        }
    }

    public JButton getStartGameButton() {
        return startGameButton;
    }

    public JButton getLoadGameButton() {
        return loadGameButton;
    }

    public JButton getLeaderboardButton() {
        return leaderboardButton;
    }

    public JButton getExitButton() {
        return exitButton;
    }
}
