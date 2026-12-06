import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;

/**
 * Comprehensive standalone test suite for the Student Grade Tracker.
 * Verifies student creation, grade calculations, validation, duplicate ID prevention,
 * search/update/delete operations, persistence, report generation, and Swing UI initialization.
 */
public class StudentGradeTrackerTest {

    private static int passedCount = 0;
    private static int failedCount = 0;

    public static void main(String[] args) {
        System.out.println("Running Student Grade Tracker Test Suite...");
        System.out.println("=========================================");

        runTest("GradeCalculator calculations and grade boundaries", StudentGradeTrackerTest::testGradeCalculations);
        runTest("Invalid marks and empty field validation", StudentGradeTrackerTest::testInvalidMarksAndInputs);
        runTest("Adding multiple students and class dashboard metrics", StudentGradeTrackerTest::testMultipleStudentsAndClassMetrics);
        runTest("Duplicate Student ID prevention (add and update)", StudentGradeTrackerTest::testDuplicateStudentIds);
        runTest("Search, update, and delete student records", StudentGradeTrackerTest::testSearchUpdateDelete);
        runTest("Local file persistence (save and reload)", StudentGradeTrackerTest::testSaveAndLoadPersistence);
        runTest("Clean report formatting and export", StudentGradeTrackerTest::testReportFormattingAndExport);
        runTest("Swing UI end-to-end panels & Main frame sync", StudentGradeTrackerTest::testUiEndToEndSync);

        System.out.println("=========================================");
        System.out.printf("Tests Passed: %d | Tests Failed: %d%n", passedCount, failedCount);
        if (failedCount > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String name, ThrowingRunnable testBody) {
        try {
            testBody.run();
            passedCount++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failedCount++;
            System.err.println("[FAIL] " + name + " -> " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    private static void testGradeCalculations() {
        double[] marks = {95.0, 88.0, 76.0, 91.0, 80.0};
        assertEquals(430.0, GradeCalculator.calculateTotal(marks), 0.001, "Total marks");
        assertEquals(86.0, GradeCalculator.calculateAverage(marks), 0.001, "Average marks");
        assertEquals(95.0, GradeCalculator.findHighestMark(marks), 0.001, "Highest mark");
        assertEquals(76.0, GradeCalculator.findLowestMark(marks), 0.001, "Lowest mark");

        assertEquals("A+", GradeCalculator.assignGrade(100.0), "100 -> A+");
        assertEquals("A+", GradeCalculator.assignGrade(90.0), "90 -> A+");
        assertEquals("A", GradeCalculator.assignGrade(89.9), "89.9 -> A");
        assertEquals("A", GradeCalculator.assignGrade(80.0), "80 -> A");
        assertEquals("B", GradeCalculator.assignGrade(79.0), "79 -> B");
        assertEquals("B", GradeCalculator.assignGrade(70.0), "70 -> B");
        assertEquals("C", GradeCalculator.assignGrade(69.0), "69 -> C");
        assertEquals("C", GradeCalculator.assignGrade(60.0), "60 -> C");
        assertEquals("D", GradeCalculator.assignGrade(59.0), "59 -> D");
        assertEquals("D", GradeCalculator.assignGrade(40.0), "40 -> D");
        assertEquals("F", GradeCalculator.assignGrade(39.99), "39.99 -> F");
        assertEquals("F", GradeCalculator.assignGrade(0.0), "0 -> F");

        assertTrue(GradeCalculator.isPassingGrade(40.0), "40 should pass");
        assertTrue(!GradeCalculator.isPassingGrade(39.9), "39.9 should fail");
    }

    private static void testInvalidMarksAndInputs() {
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.validateMark(-1.0), "Negative mark");
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.validateMark(100.5), "Mark > 100");
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.validateMark(Double.NaN), "NaN mark");
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.validateMark(Double.POSITIVE_INFINITY), "Inf mark");

        assertThrows(IllegalArgumentException.class,
            () -> new Student("", "Alice", new String[]{"Math"}, new double[]{90}),
            "Empty student ID");
        assertThrows(IllegalArgumentException.class,
            () -> new Student("S1", "   ", new String[]{"Math"}, new double[]{90}),
            "Empty student name");
        assertThrows(IllegalArgumentException.class,
            () -> new Student("S1", "Alice", new ArrayList<>()),
            "Empty subjects list");
        assertThrows(IllegalArgumentException.class,
            () -> new Student("S1", "Alice", new String[]{"Math", "math"}, new double[]{85, 90}),
            "Duplicate subject names");
        assertThrows(IllegalArgumentException.class,
            () -> new Student("S1", "Alice", new String[]{"Math"}, new double[]{105}),
            "Invalid mark in Student constructor");
    }

    private static void testMultipleStudentsAndClassMetrics() throws Exception {
        File tempFile = Files.createTempFile("sgt_metrics_", ".dat").toFile();
        tempFile.deleteOnExit();
        tempFile.delete();

        StudentManager manager = new StudentManager(tempFile.getAbsolutePath());
        String[] subjects = {"Math", "Science", "English"};

        manager.addStudent(new Student("S101", "Aarav", subjects, new double[]{95, 90, 91})); // avg 92.0 (A+, pass)
        manager.addStudent(new Student("S102", "Maya", subjects, new double[]{75, 80, 70}));  // avg 75.0 (B, pass)
        manager.addStudent(new Student("S103", "Noah", subjects, new double[]{35, 30, 25}));  // avg 30.0 (F, fail)

        ArrayList<Student> all = manager.getAllStudents();
        assertEquals(3, all.size(), "Total students");
        assertEquals(65.666, GradeCalculator.calculateClassAverage(all), 0.01, "Class average");
        assertEquals(92.0, GradeCalculator.findHighestStudentAverage(all), 0.001, "Highest student average");
        assertEquals(30.0, GradeCalculator.findLowestStudentAverage(all), 0.001, "Lowest student average");
        assertEquals(2, GradeCalculator.countPassedStudents(all), "Passed count");
        assertEquals(1, GradeCalculator.countFailedStudents(all), "Failed count");
        assertEquals("Aarav", GradeCalculator.findTopStudent(all).getName(), "Top student");
        assertEquals("Noah", GradeCalculator.findLowestAverageStudent(all).getName(), "Lowest student");
    }

    private static void testDuplicateStudentIds() throws Exception {
        File tempFile = Files.createTempFile("sgt_dup_", ".dat").toFile();
        tempFile.deleteOnExit();
        tempFile.delete();

        StudentManager manager = new StudentManager(tempFile.getAbsolutePath());
        String[] subjects = {"Math", "English"};

        manager.addStudent(new Student("STU-01", "John Doe", subjects, new double[]{80, 85}));
        manager.addStudent(new Student("STU-02", "Jane Doe", subjects, new double[]{90, 92}));

        assertThrows(IllegalArgumentException.class,
            () -> manager.addStudent(new Student("stu-01", "Duplicate Case", subjects, new double[]{70, 75})),
            "Case-insensitive duplicate ID on add");

        assertThrows(IllegalArgumentException.class,
            () -> manager.updateStudent("STU-02", new Student("STU-01", "Jane Doe", subjects, new double[]{90, 92})),
            "Colliding ID on update");
    }

    private static void testSearchUpdateDelete() throws Exception {
        File tempFile = Files.createTempFile("sgt_crud_", ".dat").toFile();
        tempFile.deleteOnExit();
        tempFile.delete();

        StudentManager manager = new StudentManager(tempFile.getAbsolutePath());
        String[] subjects = {"Math", "CS"};

        manager.addStudent(new Student("S1", "Priya Sharma", subjects, new double[]{88, 92}));
        manager.addStudent(new Student("S2", "Rahul Verma", subjects, new double[]{65, 70}));

        assertEquals(1, manager.searchStudents("priya").size(), "Search by name");
        assertEquals(1, manager.searchStudents("S2").size(), "Search by ID");
        assertEquals(2, manager.searchStudents("").size(), "Empty search returns all");

        // Update S2
        manager.updateStudent("S2", new Student("S2", "Rahul Kumar", subjects, new double[]{90, 94}));
        Student updated = manager.findById("S2");
        assertTrue(updated != null, "Updated student exists");
        assertEquals("Rahul Kumar", updated.getName(), "Updated name");
        assertEquals(92.0, updated.getAveragePercentage(), 0.001, "Updated average");

        // Delete S1
        assertTrue(manager.deleteStudent("S1"), "Delete S1 succeeds");
        assertTrue(!manager.deleteStudent("NON_EXISTENT"), "Delete missing returns false");
        assertEquals(1, manager.getStudentCount(), "Remaining student count");
    }

    private static void testSaveAndLoadPersistence() throws Exception {
        File tempFile = Files.createTempFile("sgt_persist_", ".dat").toFile();
        tempFile.deleteOnExit();
        tempFile.delete();

        StudentManager writer = new StudentManager(tempFile.getAbsolutePath());
        writer.addStudent(new Student("P-100", "Elena Gilbert", new String[]{"Biology", "History"}, new double[]{88, 94}));
        writer.addStudent(new Student("P-200", "Damon Vance", new String[]{"Physics", "Math"}, new double[]{72, 68}));

        // Reload in a completely new StudentManager instance
        StudentManager reader = new StudentManager(tempFile.getAbsolutePath());
        assertEquals(2, reader.getStudentCount(), "Reloaded student count");
        Student elena = reader.findById("P-100");
        assertTrue(elena != null, "Elena reloaded");
        assertEquals("Elena Gilbert", elena.getName(), "Elena name preserved");
        assertEquals(91.0, elena.getAveragePercentage(), 0.001, "Elena average preserved");
        assertEquals("A+", elena.getFinalGrade(), "Elena grade preserved");
    }

    private static void testReportFormattingAndExport() throws Exception {
        Student s = new Student(
            "R-501",
            "Ananya Singh",
            new String[]{"Mathematics", "Physics", "Computer Science"},
            new double[]{96, 84, 92}
        );
        String report = StudentManager.formatCleanReport(s);
        assertTrue(report.contains("R-501"), "Report includes ID");
        assertTrue(report.contains("Ananya Singh"), "Report includes Name");
        assertTrue(report.contains("Mathematics"), "Report includes Subject");
        assertTrue(report.contains("90.67%"), "Report includes Average");
        assertTrue(report.contains("A+"), "Report includes Final Grade");
        assertTrue(report.contains("PASSED"), "Report includes Result Status");

        File outTxt = Files.createTempFile("sgt_report_", ".txt").toFile();
        outTxt.deleteOnExit();
        StudentManager.exportReportToFile(s, outTxt);
        String fileContent = new String(Files.readAllBytes(outTxt.toPath()), StandardCharsets.UTF_8);
        assertTrue(fileContent.contains("OFFICIAL STUDENT GRADE REPORT"), "Exported file header");
        assertTrue(fileContent.contains("Ananya Singh"), "Exported file content");
    }

    private static void testUiEndToEndSync() throws Exception {
        File tempFile = Files.createTempFile("sgt_ui_", ".dat").toFile();
        tempFile.deleteOnExit();
        tempFile.delete();

        StudentManager manager = new StudentManager(tempFile.getAbsolutePath());
        int seeded = manager.loadSampleData();
        assertEquals(6, seeded, "Sample data seeded 6 students");

        Dashboard dashboard = new Dashboard(manager, () -> {}, s -> {}, () -> {});
        StudentForm form = new StudentForm(manager, () -> {}, s -> {});
        ReportPanel reportPanel = new ReportPanel(manager);

        assertTrue(dashboard.getComponentCount() > 0, "Dashboard initialized");
        assertTrue(form.getComponentCount() > 0, "StudentForm initialized");
        assertTrue(reportPanel.getComponentCount() > 0, "ReportPanel initialized");

        // Verify adding a new student refreshes all UI panels cleanly
        manager.addStudent(new Student(
            "UI-777",
            "Zara Khan",
            new String[]{"Mathematics", "Physics", "Computer Science"},
            new double[]{98, 95, 99}
        ));
        dashboard.refreshData();
        form.refreshStudentTable();
        reportPanel.selectStudent(manager.findById("UI-777"));
        assertEquals(7, manager.getStudentCount(), "Total students after UI sync");

        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            javax.swing.SwingUtilities.invokeAndWait(() -> {
                Main mainFrame = new Main();
                assertTrue(mainFrame.getContentPane().getComponentCount() > 0, "Main JFrame initialized");
                mainFrame.dispose();
            });
        }
    }

    // --- Minimal assertion helpers ---

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void assertTrue(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + label);
        }
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + " -> expected [" + expected + "] but got [" + actual + "]");
        }
    }

    private static void assertEquals(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + " -> expected [" + expected + "] but got [" + actual + "]");
        }
    }

    private static void assertEquals(double expected, double actual, double delta, String label) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError(label + " -> expected [" + expected + "] but got [" + actual + "]");
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String label) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(label + " -> threw " + t.getClass().getName() + " instead of " + expectedType.getName());
        }
        throw new AssertionError(label + " -> expected " + expectedType.getSimpleName() + " but nothing was thrown");
    }
}
