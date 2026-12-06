package eventtracker.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicMenuItemUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// Palet warna, tipografi, dan helper styling komponen GUI modern.
public final class Theme {
    private static final String FONT_FAMILY = "Segoe UI";

    public static final Color BG_APP = new Color(0xED, 0xF8, 0xF7);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_SUBTLE = new Color(0xF5, 0xFB, 0xFA);
    public static final Color BG_SIDEBAR = new Color(0x18, 0x3B, 0x40);
    public static final Color BG_SIDEBAR_HOVER = new Color(0x1F, 0x4B, 0x51);
    public static final Color BG_SIDEBAR_ACTIVE = new Color(0x16, 0x8F, 0x91);
    public static final Color TEXT_SIDEBAR = BG_APP;

    public static final Color TEXT_PRIMARY = new Color(0x18, 0x3B, 0x40);
    public static final Color TEXT_SECONDARY = new Color(0x6B, 0x7C, 0x7D);
    public static final Color TEXT_MUTED = new Color(0x94, 0xAE, 0xB0);

    public static final Color BORDER = new Color(0xD5, 0xE9, 0xE8);
    public static final Color PRIMARY = new Color(0x16, 0x8F, 0x91);
    public static final Color PRIMARY_HOVER = new Color(0x12, 0x78, 0x7A);
    public static final Color ACCENT = new Color(0xFF, 0x9B, 0x54);
    public static final Color ACCENT_HOVER = new Color(0xEB, 0x87, 0x3F);
    public static final Color SELECTION_BG = new Color(0xCF, 0xEB, 0xEA);
    public static final Color NOT_STARTED = new Color(0xD9, 0xE2, 0xE2);

    public static final Color SUCCESS = PRIMARY;
    public static final Color SUCCESS_BG = SELECTION_BG;
    public static final Color WARNING = ACCENT;
    public static final Color WARNING_BG = new Color(0xFF, 0xF0, 0xE5);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_BG = new Color(254, 226, 226);
    public static final Color INFO = PRIMARY;
    public static final Color INFO_BG = SELECTION_BG;

    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_CARD_TITLE = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 12);

    private Theme() {
    }

    public static void applyGlobalTheme() {
        UIManager.put("Panel.background", BG_APP);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Dialog.background", BG_CARD);
        UIManager.put("Table.background", BG_CARD);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground", SELECTION_BG);
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", PRIMARY);
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("List.selectionBackground", SELECTION_BG);
        UIManager.put("List.selectionForeground", TEXT_PRIMARY);
        UIManager.put("ProgressBar.foreground", PRIMARY);
        UIManager.put("ProgressBar.background", NOT_STARTED);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.background", BG_CARD);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextArea.background", BG_CARD);
        UIManager.put("TextArea.foreground", TEXT_PRIMARY);
        UIManager.put("SplitPane.background", BG_APP);
        UIManager.put("SplitPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, ACCENT, ACCENT_HOVER, TEXT_PRIMARY, null);
    }

    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE, null);
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER, new Color(185, 28, 28), Color.WHITE, null);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, BG_CARD, SELECTION_BG, PRIMARY, PRIMARY);
    }

    private static JButton createStyledButton(
            String text, final Color bg, final Color hoverBg, final Color fg, final Color borderColor) {
        final JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = isEnabled() ? getBackground() : BG_SUBTLE;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (borderColor != null) {
                    g2.setColor(borderColor);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BUTTON);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
        return button;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(BG_CARD);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(SELECTION_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(FONT_BODY_BOLD);
            header.setBackground(PRIMARY);
            header.setForeground(Color.WHITE);
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
            header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
            header.setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                    JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                    lbl.setFont(FONT_BODY_BOLD);
                    lbl.setBackground(PRIMARY);
                    lbl.setForeground(Color.WHITE);
                    lbl.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                            BorderFactory.createEmptyBorder(0, 10, 0, 10)));
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                    return lbl;
                }
            });
        }

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setFont(FONT_BODY);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSel) {
                    lbl.setBackground(SELECTION_BG);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(row % 2 == 0 ? BG_CARD : BG_SUBTLE);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        });
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scrollPane.getViewport().setBackground(BG_CARD);
        scrollPane.setBackground(BG_CARD);
    }

    public static void styleBorderlessScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_CARD);
        scrollPane.setBackground(BG_CARD);
    }

    public static void styleSplitPane(JSplitPane splitPane) {
        splitPane.setBorder(null);
        splitPane.setDividerSize(6);
        splitPane.setBackground(BG_APP);
        splitPane.setOpaque(true);
        splitPane.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void setBorder(Border b) {
                        // Biarkan tanpa border agar tidak muncul garis hitam.
                    }

                    @Override
                    public void paint(Graphics g) {
                        g.setColor(BG_APP);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_CARD);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(FONT_BODY);
        area.setForeground(TEXT_PRIMARY);
        area.setBackground(BG_CARD);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    public static void styleComboBox(final JComboBox<?> comboBox) {
        comboBox.setFont(FONT_BODY);
        comboBox.setBackground(BG_CARD);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setOpaque(false);
        comboBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        comboBox.setBorder(new RoundedComboBorder(BORDER, 8));

        comboBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrowBtn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        int w = getWidth();
                        int h = getHeight();
                        int cx = w / 2;
                        int cy = h / 2;
                        g2.setColor(comboBox.isEnabled() ? TEXT_SECONDARY : TEXT_MUTED);
                        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        Path2D chevron = new Path2D.Float();
                        chevron.moveTo(cx - 4, cy - 2);
                        chevron.lineTo(cx, cy + 2.5);
                        chevron.lineTo(cx + 4, cy - 2);
                        g2.draw(chevron);
                        g2.dispose();
                    }
                };
                arrowBtn.setBorder(BorderFactory.createEmptyBorder());
                arrowBtn.setContentAreaFilled(false);
                arrowBtn.setFocusPainted(false);
                arrowBtn.setOpaque(false);
                arrowBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                arrowBtn.setPreferredSize(new Dimension(28, 28));
                return arrowBtn;
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = new BasicComboPopup(comboBox) {
                    @Override
                    protected JScrollPane createScroller() {
                        JScrollPane sp = super.createScroller();
                        sp.setBorder(BorderFactory.createEmptyBorder());
                        sp.getViewport().setBackground(BG_CARD);
                        return sp;
                    }
                };
                popup.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER, 1),
                        BorderFactory.createEmptyBorder(4, 0, 4, 0)));
                popup.setBackground(BG_CARD);
                return popup;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(comboBox.isEnabled() ? BG_CARD : BG_SUBTLE);
                g2.fillRoundRect(1, 1, comboBox.getWidth() - 2, comboBox.getHeight() - 2, 8, 8);
                g2.dispose();
            }

            @Override
            public void paintCurrentValue(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                ListCellRenderer<Object> renderer = (ListCellRenderer<Object>) comboBox.getRenderer();
                Component c = renderer.getListCellRendererComponent(
                        listBox, comboBox.getSelectedItem(), -1, false, false);
                c.setFont(comboBox.getFont());
                c.setForeground(comboBox.isEnabled() ? TEXT_PRIMARY : TEXT_MUTED);
                c.setBackground(comboBox.isEnabled() ? BG_CARD : BG_SUBTLE);
                currentValuePane.paintComponent(
                        g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, c instanceof JPanel);
            }
        });

        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(FONT_BODY);
                if (index == -1) {
                    lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
                    lbl.setBackground(comboBox.isEnabled() ? BG_CARD : BG_SUBTLE);
                    lbl.setForeground(comboBox.isEnabled() ? TEXT_PRIMARY : TEXT_MUTED);
                    lbl.setOpaque(false);
                } else {
                    lbl.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                    lbl.setOpaque(true);
                    if (isSelected) {
                        lbl.setBackground(SELECTION_BG);
                        lbl.setForeground(PRIMARY);
                    } else {
                        lbl.setBackground(BG_CARD);
                        lbl.setForeground(TEXT_PRIMARY);
                    }
                }
                return lbl;
            }
        });

        comboBox.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                comboBox.setBorder(new RoundedComboBorder(PRIMARY, 8));
            }

            @Override
            public void focusLost(FocusEvent e) {
                comboBox.setBorder(new RoundedComboBorder(BORDER, 8));
            }
        });
    }

    public static JButton createMenuDropdownButton(String text) {
        final boolean[] hovered = new boolean[] { false };
        final JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Color fill = hovered[0] ? SELECTION_BG : BG_SUBTLE;
                Color stroke = hovered[0] ? PRIMARY : BORDER;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w, h, 8, 8);
                g2.setColor(stroke);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        Icon chevronIcon = new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = x + getIconWidth() / 2;
                int cy = y + getIconHeight() / 2;
                g2.setColor(hovered[0] ? PRIMARY : TEXT_SECONDARY);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D chevron = new Path2D.Float();
                chevron.moveTo(cx - 3.5, cy - 1.5);
                chevron.lineTo(cx, cy + 2);
                chevron.lineTo(cx + 3.5, cy - 1.5);
                g2.draw(chevron);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 10;
            }

            @Override
            public int getIconHeight() {
                return 10;
            }
        };
        button.setIcon(chevronIcon);
        button.setHorizontalTextPosition(SwingConstants.LEFT);
        button.setIconTextGap(8);
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(TEXT_PRIMARY);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered[0] = true;
                button.setForeground(PRIMARY);
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered[0] = false;
                button.setForeground(TEXT_PRIMARY);
                button.repaint();
            }
        });
        return button;
    }

    public static void stylePopupMenu(JPopupMenu popup) {
        popup.setBackground(BG_CARD);
        popup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
    }

    public static JMenuItem createPopupMenuItem(String label, ActionListener listener) {
        JMenuItem item = new JMenuItem(label);
        item.setFont(FONT_BODY);
        item.setForeground(TEXT_PRIMARY);
        item.setBackground(BG_CARD);
        item.setOpaque(false);
        item.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 24));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        item.setUI(new BasicMenuItemUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                selectionForeground = TEXT_PRIMARY;
                selectionBackground = SELECTION_BG;
            }
            @Override
            protected void paintBackground(Graphics g, JMenuItem menuItem, Color bgColor) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = menuItem.isArmed() || menuItem.isSelected();
                g2.setColor(active ? SELECTION_BG : BG_CARD);
                g2.fillRoundRect(0, 0, menuItem.getWidth(), menuItem.getHeight(), 6, 6);
                g2.dispose();
            }
        });
        item.addActionListener(listener);
        return item;
    }

    public static JSeparator createPopupSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setBackground(BG_CARD);
        sep.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        return sep;
    }

    private static class RoundedComboBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        RoundedComboBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 4, 2, 4);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(2, 4, 2, 4);
            return insets;
        }
    }

    public static void styleProgressBar(JProgressBar bar, final Color fillColor) {
        bar.setFont(FONT_BUTTON);
        bar.setForeground(fillColor);
        bar.setBackground(NOT_STARTED);
        bar.setBorderPainted(false);
        bar.setOpaque(false);
        bar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                int arc = Math.min(h, 12);

                g2.setColor(bar.getBackground());
                g2.fillRoundRect(0, 0, w, h, arc, arc);

                int fillWidth = (int) Math.round(w * bar.getPercentComplete());
                if (fillWidth > 0) {
                    g2.setColor(bar.getForeground());
                    g2.fillRoundRect(0, 0, Math.max(fillWidth, arc), h, arc, arc);
                }

                if (bar.isStringPainted() && bar.getString() != null) {
                    g2.setFont(bar.getFont());
                    String text = bar.getString();
                    int textWidth = g2.getFontMetrics().stringWidth(text);
                    int textX = (w - textWidth) / 2;
                    int textY = (h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                    g2.setColor(TEXT_PRIMARY);
                    g2.drawString(text, textX, textY);
                }
                g2.dispose();
            }
        });
    }

    public static DefaultTableCellRenderer createStatusBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                String text = val == null ? "" : val.toString();
                lbl.setFont(FONT_BUTTON);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

                if ("Selesai".equalsIgnoreCase(text)) {
                    lbl.setBackground(SUCCESS_BG);
                    lbl.setForeground(SUCCESS);
                } else if ("Terlambat".equalsIgnoreCase(text) || "Tinggi".equalsIgnoreCase(text)) {
                    lbl.setBackground(DANGER_BG);
                    lbl.setForeground(DANGER);
                } else if ("Proses".equalsIgnoreCase(text) || "Sedang".equalsIgnoreCase(text)) {
                    lbl.setBackground(WARNING_BG);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(NOT_STARTED);
                    lbl.setForeground(TEXT_SECONDARY);
                }
                return lbl;
            }
        };
    }
}
