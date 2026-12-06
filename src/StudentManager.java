import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Manages the collection of Student records using an ArrayList and handles
 * local persistence via Java Object Serialization.
 */
public class StudentManager {

    public static final String DEFAULT_DATA_FILE = "data/students.dat";

    private final ArrayList<Student> students;
    private final File storageFile;
    private String lastLoadWarning;

    /**
     * Initializes StudentManager using the default storage path (data/students.dat).
     */
    public StudentManager() {
        this(DEFAULT_DATA_FILE);
    }

    /**
     * Initializes StudentManager with a custom storage file path.
     *
     * @param filePath path to the serialized student data file
     */
    public StudentManager(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Storage file path cannot be empty.");
        }
        this.students = new ArrayList<>();
        this.storageFile = new File(filePath);
        loadFromFile();
    }

    /**
     * Adds a new student after verifying the student ID is unique.
     *
     * @param student the student to register
     * @throws IllegalArgumentException if student is null or ID already exists
     */
    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student record cannot be null.");
        }
        if (findById(student.getStudentId()) != null) {
            throw new IllegalArgumentException(
                "Duplicate Student ID: \"" + student.getStudentId() + "\" already exists."
            );
        }
        students.add(student);
        saveToFile();
    }

    /**
     * Updates an existing student identified by originalId.
     *
     * @param originalId     the existing student ID before editing
     * @param updatedStudent the updated student details
     * @throws IllegalArgumentException if original student is not found or new ID collides
     */
    public void updateStudent(String originalId, Student updatedStudent) {
        if (originalId == null || originalId.trim().isEmpty()) {
            throw new IllegalArgumentException("Original Student ID cannot be empty.");
        }
        if (updatedStudent == null) {
            throw new IllegalArgumentException("Updated student record cannot be null.");
        }

        int targetIndex = findIndexById(originalId);
        if (targetIndex == -1) {
            throw new IllegalArgumentException(
                "Student with ID \"" + originalId + "\" was not found."
            );
        }

        String newId = updatedStudent.getStudentId();
        Student existingWithNewId = findById(newId);
        if (existingWithNewId != null && !originalId.trim().equalsIgnoreCase(newId)) {
            throw new IllegalArgumentException(
                "Duplicate Student ID: \"" + newId + "\" belongs to another student."
            );
        }

        students.set(targetIndex, updatedStudent);
        saveToFile();
    }

    /**
     * Deletes a student record by Student ID.
     *
     * @param studentId the ID of the student to delete
     * @return true if removed, false if no matching record was found
     */
    public boolean deleteStudent(String studentId) {
        int index = findIndexById(studentId);
        if (index == -1) {
            return false;
        }
        students.remove(index);
        saveToFile();
        return true;
    }

    /**
     * Finds a student by exact ID (case-insensitive).
     *
     * @param studentId student ID to look up
     * @return matching Student or null if not found
     */
    public Student findById(String studentId) {
        int index = findIndexById(studentId);
        return index >= 0 ? students.get(index) : null;
    }

    private int findIndexById(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return -1;
        }
        String target = studentId.trim();
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getStudentId().equalsIgnoreCase(target)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Searches students whose ID or name contains the given query (case-insensitive).
     * Returns all students if query is null or blank.
     *
     * @param query search term
     * @return matching list of students
     */
    public ArrayList<Student> searchStudents(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllStudents();
        }
        String needle = query.trim().toLowerCase();
        ArrayList<Student> results = new ArrayList<>();
        for (Student student : students) {
            if (student.getStudentId().toLowerCase().contains(needle)
                    || student.getName().toLowerCase().contains(needle)) {
                results.add(student);
            }
        }
        return results;
    }

    /**
     * Returns a copy of all registered students.
     */
    public ArrayList<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public int getStudentCount() {
        return students.size();
    }

    public String getStorageFilePath() {
        return storageFile.getPath();
    }

    public String getLastLoadWarning() {
        return lastLoadWarning;
    }

    /**
     * Removes all student records and updates local storage.
     */
    public void clearAllStudents() {
        students.clear();
        saveToFile();
    }

    /**
     * Seeds realistic sample student records (skipping any existing IDs)
     * so users can immediately explore the dashboard and reports.
     *
     * @return number of newly added sample students
     */
    public int loadSampleData() {
        String[] subjects = {"Mathematics", "Physics", "Computer Science", "English", "Chemistry"};
        Object[][] samples = {
            {"STU-101", "Aarav Sharma",   new double[]{96, 92, 98, 89, 94}},
            {"STU-102", "Emily Carter",   new double[]{85, 81, 88, 84, 79}},
            {"STU-103", "Rohan Verma",    new double[]{76, 72, 80, 69, 74}},
            {"STU-104", "Sophia Patel",   new double[]{64, 58, 68, 62, 61}},
            {"STU-105", "Liam Johnson",   new double[]{48, 42, 55, 46, 39}},
            {"STU-106", "Noah Williams",  new double[]{32, 35, 41, 38, 29}}
        };

        int added = 0;
        for (Object[] row : samples) {
            String id = (String) row[0];
            String name = (String) row[1];
            double[] marks = (double[]) row[2];
            if (findById(id) == null) {
                students.add(new Student(id, name, subjects, marks));
                added++;
            }
        }
        if (added > 0) {
            saveToFile();
        }
        return added;
    }

    /**
     * Saves all student records to local disk using Java Object Serialization.
     */
    public void saveToFile() {
        File parent = storageFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IllegalStateException(
                "Unable to create data directory: " + parent.getAbsolutePath()
            );
        }

        try (FileOutputStream fos = new FileOutputStream(storageFile);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(new ArrayList<>(students));
        } catch (IOException ex) {
            throw new IllegalStateException(
                "Failed to save student records to " + storageFile.getPath() + ": " + ex.getMessage(),
                ex
            );
        }
    }

    /**
     * Loads student records from local disk if the storage file exists.
     */
    public final void loadFromFile() {
        lastLoadWarning = null;
        if (!storageFile.exists()) {
            return;
        }
        if (storageFile.length() == 0) {
            return;
        }

        try (FileInputStream fis = new FileInputStream(storageFile);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList<?>) {
                students.clear();
                for (Object item : (ArrayList<?>) obj) {
                    if (item instanceof Student) {
                        students.add((Student) item);
                    }
                }
            }
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            lastLoadWarning = "Could not read saved data (" + ex.getMessage() + "). Starting with empty records.";
        }
    }

    /**
     * Generates a clean, formatted plain-text academic report for a student.
     *
     * @param student target student
     * @return formatted report string
     */
    public static String formatCleanReport(Student student) {
        if (student == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String line = "============================================================";
        String thin = "------------------------------------------------------------";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        sb.append(line).append(System.lineSeparator());
        sb.append("               OFFICIAL STUDENT GRADE REPORT                ").append(System.lineSeparator());
        sb.append(line).append(System.lineSeparator());
        sb.append(String.format("Student ID     : %s%n", student.getStudentId()));
        sb.append(String.format("Student Name   : %s%n", student.getName()));
        sb.append(String.format("Generated On   : %s%n", timestamp));
        sb.append(thin).append(System.lineSeparator());
        sb.append(String.format("%-28s %10s %10s %8s%n", "Subject", "Marks", "Out Of", "Grade"));
        sb.append(thin).append(System.lineSeparator());

        for (Student.SubjectMark sm : student.getSubjects()) {
            sb.append(String.format(
                "%-28s %10.2f %10.0f %8s%n",
                sm.getSubjectName(),
                sm.getMark(),
                GradeCalculator.MAX_MARK,
                GradeCalculator.assignGrade(sm.getMark())
            ));
        }

        sb.append(thin).append(System.lineSeparator());
        sb.append(String.format("Total Marks    : %.2f / %.0f%n",
            student.getTotalMarks(), student.getMaxPossibleMarks()));
        sb.append(String.format("Average Score  : %.2f%%%n", student.getAveragePercentage()));
        sb.append(String.format("Highest Mark   : %.2f (%s)%n",
            student.getHighestMark(), student.getHighestSubject()));
        sb.append(String.format("Lowest Mark    : %.2f (%s)%n",
            student.getLowestMark(), student.getLowestSubject()));
        sb.append(String.format("Final Grade    : %s%n", student.getFinalGrade()));
        sb.append(String.format("Result Status  : %s%n", student.isPassed() ? "PASSED" : "FAILED"));
        sb.append(line).append(System.lineSeparator());

        return sb.toString();
    }

    /**
     * Writes a student's formatted text report to the specified output file.
     *
     * @param student    student whose report is exported
     * @param outputFile destination file
     * @throws IOException if writing fails
     */
    public static void exportReportToFile(Student student, File outputFile) throws IOException {
        if (student == null || outputFile == null) {
            throw new IllegalArgumentException("Student and output file must not be null.");
        }
        File parent = outputFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = Files.newBufferedWriter(outputFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(formatCleanReport(student));
        }
    }
}
