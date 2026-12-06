import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Modern analytics dashboard displaying class KPI summary cards,
 * grade distribution chart, and top student leaderboard.
 */
public final class Dashboard extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient StudentManager studentManager;
    private final transient Runnable onNavigateToAddStudent;
    private final transient Consumer<Student> onViewStudentReport;
    private final transient Runnable onDataChanged;

    private StatCard cardTotalStudents;
    private StatCard cardClassAverage;
    private StatCard cardHighestAverage;
    private StatCard cardLowestAverage;
    private StatCard cardPassedStudents;
    private StatCard cardFailedStudents;

    private GradeChartPanel gradeChartPanel;
    private DefaultTableModel overviewTableModel;
    private JTable overviewTable;
    private final ArrayList<Student> displayedStudents = new ArrayList<>();

    public Dashboard(
            StudentManager studentManager,
            Runnable onNavigateToAddStudent,
            Consumer<Student> onViewStudentReport,
            Runnable onDataChanged) {
        this.studentManager = studentManager;
        this.onNavigateToAddStudent = onNavigateToAddStudent;
        this.onViewStudentReport = onViewStudentReport;
        this.onDataChanged = onDataChanged;

        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        // 1. KPI Summary Cards (3 x 2 Grid)
        JPanel kpiGrid = new JPanel(new GridLayout(2, 3, 16, 16));
        kpiGrid.setOpaque(false);

        cardTotalStudents = new StatCard("TOTAL STUDENTS", "0", "Registered in system", UITheme.PRIMARY, UITheme.PRIMARY_SOFT, "ALL");
        cardClassAverage = new StatCard("CLASS AVERAGE", "0.0%", "No records yet", UITheme.INFO, UITheme.INFO_SOFT, "AVG");
        cardHighestAverage = new StatCard("HIGHEST AVERAGE", "0.0%", "-", UITheme.SUCCESS, UITheme.SUCCESS_SOFT, "TOP");
        cardLowestAverage = new StatCard("LOWEST AVERAGE", "0.0%", "-", UITheme.WARNING, UITheme.WARNING_SOFT, "MIN");
        cardPassedStudents = new StatCard("PASSED STUDENTS", "0", "0% pass rate", UITheme.SUCCESS, UITheme.SUCCESS_SOFT, "PASS");
        cardFailedStudents = new StatCard("FAILED STUDENTS", "0", "0% fail rate", UITheme.DANGER, UITheme.DANGER_SOFT, "FAIL");

        kpiGrid.add(cardTotalStudents);
        kpiGrid.add(cardClassAverage);
        kpiGrid.add(cardHighestAverage);
        kpiGrid.add(cardLowestAverage);
        kpiGrid.add(cardPassedStudents);
        kpiGrid.add(cardFailedStudents);

        add(kpiGrid, BorderLayout.NORTH);

        // 2. Bottom Split Section: Grade Distribution (Left) + Student Leaderboard (Right)
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Left: Grade Distribution Card
        gbc.gridx = 0;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, 16);
        bottomPanel.add(createChartCard(), gbc);

        // Right: Leaderboard Table Card
        gbc.gridx = 1;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 0);
        bottomPanel.add(createLeaderboardCard(), gbc);

        add(bottomPanel, BorderLayout.CENTER);
    }

    private JPanel createChartCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Grade Distribution");
        title.setFont(UITheme.FONT_SECTION);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Breakdown across all registered students");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        card.add(header, BorderLayout.NORTH);

        gradeChartPanel = new GradeChartPanel();
        card.add(gradeChartPanel, BorderLayout.CENTER);

        // Grading scale legend footer
        JLabel scaleNote = new JLabel("Scale:  A+ (90-100)   A (80-89)   B (70-79)   C (60-69)   D (40-59)   F (<40)");
        scaleNote.setFont(UITheme.FONT_SMALL);
        scaleNote.setForeground(UITheme.TEXT_MUTED);
        scaleNote.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
            BorderFactory.createEmptyBorder(10, 0, 0, 0)
        ));
        card.add(scaleNote, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createLeaderboardCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Class Performance Overview");
        title.setFont(UITheme.FONT_SECTION);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Sorted by average score (double-click a row to open full report)");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));

        UITheme.ModernButton btnSample = new UITheme.ModernButton("Load Sample Data", UITheme.ModernButton.Variant.SECONDARY);
        btnSample.addActionListener(e -> handleLoadSampleData());

        UITheme.ModernButton btnAdd = new UITheme.ModernButton("+ Add Student", UITheme.ModernButton.Variant.PRIMARY);
        btnAdd.addActionListener(e -> {
            if (onNavigateToAddStudent != null) {
                onNavigateToAddStudent.run();
            }
        });

        actions.add(btnSample);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(btnAdd);
        header.add(actions, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Name", "Subjects", "Average", "Grade", "Status"};
        overviewTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        overviewTable = new JTable(overviewTableModel);
        UITheme.styleTable(overviewTable);
        overviewTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        overviewTable.getColumnModel().getColumn(0).setPreferredWidth(95);
        overviewTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        overviewTable.getColumnModel().getColumn(2).setPreferredWidth(75);
        overviewTable.getColumnModel().getColumn(3).setPreferredWidth(85);
        overviewTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        overviewTable.getColumnModel().getColumn(5).setPreferredWidth(90);

        overviewTable.getColumnModel().getColumn(4).setCellRenderer(new UITheme.GradeBadgeRenderer());
        overviewTable.getColumnModel().getColumn(5).setCellRenderer(new UITheme.StatusBadgeRenderer());

        overviewTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = overviewTable.getSelectedRow();
                    if (row >= 0 && row < displayedStudents.size() && onViewStudentReport != null) {
                        onViewStudentReport.accept(displayedStudents.get(row));
                    }
                }
            }
        });

        card.add(UITheme.createStyledScrollPane(overviewTable), BorderLayout.CENTER);
        return card;
    }

    private void handleLoadSampleData() {
        int added = studentManager.loadSampleData();
        if (added > 0) {
            if (onDataChanged != null) {
                onDataChanged.run();
            } else {
                refreshData();
            }
            JOptionPane.showMessageDialog(
                this,
                added + " sample student records have been added and saved.",
                "Sample Data Loaded",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "All sample student IDs (STU-101 to STU-106) already exist.",
                "Sample Data",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    /**
     * Recomputes all dashboard KPIs, charts, and leaderboard rows from StudentManager.
     */
    public final void refreshData() {
        ArrayList<Student> students = studentManager.getAllStudents();
        int total = students.size();

        double classAvg = GradeCalculator.calculateClassAverage(students);
        Student topStudent = GradeCalculator.findTopStudent(students);
        Student lowStudent = GradeCalculator.findLowestAverageStudent(students);
        int passed = GradeCalculator.countPassedStudents(students);
        int failed = GradeCalculator.countFailedStudents(students);

        cardTotalStudents.setValue(String.valueOf(total));
        cardTotalStudents.setSubtitle(total == 1 ? "1 active student record" : total + " active student records");

        cardClassAverage.setValue(String.format("%.1f%%", classAvg));
        cardClassAverage.setSubtitle(total == 0
            ? "Add students to compute average"
            : "Class grade equivalent: " + GradeCalculator.assignGrade(classAvg));

        if (topStudent != null) {
            cardHighestAverage.setValue(String.format("%.1f%%", topStudent.getAveragePercentage()));
            cardHighestAverage.setSubtitle(topStudent.getName() + " (" + topStudent.getStudentId() + ")");
        } else {
            cardHighestAverage.setValue("0.0%");
            cardHighestAverage.setSubtitle("No records available");
        }

        if (lowStudent != null) {
            cardLowestAverage.setValue(String.format("%.1f%%", lowStudent.getAveragePercentage()));
            cardLowestAverage.setSubtitle(lowStudent.getName() + " (" + lowStudent.getStudentId() + ")");
        } else {
            cardLowestAverage.setValue("0.0%");
            cardLowestAverage.setSubtitle("No records available");
        }

        double passRate = total > 0 ? (passed * 100.0 / total) : 0.0;
        double failRate = total > 0 ? (failed * 100.0 / total) : 0.0;

        cardPassedStudents.setValue(String.valueOf(passed));
        cardPassedStudents.setSubtitle(String.format("%.1f%% pass rate (>= 40%%)", passRate));

        cardFailedStudents.setValue(String.valueOf(failed));
        cardFailedStudents.setSubtitle(String.format("%.1f%% fail rate (< 40%%)", failRate));

        gradeChartPanel.setCounts(GradeCalculator.getGradeDistribution(students), total);

        // Update sorted leaderboard table
        displayedStudents.clear();
        displayedStudents.addAll(students);
        displayedStudents.sort(Comparator.comparingDouble(Student::getAveragePercentage).reversed());

        overviewTableModel.setRowCount(0);
        for (Student s : displayedStudents) {
            overviewTableModel.addRow(new Object[]{
                s.getStudentId(),
                s.getName(),
                s.getSubjectCount(),
                String.format("%.2f%%", s.getAveragePercentage()),
                s.getFinalGrade(),
                s.isPassed() ? "PASSED" : "FAILED"
            });
        }
    }

    /**
     * Reusable KPI Dashboard Card component.
     */
    private static final class StatCard extends UITheme.RoundedPanel {
        private static final long serialVersionUID = 1L;
        private final JLabel valueLabel;
        private final JLabel subtitleLabel;

        StatCard(String title, String initialValue, String initialSubtitle, Color accentColor, Color softBg, String tag) {
            setLayout(new BorderLayout(0, 8));
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(UITheme.FONT_SMALL_BOLD);
            titleLabel.setForeground(UITheme.TEXT_MUTED);
            topRow.add(titleLabel, BorderLayout.WEST);

            JLabel badge = new JLabel(tag, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(softBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 11));
            badge.setForeground(accentColor);
            badge.setPreferredSize(new Dimension(46, 22));
            topRow.add(badge, BorderLayout.EAST);

            valueLabel = new JLabel(initialValue);
            valueLabel.setFont(UITheme.FONT_CARD_VALUE);
            valueLabel.setForeground(UITheme.TEXT_PRIMARY);

            subtitleLabel = new JLabel(initialSubtitle);
            subtitleLabel.setFont(UITheme.FONT_SMALL);
            subtitleLabel.setForeground(UITheme.TEXT_SECONDARY);

            add(topRow, BorderLayout.NORTH);
            add(valueLabel, BorderLayout.CENTER);
            add(subtitleLabel, BorderLayout.SOUTH);
        }

        void setValue(String text) {
            valueLabel.setText(text);
        }

        void setSubtitle(String text) {
            subtitleLabel.setText(text);
        }
    }

    /**
     * Custom Java2D horizontal bar chart visualizing A+ to F grade counts.
     */
    private static final class GradeChartPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final String[] labels = {"A+", "A", "B", "C", "D", "F"};
        private final Color[] colors = {
            UITheme.SUCCESS,
            new Color(34, 197, 94),
            UITheme.PRIMARY,
            UITheme.INFO,
            UITheme.WARNING,
            UITheme.DANGER
        };
        private int[] counts = new int[6];
        private int totalStudents = 0;

        GradeChartPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 220));
        }

        void setCounts(int[] counts, int totalStudents) {
            this.counts = counts != null ? counts : new int[6];
            this.totalStudents = totalStudents;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (totalStudents == 0) {
                g2.setColor(UITheme.TEXT_MUTED);
                g2.setFont(UITheme.FONT_BODY);
                String msg = "No student data yet. Add students to view distribution.";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
                g2.dispose();
                return;
            }

            int maxCount = 1;
            for (int c : counts) {
                if (c > maxCount) {
                    maxCount = c;
                }
            }

            int rowCount = labels.length;
            int topPad = 6;
            int bottomPad = 6;
            int availH = Math.max(120, h - topPad - bottomPad);
            int rowH = availH / rowCount;
            int barHeight = Math.min(22, Math.max(12, rowH - 14));
            int labelW = 34;
            int rightTextW = 68;
            int barStartX = labelW + 8;
            int maxBarW = Math.max(40, w - barStartX - rightTextW);

            for (int i = 0; i < rowCount; i++) {
                int centerY = topPad + i * rowH + rowH / 2;
                int barY = centerY - barHeight / 2;

                // Grade label
                g2.setFont(UITheme.FONT_BODY_BOLD);
                g2.setColor(UITheme.TEXT_PRIMARY);
                g2.drawString(labels[i], 4, centerY + 5);

                // Background track
                g2.setColor(new Color(241, 245, 249));
                g2.fillRoundRect(barStartX, barY, maxBarW, barHeight, 10, 10);

                // Filled bar
                if (counts[i] > 0) {
                    int fillW = (int) Math.round((counts[i] * 1.0 / maxCount) * maxBarW);
                    fillW = Math.max(14, fillW);
                    g2.setColor(colors[i]);
                    g2.fillRoundRect(barStartX, barY, fillW, barHeight, 10, 10);
                }

                // Count and percentage label
                double pct = (counts[i] * 100.0) / totalStudents;
                String stat = String.format("%d (%.0f%%)", counts[i], pct);
                g2.setFont(UITheme.FONT_SMALL_BOLD);
                g2.setColor(UITheme.TEXT_SECONDARY);
                g2.drawString(stat, barStartX + maxBarW + 10, centerY + 4);
            }

            g2.dispose();
        }
    }
}
