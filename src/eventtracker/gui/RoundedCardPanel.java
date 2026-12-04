package eventtracker.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Panel kartu modern dengan sudut membulat, latar putih, dan border halus.
public class RoundedCardPanel extends JPanel {
    private static final int CORNER_RADIUS = 14;

    private JPanel headerPanel;
    private JLabel titleLabel;

    public RoundedCardPanel() {
        this(null, null);
    }

    public RoundedCardPanel(String title) {
        this(title, null);
    }

    public RoundedCardPanel(String title, Component headerRight) {
        setLayout(new BorderLayout(0, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        if (title != null || headerRight != null) {
            headerPanel = new JPanel(new BorderLayout(8, 0));
            headerPanel.setOpaque(false);
            if (title != null) {
                titleLabel = new JLabel(title);
                titleLabel.setFont(Theme.FONT_CARD_TITLE);
                titleLabel.setForeground(Theme.TEXT_PRIMARY);
                headerPanel.add(titleLabel, BorderLayout.WEST);
            }
            if (headerRight != null) {
                headerPanel.add(headerRight, BorderLayout.EAST);
            }
            add(headerPanel, BorderLayout.NORTH);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Theme.BG_CARD);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CORNER_RADIUS, CORNER_RADIUS);

        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CORNER_RADIUS, CORNER_RADIUS);

        g2.dispose();
        super.paintComponent(g);
    }
}
