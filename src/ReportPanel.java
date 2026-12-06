import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Generates and displays comprehensive individual student academic reports,
 * including subject-wise marks, visual progress bars, summary metrics, and text export.
 */
public final class ReportPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private final transient StudentManager studentManager;

    private JComboBox<Student> studentSelector;
    private JLabel lblStudentName;
    private JLabel lblStudentMeta;
    private JLabel lblGradeBadge;
    private JLabel lblStatusBadge;

    private MetricTile tileTotal;
    private MetricTile tileAverage;
    private MetricTile tileHighest;
    private MetricTile tileLowest;

    private DefaultTableModel subjectTableModel;
    private JTextArea txtReportPreview;
    private Student currentStudent;
    private boolean updatingCombo = false;

    public ReportPanel(StudentManager studentManager) {
        this.studentManager = studentManager;
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        // 1. Top Control Bar (Student Selector + Export/Print Actions)
        UITheme.RoundedPanel controlBar = new UITheme.RoundedPanel();
        controlBar.setLayout(new BorderLayout(12, 0));
        controlBar.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel leftSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftSelector.setOpaque(false);

        JLabel selectLabel = new JLabel("Select Student:");
        selectLabel.setFont(UITheme.FONT_BODY_BOLD);
        selectLabel.setForeground(UITheme.TEXT_PRIMARY);

        studentSelector = new JComboBox<>();
        studentSelector.setFont(UITheme.FONT_BODY);
        studentSelector.setPreferredSize(new Dimension(280, 36));
        studentSelector.setBackground(Color.WHITE);
        studentSelector.addActionListener(e -> {
            if (!updatingCombo) {
                Student selected = (Student) studentSelector.getSelectedItem();
                displayStudent(selected);
            }
        });

        leftSelector.add(selectLabel);
        leftSelector.add(studentSelector);
        controlBar.add(leftSelector, BorderLayout.WEST);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        UITheme.ModernButton btnPrint = new UITheme.ModernButton("Print Report", UITheme.ModernButton.Variant.SECONDARY);
        btnPrint.addActionListener(e -> handlePrintReport());

        UITheme.ModernButton btnExport = new UITheme.ModernButton("Export Report (.txt)", UITheme.ModernButton.Variant.PRIMARY);
        btnExport.addActionListener(e -> handleExportReport());

        rightActions.add(btnPrint);
        rightActions.add(btnExport);
        controlBar.add(rightActions, BorderLayout.EAST);

        add(controlBar, BorderLayout.NORTH);

        // 2. Main Report Body: Left Transcript Card + Right Clean Text Preview
        JPanel contentGrid = new JPanel(new GridBagLayout());
        contentGrid.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.60;
        gbc.insets = new Insets(0, 0, 0, 16);
        contentGrid.add(createVisualReportCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.40;
        gbc.insets = new Insets(0, 0, 0, 0);
        contentGrid.add(createTextReportCard(), gbc);

        add(contentGrid, BorderLayout.CENTER);
    }

    private JPanel createVisualReportCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel();
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        // Student Identity Header + Grade & Status Pills
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel identityRow = new JPanel(new BorderLayout(12, 0));
        identityRow.setOpaque(false);

        JPanel infoBox = new JPanel();
        infoBox.setOpaque(false);
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));

        lblStudentName = new JLabel("No Student Selected");
        lblStudentName.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 20));
        lblStudentName.setForeground(UITheme.TEXT_PRIMARY);

        lblStudentMeta = new JLabel("Register a student or select one above to inspect their academic report.");
        lblStudentMeta.setFont(UITheme.FONT_BODY);
        lblStudentMeta.setForeground(UITheme.TEXT_MUTED);

        infoBox.add(lblStudentName);
        infoBox.add(Box.createVerticalStrut(3));
        infoBox.add(lblStudentMeta);
        identityRow.add(infoBox, BorderLayout.WEST);

        JPanel badgesBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        badgesBox.setOpaque(false);

        lblGradeBadge = createPillLabel("GRADE: -", UITheme.PRIMARY, UITheme.PRIMARY_SOFT, 100);
        lblStatusBadge = createPillLabel("NO DATA", UITheme.TEXT_MUTED, UITheme.BG_SUBTLE, 90);

        badgesBox.add(lblGradeBadge);
        badgesBox.add(lblStatusBadge);
        identityRow.add(badgesBox, BorderLayout.EAST);

        topSection.add(identityRow);
        topSection.add(Box.createVerticalStrut(14));

        // 4 Summary Tiles
        JPanel metricsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        metricsRow.setOpaque(false);

        tileTotal = new MetricTile("TOTAL MARKS", "0 / 0");
        tileAverage = new MetricTile("AVERAGE %", "0.00%");
        tileHighest = new MetricTile("HIGHEST MARK", "-");
        tileLowest = new MetricTile("LOWEST MARK", "-");

        metricsRow.add(tileTotal);
        metricsRow.add(tileAverage);
        metricsRow.add(tileHighest);
        metricsRow.add(tileLowest);

        topSection.add(metricsRow);
        card.add(topSection, BorderLayout.NORTH);

        // Subject-by-Subject Performance Table
        String[] cols = {"Subject", "Marks", "Max", "Performance", "Grade"};
        subjectTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable subjectTable = new JTable(subjectTableModel);
        UITheme.styleTable(subjectTable);
        subjectTable.setRowSelectionAllowed(false);
        subjectTable.getColumnModel().getColumn(0).setPreferredWidth(160);
        subjectTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        subjectTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        subjectTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        subjectTable.getColumnModel().getColumn(4).setPreferredWidth(65);

        subjectTable.getColumnModel().getColumn(3).setCellRenderer(new UITheme.ScoreBarRenderer());
        subjectTable.getColumnModel().getColumn(4).setCellRenderer(new UITheme.GradeBadgeRenderer());

        card.add(UITheme.createStyledScrollPane(subjectTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel createTextReportCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Generated Clean Report");
        title.setFont(UITheme.FONT_SECTION);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Ready-to-export academic transcript summary");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        txtReportPreview = new JTextArea();
        txtReportPreview.setEditable(false);
        txtReportPreview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtReportPreview.setForeground(UITheme.TEXT_PRIMARY);
        txtReportPreview.setBackground(UITheme.BG_SUBTLE);
        txtReportPreview.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = UITheme.createStyledScrollPane(txtReportPreview);
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private JLabel createPillLabel(String text, Color fg, Color bg, int width) {
        JLabel pill = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(UITheme.FONT_SMALL_BOLD);
        pill.setForeground(fg);
        pill.setBackground(bg);
        pill.setOpaque(false);
        pill.setPreferredSize(new Dimension(width, 30));
        return pill;
    }

    /**
     * Refreshes the student dropdown and displays the current or first student.
     */
    public final void refreshData() {
        String previousId = currentStudent != null ? currentStudent.getStudentId() : null;
        ArrayList<Student> students = studentManager.getAllStudents();

        updatingCombo = true;
        DefaultComboBoxModel<Student> model = new DefaultComboBoxModel<>();
        Student matched = null;
        for (Student s : students) {
            model.addElement(s);
            if (previousId != null && s.getStudentId().equalsIgnoreCase(previousId)) {
                matched = s;
            }
        }
        studentSelector.setModel(model);
        if (matched != null) {
            studentSelector.setSelectedItem(matched);
        } else if (!students.isEmpty()) {
            studentSelector.setSelectedIndex(0);
        }
        updatingCombo = false;

        displayStudent((Student) studentSelector.getSelectedItem());
    }

    /**
     * Selects and displays a specific student's report.
     */
    public void selectStudent(Student target) {
        if (target == null) {
            return;
        }
        refreshData();
        updatingCombo = true;
        for (int i = 0; i < studentSelector.getItemCount(); i++) {
            Student item = studentSelector.getItemAt(i);
            if (item.getStudentId().equalsIgnoreCase(target.getStudentId())) {
                studentSelector.setSelectedIndex(i);
                displayStudent(item);
                break;
            }
        }
        updatingCombo = false;
    }

    private void displayStudent(Student student) {
        this.currentStudent = student;
        subjectTableModel.setRowCount(0);

        if (student == null) {
            lblStudentName.setText("No Student Selected");
            lblStudentMeta.setText("Add students in Manage Students to generate academic reports.");
            lblGradeBadge.setText("GRADE: -");
            lblGradeBadge.setForeground(UITheme.TEXT_MUTED);
            lblGradeBadge.setBackground(UITheme.BG_SUBTLE);

            lblStatusBadge.setText("NO DATA");
            lblStatusBadge.setForeground(UITheme.TEXT_MUTED);
            lblStatusBadge.setBackground(UITheme.BG_SUBTLE);

            tileTotal.setValue("0 / 0", "No subjects");
            tileAverage.setValue("0.00%", "Percentage");
            tileHighest.setValue("-", "Best subject");
            tileLowest.setValue("-", "Lowest subject");

            txtReportPreview.setText("No student record selected.");
            return;
        }

        lblStudentName.setText(student.getName());
        lblStudentMeta.setText(
            "Student ID: " + student.getStudentId()
            + "   •   Subjects Enrolled: " + student.getSubjectCount()
        );

        String grade = student.getFinalGrade();
        Color[] gradeColors = UITheme.getGradeColors(grade);
        lblGradeBadge.setText("GRADE: " + grade);
        lblGradeBadge.setForeground(gradeColors[0]);
        lblGradeBadge.setBackground(gradeColors[1]);

        boolean passed = student.isPassed();
        lblStatusBadge.setText(passed ? "PASSED" : "FAILED");
        lblStatusBadge.setForeground(passed ? UITheme.SUCCESS : UITheme.DANGER);
        lblStatusBadge.setBackground(passed ? UITheme.SUCCESS_SOFT : UITheme.DANGER_SOFT);

        tileTotal.setValue(
            String.format("%.1f / %.0f", student.getTotalMarks(), student.getMaxPossibleMarks()),
            student.getSubjectCount() + " subjects"
        );
        tileAverage.setValue(
            String.format("%.2f%%", student.getAveragePercentage()),
            "Final Grade: " + grade
        );
        tileHighest.setValue(
            String.format("%.1f", student.getHighestMark()),
            student.getHighestSubject()
        );
        tileLowest.setValue(
            String.format("%.1f", student.getLowestMark()),
            student.getLowestSubject()
        );

        for (Student.SubjectMark sm : student.getSubjects()) {
            double mark = sm.getMark();
            subjectTableModel.addRow(new Object[]{
                sm.getSubjectName(),
                String.format("%.2f", mark),
                "100",
                mark,
                GradeCalculator.assignGrade(mark)
            });
        }

        txtReportPreview.setText(StudentManager.formatCleanReport(student));
        txtReportPreview.setCaretPosition(0);
    }

    private void handleExportReport() {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a student before exporting a report.",
                "No Student Selected",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser(new File("data"));
        chooser.setDialogTitle("Save Student Report");
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        String safeId = currentStudent.getStudentId().replaceAll("[^a-zA-Z0-9_-]", "_");
        chooser.setSelectedFile(new File("Report_" + safeId + ".txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".txt")) {
                target = new File(target.getParentFile(), target.getName() + ".txt");
            }
            try {
                StudentManager.exportReportToFile(currentStudent, target);
                JOptionPane.showMessageDialog(
                    this,
                    "Report exported successfully to:\n" + target.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Failed to export report: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void handlePrintReport() {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a student before printing a report.",
                "No Student Selected",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        try {
            txtReportPreview.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to print report: " + ex.getMessage(),
                "Print Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Compact metric summary tile used inside the Student Report header.
     */
    private static final class MetricTile extends UITheme.RoundedPanel {
        private static final long serialVersionUID = 1L;
        private final JLabel lblValue;
        private final JLabel lblSub;

        MetricTile(String title, String initialValue) {
            super(10, UITheme.BG_SUBTLE, UITheme.BORDER);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 10));
            lblTitle.setForeground(UITheme.TEXT_MUTED);

            lblValue = new JLabel(initialValue);
            lblValue.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 17));
            lblValue.setForeground(UITheme.TEXT_PRIMARY);

            lblSub = new JLabel("-");
            lblSub.setFont(UITheme.FONT_SMALL);
            lblSub.setForeground(UITheme.TEXT_SECONDARY);

            add(lblTitle);
            add(Box.createVerticalStrut(4));
            add(lblValue);
            add(Box.createVerticalStrut(2));
            add(lblSub);
        }

        void setValue(String value, String sub) {
            lblValue.setText(value);
            lblSub.setText(sub);
        }
    }
}
