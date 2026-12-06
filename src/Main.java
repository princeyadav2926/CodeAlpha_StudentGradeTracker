import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point and main responsive desktop window for the
 * Student Grade Tracker (CodeAlpha Java Programming Internship).
 */
public final class Main extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String VIEW_DASHBOARD = "DASHBOARD";
    private static final String VIEW_STUDENTS = "STUDENTS";
    private static final String VIEW_REPORTS = "REPORTS";

    private final transient StudentManager studentManager;

    private CardLayout cardLayout;
    private JPanel contentContainer;

    private Dashboard dashboardPanel;
    private StudentForm studentFormPanel;
    private ReportPanel reportPanel;

    private UITheme.SidebarNavButton navDashboard;
    private UITheme.SidebarNavButton navStudents;
    private UITheme.SidebarNavButton navReports;

    private JLabel headerTitle;
    private JLabel headerSubtitle;
    private JLabel headerStudentCount;

    public Main() {
        this.studentManager = new StudentManager();
        initFrame();
        initLayout();
        navigateTo(VIEW_DASHBOARD);

        String warning = studentManager.getLastLoadWarning();
        if (warning != null) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                this,
                warning,
                "Data Load Notice",
                JOptionPane.WARNING_MESSAGE
            ));
        }
    }

    private void initFrame() {
        setTitle("GradeTrack Pro — Student Grade Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 780);
        setMinimumSize(new Dimension(1020, 660));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void initLayout() {
        add(createSidebar(), BorderLayout.WEST);

        JPanel rightWorkspace = new JPanel(new BorderLayout());
        rightWorkspace.setBackground(UITheme.BG_APP);
        rightWorkspace.add(createHeaderBar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setBackground(UITheme.BG_APP);

        dashboardPanel = new Dashboard(
            studentManager,
            () -> {
                navigateTo(VIEW_STUDENTS);
                studentFormPanel.focusAddForm();
            },
            this::openReportForStudent,
            this::refreshAllPanels
        );

        studentFormPanel = new StudentForm(
            studentManager,
            this::refreshAllPanels,
            this::openReportForStudent
        );

        reportPanel = new ReportPanel(studentManager);

        contentContainer.add(dashboardPanel, VIEW_DASHBOARD);
        contentContainer.add(studentFormPanel, VIEW_STUDENTS);
        contentContainer.add(reportPanel, VIEW_REPORTS);

        rightWorkspace.add(contentContainer, BorderLayout.CENTER);
        add(rightWorkspace, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 16, 20, 16));

        // Top Branding
        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setBorder(BorderFactory.createEmptyBorder(0, 6, 24, 6));

        JLabel appTitle = new JLabel("GradeTrack Pro");
        appTitle.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 20));
        appTitle.setForeground(Color.WHITE);

        JLabel appTag = new JLabel("Student Grade Management");
        appTag.setFont(UITheme.FONT_SMALL);
        appTag.setForeground(new Color(148, 163, 184));

        brandBox.add(appTitle);
        brandBox.add(Box.createVerticalStrut(3));
        brandBox.add(appTag);

        // Navigation Items
        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));

        JLabel menuLabel = new JLabel("NAVIGATION");
        menuLabel.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 11));
        menuLabel.setForeground(new Color(148, 163, 184));
        menuLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 0));
        menuLabel.setAlignmentX(LEFT_ALIGNMENT);
        navPanel.add(menuLabel);

        navDashboard = new UITheme.SidebarNavButton("Dashboard Overview");
        navDashboard.addActionListener(e -> navigateTo(VIEW_DASHBOARD));

        navStudents = new UITheme.SidebarNavButton("Manage Students");
        navStudents.addActionListener(e -> navigateTo(VIEW_STUDENTS));

        navReports = new UITheme.SidebarNavButton("Student Reports");
        navReports.addActionListener(e -> navigateTo(VIEW_REPORTS));

        navPanel.add(navDashboard);
        navPanel.add(Box.createVerticalStrut(6));
        navPanel.add(navStudents);
        navPanel.add(Box.createVerticalStrut(6));
        navPanel.add(navReports);

        JPanel topGroup = new JPanel(new BorderLayout());
        topGroup.setOpaque(false);
        topGroup.add(brandBox, BorderLayout.NORTH);
        topGroup.add(navPanel, BorderLayout.CENTER);
        sidebar.add(topGroup, BorderLayout.NORTH);

        // Bottom Grading Reference & Reset Card
        JPanel bottomBox = new JPanel();
        bottomBox.setOpaque(false);
        bottomBox.setLayout(new BoxLayout(bottomBox, BoxLayout.Y_AXIS));

        UITheme.RoundedPanel scaleCard = new UITheme.RoundedPanel(
            12,
            new Color(30, 52, 98),
            new Color(51, 78, 132)
        );
        scaleCard.setLayout(new BoxLayout(scaleCard, BoxLayout.Y_AXIS));
        scaleCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        scaleCard.setAlignmentX(LEFT_ALIGNMENT);
        scaleCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));

        JLabel scaleHeading = new JLabel("GRADING SCALE");
        scaleHeading.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 11));
        scaleHeading.setForeground(new Color(147, 197, 253));
        scaleHeading.setAlignmentX(LEFT_ALIGNMENT);

        scaleCard.add(scaleHeading);
        scaleCard.add(Box.createVerticalStrut(6));
        scaleCard.add(createScaleLine("A+ : 90 - 100", "A  : 80 - 89"));
        scaleCard.add(createScaleLine("B  : 70 - 79", "C  : 60 - 69"));
        scaleCard.add(createScaleLine("D  : 40 - 59", "F  : Below 40"));

        JLabel storageNote = new JLabel("Auto-saved: " + studentManager.getStorageFilePath());
        storageNote.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 11));
        storageNote.setForeground(new Color(148, 163, 184));
        storageNote.setBorder(BorderFactory.createEmptyBorder(10, 4, 8, 4));
        storageNote.setAlignmentX(LEFT_ALIGNMENT);

        UITheme.ModernButton btnClearAll = new UITheme.ModernButton("Clear All Records", UITheme.ModernButton.Variant.DANGER);
        btnClearAll.setAlignmentX(LEFT_ALIGNMENT);
        btnClearAll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnClearAll.addActionListener(e -> handleClearAllRecords());

        bottomBox.add(scaleCard);
        bottomBox.add(storageNote);
        bottomBox.add(btnClearAll);
        sidebar.add(bottomBox, BorderLayout.SOUTH);

        return sidebar;
    }

    private JLabel createScaleLine(String left, String right) {
        JLabel lbl = new JLabel(String.format("%-14s %s", left, right));
        lbl.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        lbl.setForeground(new Color(226, 232, 240));
        lbl.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private JPanel createHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 68));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
            BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        headerTitle = new JLabel("Dashboard Overview");
        headerTitle.setFont(UITheme.FONT_PAGE_TITLE);
        headerTitle.setForeground(UITheme.TEXT_PRIMARY);

        headerSubtitle = new JLabel("Real-time class analytics, grade distribution, and performance summary");
        headerSubtitle.setFont(UITheme.FONT_SMALL);
        headerSubtitle.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(headerTitle);
        titleBox.add(headerSubtitle);
        header.add(titleBox, BorderLayout.WEST);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightBox.setOpaque(false);

        headerStudentCount = new JLabel("0 Students");
        headerStudentCount.setFont(UITheme.FONT_SMALL_BOLD);
        headerStudentCount.setForeground(UITheme.PRIMARY);
        headerStudentCount.setOpaque(true);
        headerStudentCount.setBackground(UITheme.PRIMARY_SOFT);
        headerStudentCount.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PRIMARY_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        UITheme.ModernButton btnQuickAdd = new UITheme.ModernButton("+ Add Student", UITheme.ModernButton.Variant.PRIMARY);
        btnQuickAdd.addActionListener(e -> {
            navigateTo(VIEW_STUDENTS);
            studentFormPanel.focusAddForm();
        });

        rightBox.add(headerStudentCount);
        rightBox.add(btnQuickAdd);
        header.add(rightBox, BorderLayout.EAST);

        return header;
    }

    private void navigateTo(String view) {
        navDashboard.setActive(VIEW_DASHBOARD.equals(view));
        navStudents.setActive(VIEW_STUDENTS.equals(view));
        navReports.setActive(VIEW_REPORTS.equals(view));

        if (VIEW_DASHBOARD.equals(view)) {
            headerTitle.setText("Dashboard Overview");
            headerSubtitle.setText("Real-time class analytics, grade distribution, and performance summary");
            dashboardPanel.refreshData();
        } else if (VIEW_STUDENTS.equals(view)) {
            headerTitle.setText("Manage Students");
            headerSubtitle.setText("Add, search, update, and remove student academic records");
            studentFormPanel.refreshStudentTable();
        } else if (VIEW_REPORTS.equals(view)) {
            headerTitle.setText("Student Academic Reports");
            headerSubtitle.setText("Detailed subject breakdown, final grades, and exportable transcripts");
            reportPanel.refreshData();
        }

        updateHeaderCount();
        cardLayout.show(contentContainer, view);
    }

    private void openReportForStudent(Student student) {
        navigateTo(VIEW_REPORTS);
        reportPanel.selectStudent(student);
    }

    private void refreshAllPanels() {
        dashboardPanel.refreshData();
        studentFormPanel.refreshStudentTable();
        reportPanel.refreshData();
        updateHeaderCount();
    }

    private void updateHeaderCount() {
        int count = studentManager.getStudentCount();
        headerStudentCount.setText(count + (count == 1 ? " Student" : " Students"));
    }

    private void handleClearAllRecords() {
        if (studentManager.getStudentCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "There are no student records to clear.",
                "Empty Records",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Delete ALL " + studentManager.getStudentCount() + " student records permanently?",
            "Confirm Clear All",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            studentManager.clearAllStudents();
            studentFormPanel.resetFormToAddMode();
            refreshAllPanels();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel
        }

        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            app.setVisible(true);
        });
    }
}
