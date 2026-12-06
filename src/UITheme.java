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
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Centralized UI/UX design system and custom Swing components providing
 * a modern white-and-blue Student Management Dashboard aesthetic.
 */
public final class UITheme {

    // Core Palette (Clean White & Blue)
    public static final Color BG_APP = new Color(244, 247, 252);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_SUBTLE = new Color(248, 250, 252);

    public static final Color BG_SIDEBAR = new Color(20, 38, 76);
    public static final Color BG_SIDEBAR_HOVER = new Color(30, 56, 108);
    public static final Color BG_SIDEBAR_ACTIVE = new Color(37, 99, 235);

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    public static final Color PRIMARY_SOFT = new Color(239, 246, 255);
    public static final Color PRIMARY_BORDER = new Color(191, 219, 254);

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color ROW_ALT = new Color(248, 250, 252);
    public static final Color ROW_SELECTED = new Color(219, 234, 254);

    // Semantic Colors
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color SUCCESS_SOFT = new Color(220, 252, 231);

    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color WARNING_SOFT = new Color(254, 243, 199);

    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_SOFT = new Color(254, 226, 226);

    public static final Color INFO = new Color(2, 132, 199);
    public static final Color INFO_SOFT = new Color(224, 242, 254);

    // Typography
    public static final String FONT_FAMILY = resolveFontFamily();
    public static final Font FONT_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_CARD_VALUE = new Font(FONT_FAMILY, Font.BOLD, 26);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private UITheme() {
    }

    private static String resolveFontFamily() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return "Segoe UI";
        } else if (os.contains("mac")) {
            return "SF Pro Text";
        }
        return "SansSerif";
    }

    /**
     * Rounded card panel with optional subtle border and crisp anti-aliased edges.
     */
    public static class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int arc;
        private Color borderColor;

        public RoundedPanel() {
            this(14, BG_CARD, BORDER);
        }

        @SuppressWarnings("this-escape")
        public RoundedPanel(int arc, Color background, Color borderColor) {
            this.arc = arc;
            this.borderColor = borderColor;
            setOpaque(false);
            setBackground(background);
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1.0, h - 1.0, arc, arc));

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, arc, arc));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Modern flat rounded button with hover state and clean color variants.
     */
    public static final class ModernButton extends JButton {
        private static final long serialVersionUID = 1L;
        private Color baseColor;
        private Color hoverColor;
        private Color borderColor;
        private boolean hovered = false;
        private final int arc = 10;

        public enum Variant {
            PRIMARY, SECONDARY, SUCCESS, DANGER, GHOST
        }

        public ModernButton(String text, Variant variant) {
            super(text);
            setFont(FONT_BODY_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 16, 8, 16));
            applyVariant(variant);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public final void applyVariant(Variant variant) {
            switch (variant) {
                case PRIMARY:
                    baseColor = PRIMARY;
                    hoverColor = PRIMARY_HOVER;
                    borderColor = null;
                    setForeground(Color.WHITE);
                    break;
                case SUCCESS:
                    baseColor = SUCCESS;
                    hoverColor = new Color(21, 128, 61);
                    borderColor = null;
                    setForeground(Color.WHITE);
                    break;
                case DANGER:
                    baseColor = DANGER;
                    hoverColor = new Color(185, 28, 28);
                    borderColor = null;
                    setForeground(Color.WHITE);
                    break;
                case GHOST:
                    baseColor = new Color(248, 250, 252);
                    hoverColor = new Color(226, 232, 240);
                    borderColor = BORDER;
                    setForeground(TEXT_SECONDARY);
                    break;
                case SECONDARY:
                default:
                    baseColor = PRIMARY_SOFT;
                    hoverColor = new Color(219, 234, 254);
                    borderColor = PRIMARY_BORDER;
                    setForeground(PRIMARY);
                    break;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = !isEnabled()
                ? new Color(226, 232, 240)
                : (hovered ? hoverColor : baseColor);

            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1.0, getHeight() - 1.0, arc, arc));

            if (borderColor != null && isEnabled()) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, arc, arc));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Sidebar navigation item with active highlight pill and hover feedback.
     */
    public static final class SidebarNavButton extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean active = false;
        private boolean hovered = false;

        public SidebarNavButton(String text) {
            super(text);
            setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
            setForeground(new Color(203, 213, 225));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(BG_SIDEBAR_ACTIVE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            } else if (hovered) {
                g2.setColor(BG_SIDEBAR_HOVER);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Creates a cleanly padded JTextField with focus border highlighting.
     */
    public static JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setCaretColor(PRIMARY);

        Border normalBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        );
        Border focusBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY, 2, true),
            BorderFactory.createEmptyBorder(6, 9, 6, 9)
        );

        field.setBorder(normalBorder);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normalBorder);
            }
        });
        return field;
    }

    /**
     * Wraps a table inside a clean, border-styled JScrollPane.
     */
    public static JScrollPane createStyledScrollPane(Component view) {
        JScrollPane scrollPane = new JScrollPane(view);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    /**
     * Applies consistent modern styling to a JTable.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(38);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(BG_SUBTLE);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, defaultRenderer);
    }

    /**
     * Returns semantic color pair [foreground, background] for a letter grade.
     */
    public static Color[] getGradeColors(String grade) {
        if ("A+".equals(grade) || "A".equals(grade)) {
            return new Color[]{SUCCESS, SUCCESS_SOFT};
        } else if ("B".equals(grade)) {
            return new Color[]{PRIMARY, PRIMARY_SOFT};
        } else if ("C".equals(grade)) {
            return new Color[]{INFO, INFO_SOFT};
        } else if ("D".equals(grade)) {
            return new Color[]{WARNING, WARNING_SOFT};
        }
        return new Color[]{DANGER, DANGER_SOFT};
    }

    /**
     * Renders letter grades (A+, A, B, C, D, F) as centered colored pill badges.
     */
    public static class GradeBadgeRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String grade = value != null ? value.toString() : "-";
            Color[] palette = getGradeColors(grade);

            JPanel wrapper = new JPanel(new java.awt.GridBagLayout());
            wrapper.setBackground(isSelected ? ROW_SELECTED : (row % 2 == 0 ? Color.WHITE : ROW_ALT));

            JLabel pill = new JLabel(grade, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(palette[1]);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setFont(FONT_SMALL_BOLD);
            pill.setForeground(palette[0]);
            pill.setPreferredSize(new Dimension(44, 24));
            wrapper.add(pill);
            return wrapper;
        }
    }

    /**
     * Renders PASSED / FAILED status as a centered pill badge.
     */
    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String status = value != null ? value.toString() : "-";
            boolean passed = "PASSED".equalsIgnoreCase(status);
            Color fg = passed ? SUCCESS : DANGER;
            Color bg = passed ? SUCCESS_SOFT : DANGER_SOFT;

            JPanel wrapper = new JPanel(new java.awt.GridBagLayout());
            wrapper.setBackground(isSelected ? ROW_SELECTED : (row % 2 == 0 ? Color.WHITE : ROW_ALT));

            JLabel pill = new JLabel(status, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(bg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setFont(FONT_SMALL_BOLD);
            pill.setForeground(fg);
            pill.setPreferredSize(new Dimension(74, 24));
            wrapper.add(pill);
            return wrapper;
        }
    }

    /**
     * Renders a horizontal percentage progress bar inside a JTable cell.
     */
    public static class ScoreBarRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            double score = 0.0;
            if (value instanceof Number) {
                score = ((Number) value).doubleValue();
            } else if (value != null) {
                try {
                    score = Double.parseDouble(value.toString().replace("%", "").trim());
                } catch (NumberFormatException ignored) {
                }
            }
            final double pct = Math.max(0.0, Math.min(100.0, score));
            final Color barColor = pct >= 80 ? SUCCESS : (pct >= 60 ? PRIMARY : (pct >= 40 ? WARNING : DANGER));

            JPanel cell = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int padX = 12;
                    int barH = 10;
                    int barW = Math.max(20, getWidth() - padX * 2);
                    int y = (getHeight() - barH) / 2;

                    g2.setColor(new Color(226, 232, 240));
                    g2.fillRoundRect(padX, y, barW, barH, 8, 8);

                    int fillW = (int) Math.round(barW * (pct / 100.0));
                    if (fillW > 0) {
                        g2.setColor(barColor);
                        g2.fillRoundRect(padX, y, Math.max(8, fillW), barH, 8, 8);
                    }
                    g2.dispose();
                }
            };
            cell.setBackground(isSelected ? ROW_SELECTED : (row % 2 == 0 ? Color.WHITE : ROW_ALT));
            return cell;
        }
    }
}
