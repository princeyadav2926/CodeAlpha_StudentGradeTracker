import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Student management workspace combining an Add/Update Student form (with
 * dynamic
 * subject marks entry) and a searchable, interactive Student Directory table.
 */
public final class StudentForm extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] DEFAULT_SUBJECTS = {
            "Mathematics", "Physics", "Computer Science", "English", "Chemistry"
    };

    private final transient StudentManager studentManager;
    private final transient Runnable onDataChanged;
    private final transient Consumer<Student> onViewReport;

    // Form components
    private JLabel formTitleLabel;
    private JLabel formSubtitleLabel;
    private JTextField txtStudentId;
    private JTextField txtStudentName;
    private DefaultTableModel subjectsTableModel;
    private JTable subjectsTable;
    private JLabel lblLivePreview;
    private JLabel lblFeedback;
    private UITheme.ModernButton btnSave;
    private UITheme.ModernButton btnCancelEdit;

    // Directory components
    private JTextField txtSearch;
    private DefaultTableModel studentsTableModel;
    private JTable studentsTable;
    private final ArrayList<Student> visibleStudents = new ArrayList<>();

    // Edit state
    private String editingOriginalId = null;

    public StudentForm(
            StudentManager studentManager,
            Runnable onDataChanged,
            Consumer<Student> onViewReport) {
        this.studentManager = studentManager;
        this.onDataChanged = onDataChanged;
        this.onViewReport = onViewReport;

        initComponents();
        resetFormToAddMode();
        refreshStudentTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                createFormCard(),
                createDirectoryCard());
        splitPane.setResizeWeight(0.40);
        splitPane.setDividerSize(14);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setContinuousLayout(true);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setMinimumSize(new Dimension(370, 500));

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        formTitleLabel = new JLabel("Add New Student");
        formTitleLabel.setFont(UITheme.FONT_SECTION);
        formTitleLabel.setForeground(UITheme.TEXT_PRIMARY);

        formSubtitleLabel = new JLabel("Enter student details and marks (0 - 100) for each subject.");
        formSubtitleLabel.setFont(UITheme.FONT_SMALL);
        formSubtitleLabel.setForeground(UITheme.TEXT_MUTED);

        header.add(formTitleLabel);
        header.add(Box.createVerticalStrut(3));
        header.add(formSubtitleLabel);
        card.add(header, BorderLayout.NORTH);

        // Center body: ID, Name, Subjects table
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Student ID
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        body.add(createFieldLabel("Student ID *"), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        txtStudentId = UITheme.createStyledTextField(20);
        txtStudentId.setToolTipText("Unique identifier, e.g. STU-107");
        body.add(txtStudentId, gbc);

        // Student Name
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        body.add(createFieldLabel("Full Name *"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        txtStudentName = UITheme.createStyledTextField(20);
        txtStudentName.setToolTipText("Student full name, e.g. Priya Nair");
        body.add(txtStudentName, gbc);

        // Subjects header + Add/Remove row buttons
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        JPanel subjectToolbar = new JPanel(new BorderLayout());
        subjectToolbar.setOpaque(false);
        subjectToolbar.add(createFieldLabel("Subjects & Marks (0 - 100) *"), BorderLayout.WEST);

        JPanel subjectBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        subjectBtns.setOpaque(false);

        UITheme.ModernButton btnAddSubject = new UITheme.ModernButton("+ Subject",
                UITheme.ModernButton.Variant.SECONDARY);
        btnAddSubject.setMargin(new Insets(4, 10, 4, 10));
        btnAddSubject.setFont(UITheme.FONT_SMALL_BOLD);
        btnAddSubject.addActionListener(e -> addSubjectRow());

        UITheme.ModernButton btnRemoveSubject = new UITheme.ModernButton("- Remove",
                UITheme.ModernButton.Variant.GHOST);
        btnRemoveSubject.setMargin(new Insets(4, 10, 4, 10));
        btnRemoveSubject.setFont(UITheme.FONT_SMALL_BOLD);
        btnRemoveSubject.addActionListener(e -> removeSelectedSubjectRow());

        subjectBtns.add(btnAddSubject);
        subjectBtns.add(btnRemoveSubject);
        subjectToolbar.add(subjectBtns, BorderLayout.EAST);
        body.add(subjectToolbar, gbc);

        // Subjects table
        gbc.gridy = 5;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 10, 0);

        subjectsTableModel = new DefaultTableModel(new String[] { "Subject Name", "Marks (0-100)" }, 0);
        subjectsTableModel.addTableModelListener(e -> updateLivePreview());

        subjectsTable = new JTable(subjectsTableModel);
        UITheme.styleTable(subjectsTable);
        subjectsTable.setRowHeight(32);
        subjectsTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        subjectsTable.getColumnModel().getColumn(0).setPreferredWidth(190);
        subjectsTable.getColumnModel().getColumn(1).setPreferredWidth(100);

        body.add(UITheme.createStyledScrollPane(subjectsTable), gbc);

        // Live preview pill
        gbc.gridy = 6;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 6, 0);

        lblLivePreview = new JLabel("Live Preview: Enter marks to calculate total & grade");
        lblLivePreview.setFont(UITheme.FONT_SMALL_BOLD);
        lblLivePreview.setForeground(UITheme.PRIMARY);
        lblLivePreview.setOpaque(true);
        lblLivePreview.setBackground(UITheme.PRIMARY_SOFT);
        lblLivePreview.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.PRIMARY_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        body.add(lblLivePreview, gbc);

        // Inline feedback banner
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        lblFeedback = new JLabel(" ");
        lblFeedback.setFont(UITheme.FONT_SMALL_BOLD);
        lblFeedback.setForeground(UITheme.DANGER);
        body.add(lblFeedback, gbc);

        card.add(body, BorderLayout.CENTER);

        // Footer action buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        UITheme.ModernButton btnClear = new UITheme.ModernButton("Reset Form", UITheme.ModernButton.Variant.GHOST);
        btnClear.addActionListener(e -> resetFormToAddMode());

        btnCancelEdit = new UITheme.ModernButton("Cancel Edit", UITheme.ModernButton.Variant.GHOST);
        btnCancelEdit.setVisible(false);
        btnCancelEdit.addActionListener(e -> resetFormToAddMode());

        btnSave = new UITheme.ModernButton("Save Student", UITheme.ModernButton.Variant.PRIMARY);
        btnSave.addActionListener(e -> handleSaveStudent());

        footer.add(btnCancelEdit);
        footer.add(btnClear);
        footer.add(btnSave);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createDirectoryCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setMinimumSize(new Dimension(500, 500));

        // Header with Search Bar
        JPanel topBar = new JPanel(new BorderLayout(12, 10));
        topBar.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Registered Students Directory");
        title.setFont(UITheme.FONT_SECTION);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Search by ID or name, select a student to edit, delete, or inspect report");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);
        topBar.add(titleBox, BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);

        txtSearch = UITheme.createStyledTextField(24);
        txtSearch.setToolTipText("Type Student ID or Name to filter records...");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshStudentTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshStudentTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshStudentTable();
            }
        });

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(UITheme.FONT_BODY_BOLD);
        searchLabel.setForeground(UITheme.TEXT_SECONDARY);

        UITheme.ModernButton btnClearSearch = new UITheme.ModernButton("Clear", UITheme.ModernButton.Variant.GHOST);
        btnClearSearch.addActionListener(e -> {
            txtSearch.setText("");
            txtSearch.requestFocusInWindow();
        });

        searchRow.add(searchLabel, BorderLayout.WEST);
        searchRow.add(txtSearch, BorderLayout.CENTER);
        searchRow.add(btnClearSearch, BorderLayout.EAST);
        topBar.add(searchRow, BorderLayout.SOUTH);

        card.add(topBar, BorderLayout.NORTH);

        // Students Table
        String[] columns = {
                "ID", "Name", "Subjects", "Total", "Average", "Highest", "Lowest", "Grade", "Status"
        };
        studentsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentsTable = new JTable(studentsTableModel);
        UITheme.styleTable(studentsTable);
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        studentsTable.getColumnModel().getColumn(0).setPreferredWidth(85);
        studentsTable.getColumnModel().getColumn(1).setPreferredWidth(145);
        studentsTable.getColumnModel().getColumn(2).setPreferredWidth(65);
        studentsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        studentsTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        studentsTable.getColumnModel().getColumn(5).setPreferredWidth(65);
        studentsTable.getColumnModel().getColumn(6).setPreferredWidth(65);
        studentsTable.getColumnModel().getColumn(7).setPreferredWidth(62);
        studentsTable.getColumnModel().getColumn(8).setPreferredWidth(85);

        studentsTable.getColumnModel().getColumn(7).setCellRenderer(new UITheme.GradeBadgeRenderer());
        studentsTable.getColumnModel().getColumn(8).setCellRenderer(new UITheme.StatusBadgeRenderer());
        studentsTable.setToolTipText("Double-click a student row to edit");
        studentsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Student selected = getSelectedStudent();
                    if (selected != null) {
                        loadStudentIntoForm(selected);
                    }
                }
            }
        });

        card.add(UITheme.createStyledScrollPane(studentsTable), BorderLayout.CENTER);

        // Bottom Action Toolbar
        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);

        UITheme.ModernButton btnEdit = new UITheme.ModernButton("Edit Selected",
                UITheme.ModernButton.Variant.SECONDARY);
        btnEdit.addActionListener(e -> handleEditSelected());

        UITheme.ModernButton btnDelete = new UITheme.ModernButton("Delete Selected",
                UITheme.ModernButton.Variant.DANGER);
        btnDelete.addActionListener(e -> handleDeleteSelected());

        leftActions.add(btnEdit);
        leftActions.add(btnDelete);

        UITheme.ModernButton btnReport = new UITheme.ModernButton("View Full Report",
                UITheme.ModernButton.Variant.PRIMARY);
        btnReport.addActionListener(e -> handleViewSelectedReport());

        actionBar.add(leftActions, BorderLayout.WEST);
        actionBar.add(btnReport, BorderLayout.EAST);
        card.add(actionBar, BorderLayout.SOUTH);

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_SMALL_BOLD);
        label.setForeground(UITheme.TEXT_SECONDARY);
        return label;
    }

    private void addSubjectRow() {
        stopSubjectEditing();
        subjectsTableModel.addRow(new Object[] { "", "" });
        int newRow = subjectsTableModel.getRowCount() - 1;
        subjectsTable.setRowSelectionInterval(newRow, newRow);
        subjectsTable.editCellAt(newRow, 0);
    }

    private void removeSelectedSubjectRow() {
        stopSubjectEditing();
        int row = subjectsTable.getSelectedRow();
        if (subjectsTableModel.getRowCount() <= 1) {
            showError("At least one subject is required.");
            return;
        }
        if (row >= 0) {
            subjectsTableModel.removeRow(row);
        } else {
            subjectsTableModel.removeRow(subjectsTableModel.getRowCount() - 1);
        }
        updateLivePreview();
    }

    private void stopSubjectEditing() {
        if (subjectsTable != null && subjectsTable.isEditing() && subjectsTable.getCellEditor() != null) {
            subjectsTable.getCellEditor().stopCellEditing();
        }
    }

    private void updateLivePreview() {
        if (subjectsTableModel == null || lblLivePreview == null) {
            return;
        }
        int rowCount = subjectsTableModel.getRowCount();
        if (rowCount == 0) {
            lblLivePreview.setText("Live Preview: Add at least one subject");
            return;
        }

        double total = 0.0;
        int validCount = 0;
        for (int i = 0; i < rowCount; i++) {
            Object val = subjectsTableModel.getValueAt(i, 1);
            if (val == null) {
                continue;
            }
            String text = val.toString().trim();
            if (text.isEmpty()) {
                continue;
            }
            try {
                double mark = Double.parseDouble(text);
                if (mark >= 0.0 && mark <= 100.0 && !Double.isNaN(mark) && !Double.isInfinite(mark)) {
                    total += mark;
                    validCount++;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        if (validCount == 0) {
            lblLivePreview.setText("Live Preview: Enter marks (0-100) to see projected grade");
        } else {
            double avg = total / validCount;
            String grade = GradeCalculator.assignGrade(avg);
            lblLivePreview.setText(String.format(
                    "Live Preview (%d subj): Total %.1f / %d  |  Avg %.2f%%  |  Grade %s",
                    validCount, total, validCount * 100, avg, grade));
        }
    }

    private void handleSaveStudent() {
        stopSubjectEditing();
        clearFeedback();

        String studentId = txtStudentId.getText().trim();
        String studentName = txtStudentName.getText().trim();

        if (studentId.isEmpty()) {
            showError("Student ID is required.");
            txtStudentId.requestFocusInWindow();
            return;
        }
        if (studentName.isEmpty()) {
            showError("Student Name is required.");
            txtStudentName.requestFocusInWindow();
            return;
        }

        int rowCount = subjectsTableModel.getRowCount();
        if (rowCount == 0) {
            showError("Please add at least one subject.");
            return;
        }

        ArrayList<Student.SubjectMark> subjectMarks = new ArrayList<>();
        try {
            for (int i = 0; i < rowCount; i++) {
                Object subjObj = subjectsTableModel.getValueAt(i, 0);
                Object markObj = subjectsTableModel.getValueAt(i, 1);

                String subjectName = subjObj != null ? subjObj.toString().trim() : "";
                String markText = markObj != null ? markObj.toString().trim() : "";

                if (subjectName.isEmpty()) {
                    throw new IllegalArgumentException("Subject name on row " + (i + 1) + " cannot be empty.");
                }
                if (markText.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Please enter marks for \"" + subjectName + "\" (row " + (i + 1) + ").");
                }

                double mark;
                try {
                    mark = Double.parseDouble(markText);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException(
                            "Invalid mark \"" + markText + "\" for \"" + subjectName + "\". Enter a numeric value.");
                }

                subjectMarks.add(new Student.SubjectMark(subjectName, mark));
            }

            Student student = new Student(studentId, studentName, subjectMarks);

            if (editingOriginalId == null) {
                studentManager.addStudent(student);
                showSuccess("Student \"" + student.getName() + "\" added successfully.");
            } else {
                studentManager.updateStudent(editingOriginalId, student);
                showSuccess("Student \"" + student.getName() + "\" updated successfully.");
            }

            resetFormToAddModeKeepingStatus();
            refreshStudentTable();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleEditSelected() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student row from the directory table to edit.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        loadStudentIntoForm(selected);
    }

    private void handleDeleteSelected() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student row from the directory table to delete.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" + selected.getName() + "\" (" + selected.getStudentId() + ")?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = studentManager.deleteStudent(selected.getStudentId());
            if (deleted) {
                if (editingOriginalId != null && editingOriginalId.equalsIgnoreCase(selected.getStudentId())) {
                    resetFormToAddMode();
                }
                refreshStudentTable();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
                showSuccess("Deleted student " + selected.getStudentId() + ".");
            }
        }
    }

    private void handleViewSelectedReport() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student from the table to view their report.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (onViewReport != null) {
            onViewReport.accept(selected);
        }
    }

    private Student getSelectedStudent() {
        int row = studentsTable.getSelectedRow();
        if (row < 0 || row >= visibleStudents.size()) {
            return null;
        }
        return visibleStudents.get(row);
    }

    /**
     * Populates the form with an existing student's data for editing.
     */
    public void loadStudentIntoForm(Student student) {
        if (student == null) {
            return;
        }
        stopSubjectEditing();
        editingOriginalId = student.getStudentId();

        formTitleLabel.setText("Update Student: " + student.getStudentId());
        formSubtitleLabel.setText("Modify name, ID, or subject marks and click Update Student.");
        btnSave.setText("Update Student");
        btnSave.applyVariant(UITheme.ModernButton.Variant.SUCCESS);
        btnCancelEdit.setVisible(true);

        txtStudentId.setText(student.getStudentId());
        txtStudentName.setText(student.getName());

        subjectsTableModel.setRowCount(0);
        for (Student.SubjectMark sm : student.getSubjects()) {
            subjectsTableModel.addRow(new Object[] { sm.getSubjectName(), formatMarkForCell(sm.getMark()) });
        }
        clearFeedback();
        updateLivePreview();
    }

    private String formatMarkForCell(double mark) {
        if (mark == Math.rint(mark)) {
            return String.valueOf((long) mark);
        }
        return String.format("%.2f", mark);
    }

    public final void resetFormToAddMode() {
        clearFeedback();
        resetFormToAddModeKeepingStatus();
    }

    private void resetFormToAddModeKeepingStatus() {
        stopSubjectEditing();
        editingOriginalId = null;

        formTitleLabel.setText("Add New Student");
        formSubtitleLabel.setText("Enter student details and marks (0 - 100) for each subject.");
        btnSave.setText("Save Student");
        btnSave.applyVariant(UITheme.ModernButton.Variant.PRIMARY);
        btnCancelEdit.setVisible(false);

        txtStudentId.setText("");
        txtStudentName.setText("");

        subjectsTableModel.setRowCount(0);
        for (String subject : DEFAULT_SUBJECTS) {
            subjectsTableModel.addRow(new Object[] { subject, "" });
        }
        updateLivePreview();
    }

    /**
     * Refreshes the directory table according to the current search query.
     */
    public final void refreshStudentTable() {
        String query = txtSearch != null ? txtSearch.getText() : "";
        visibleStudents.clear();
        visibleStudents.addAll(studentManager.searchStudents(query));

        studentsTableModel.setRowCount(0);
        for (Student s : visibleStudents) {
            studentsTableModel.addRow(new Object[]{
                s.getStudentId(),
                s.getName(),
                s.getSubjectCount(),
                String.format("%.1f / %.0f", s.getTotalMarks(), s.getMaxPossibleMarks()),
                String.format("%.2f%%", s.getAveragePercentage()),
                String.format("%.1f", s.getHighestMark()),
                String.format("%.1f", s.getLowestMark()),
                s.getFinalGrade(),
                s.isPassed() ? "PASSED" : "FAILED"
            });
        }
    }

    public void focusAddForm() {
        resetFormToAddMode();
        txtStudentId.requestFocusInWindow();
    }

    private void showError(String message) {
        lblFeedback.setForeground(UITheme.DANGER);
        lblFeedback.setText(message);
    }

    private void showSuccess(String message) {
        lblFeedback.setForeground(UITheme.SUCCESS);
        lblFeedback.setText(message);
    }

    private void clearFeedback() {
        lblFeedback.setText(" ");
    }
}
