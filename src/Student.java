import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a student record including unique ID, full name, and marks across multiple subjects.
 * Implements Serializable for local binary persistence.
 */
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Represents an individual subject and its obtained mark (0-100).
     */
    public static class SubjectMark implements Serializable {
        private static final long serialVersionUID = 1L;

        private String subjectName;
        private double mark;

        public SubjectMark(String subjectName, double mark) {
            setSubjectName(subjectName);
            setMark(mark);
        }

        public String getSubjectName() {
            return subjectName;
        }

        public final void setSubjectName(String subjectName) {
            if (subjectName == null || subjectName.trim().isEmpty()) {
                throw new IllegalArgumentException("Subject name cannot be empty.");
            }
            this.subjectName = subjectName.trim();
        }

        public double getMark() {
            return mark;
        }

        public final void setMark(double mark) {
            GradeCalculator.validateMark(mark);
            this.mark = mark;
        }
    }

    private String studentId;
    private String name;
    private final ArrayList<SubjectMark> subjects;

    /**
     * Creates a Student using an ArrayList of SubjectMark entries.
     *
     * @param studentId unique student identifier
     * @param name      student full name
     * @param subjects  non-empty list of subjects and marks
     */
    public Student(String studentId, String name, ArrayList<SubjectMark> subjects) {
        this.subjects = new ArrayList<>();
        setStudentId(studentId);
        setName(name);
        setSubjects(subjects);
    }

    /**
     * Convenience constructor accepting parallel arrays of subject names and marks.
     *
     * @param studentId    unique student identifier
     * @param name         student full name
     * @param subjectNames array of subject names
     * @param marks        array of corresponding marks
     */
    public Student(String studentId, String name, String[] subjectNames, double[] marks) {
        if (subjectNames == null || marks == null || subjectNames.length != marks.length) {
            throw new IllegalArgumentException("Subject names and marks arrays must have the same length.");
        }
        ArrayList<SubjectMark> list = new ArrayList<>();
        for (int i = 0; i < subjectNames.length; i++) {
            list.add(new SubjectMark(subjectNames[i], marks[i]));
        }
        this.subjects = new ArrayList<>();
        setStudentId(studentId);
        setName(name);
        setSubjects(list);
    }

    public String getStudentId() {
        return studentId;
    }

    public final void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        this.studentId = studentId.trim();
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        this.name = name.trim();
    }

    /**
     * Returns a defensive copy of the student's subject marks list.
     */
    public ArrayList<SubjectMark> getSubjects() {
        ArrayList<SubjectMark> copy = new ArrayList<>();
        for (SubjectMark sm : subjects) {
            copy.add(new SubjectMark(sm.getSubjectName(), sm.getMark()));
        }
        return copy;
    }

    /**
     * Replaces the student's subjects after validating non-emptiness and uniqueness.
     */
    public final void setSubjects(ArrayList<SubjectMark> newSubjects) {
        if (newSubjects == null || newSubjects.isEmpty()) {
            throw new IllegalArgumentException("At least one subject mark is required.");
        }
        Set<String> seenNames = new HashSet<>();
        ArrayList<SubjectMark> validated = new ArrayList<>();
        for (SubjectMark sm : newSubjects) {
            if (sm == null) {
                throw new IllegalArgumentException("Subject entry cannot be null.");
            }
            String key = sm.getSubjectName().toLowerCase();
            if (!seenNames.add(key)) {
                throw new IllegalArgumentException(
                    "Duplicate subject found: \"" + sm.getSubjectName() + "\"."
                );
            }
            validated.add(new SubjectMark(sm.getSubjectName(), sm.getMark()));
        }
        this.subjects.clear();
        this.subjects.addAll(validated);
    }

    /**
     * Returns all marks as a primitive double array.
     */
    public double[] getMarksArray() {
        double[] marks = new double[subjects.size()];
        for (int i = 0; i < subjects.size(); i++) {
            marks[i] = subjects.get(i).getMark();
        }
        return marks;
    }

    /**
     * Returns all subject names as a String array.
     */
    public String[] getSubjectNamesArray() {
        String[] names = new String[subjects.size()];
        for (int i = 0; i < subjects.size(); i++) {
            names[i] = subjects.get(i).getSubjectName();
        }
        return names;
    }

    public int getSubjectCount() {
        return subjects.size();
    }

    public double getTotalMarks() {
        return GradeCalculator.calculateTotal(getMarksArray());
    }

    public double getMaxPossibleMarks() {
        return subjects.size() * GradeCalculator.MAX_MARK;
    }

    public double getAveragePercentage() {
        return GradeCalculator.calculateAverage(getMarksArray());
    }

    public double getHighestMark() {
        return GradeCalculator.findHighestMark(getMarksArray());
    }

    public double getLowestMark() {
        return GradeCalculator.findLowestMark(getMarksArray());
    }

    public String getHighestSubject() {
        if (subjects.isEmpty()) {
            return "-";
        }
        SubjectMark best = subjects.get(0);
        for (int i = 1; i < subjects.size(); i++) {
            if (subjects.get(i).getMark() > best.getMark()) {
                best = subjects.get(i);
            }
        }
        return best.getSubjectName();
    }

    public String getLowestSubject() {
        if (subjects.isEmpty()) {
            return "-";
        }
        SubjectMark lowest = subjects.get(0);
        for (int i = 1; i < subjects.size(); i++) {
            if (subjects.get(i).getMark() < lowest.getMark()) {
                lowest = subjects.get(i);
            }
        }
        return lowest.getSubjectName();
    }

    public String getFinalGrade() {
        return GradeCalculator.assignGrade(getAveragePercentage());
    }

    public boolean isPassed() {
        return GradeCalculator.isPassingGrade(getAveragePercentage());
    }

    @Override
    public String toString() {
        return studentId + " - " + name;
    }
}
