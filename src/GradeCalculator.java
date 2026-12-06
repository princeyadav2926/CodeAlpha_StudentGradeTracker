import java.util.ArrayList;

/**
 * Utility class providing grade calculation, validation, and class-wide
 * statistical analysis methods for the Student Grade Tracker.
 */
public final class GradeCalculator {

    /** Minimum allowed mark for any subject. */
    public static final double MIN_MARK = 0.0;

    /** Maximum allowed mark for any subject. */
    public static final double MAX_MARK = 100.0;

    /** Minimum average percentage required to pass. */
    public static final double PASS_THRESHOLD = 40.0;

    private GradeCalculator() {
        // Prevent instantiation of utility class
    }

    /**
     * Validates that a mark is a finite number within [0, 100].
     *
     * @param mark the subject mark to validate
     * @throws IllegalArgumentException if mark is NaN, infinite, or out of range
     */
    public static void validateMark(double mark) {
        if (Double.isNaN(mark) || Double.isInfinite(mark)) {
            throw new IllegalArgumentException("Mark must be a valid finite number.");
        }
        if (mark < MIN_MARK || mark > MAX_MARK) {
            throw new IllegalArgumentException(
                String.format("Invalid mark (%.2f). Marks must be between 0 and 100.", mark)
            );
        }
    }

    /**
     * Calculates the total marks from an array of subject marks.
     *
     * @param marks array of subject marks
     * @return sum of all marks, or 0.0 if empty/null
     */
    public static double calculateTotal(double[] marks) {
        if (marks == null || marks.length == 0) {
            return 0.0;
        }
        double total = 0.0;
        for (double mark : marks) {
            validateMark(mark);
            total += mark;
        }
        return total;
    }

    /**
     * Calculates the average percentage from an array of subject marks.
     *
     * @param marks array of subject marks
     * @return average percentage (0.0 to 100.0), or 0.0 if empty/null
     */
    public static double calculateAverage(double[] marks) {
        if (marks == null || marks.length == 0) {
            return 0.0;
        }
        return calculateTotal(marks) / marks.length;
    }

    /**
     * Finds the highest mark in an array of subject marks.
     *
     * @param marks array of subject marks
     * @return highest mark, or 0.0 if empty/null
     */
    public static double findHighestMark(double[] marks) {
        if (marks == null || marks.length == 0) {
            return 0.0;
        }
        double highest = marks[0];
        validateMark(highest);
        for (int i = 1; i < marks.length; i++) {
            validateMark(marks[i]);
            if (marks[i] > highest) {
                highest = marks[i];
            }
        }
        return highest;
    }

    /**
     * Finds the lowest mark in an array of subject marks.
     *
     * @param marks array of subject marks
     * @return lowest mark, or 0.0 if empty/null
     */
    public static double findLowestMark(double[] marks) {
        if (marks == null || marks.length == 0) {
            return 0.0;
        }
        double lowest = marks[0];
        validateMark(lowest);
        for (int i = 1; i < marks.length; i++) {
            validateMark(marks[i]);
            if (marks[i] < lowest) {
                lowest = marks[i];
            }
        }
        return lowest;
    }

    /**
     * Assigns a letter grade based on the percentage score:
     * A+ : 90-100, A : 80-89.99, B : 70-79.99, C : 60-69.99, D : 40-59.99, F : Below 40.
     *
     * @param averagePercentage percentage score between 0 and 100
     * @return assigned letter grade
     */
    public static String assignGrade(double averagePercentage) {
        if (averagePercentage >= 90.0) {
            return "A+";
        } else if (averagePercentage >= 80.0) {
            return "A";
        } else if (averagePercentage >= 70.0) {
            return "B";
        } else if (averagePercentage >= 60.0) {
            return "C";
        } else if (averagePercentage >= PASS_THRESHOLD) {
            return "D";
        } else {
            return "F";
        }
    }

    /**
     * Determines whether an average percentage is a passing score.
     *
     * @param averagePercentage average percentage
     * @return true if average is greater than or equal to 40.0
     */
    public static boolean isPassingGrade(double averagePercentage) {
        return averagePercentage >= PASS_THRESHOLD;
    }

    /**
     * Calculates the overall class average across all registered students.
     *
     * @param students list of students
     * @return class average percentage, or 0.0 if the list is empty
     */
    public static double calculateClassAverage(ArrayList<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Student student : students) {
            sum += student.getAveragePercentage();
        }
        return sum / students.size();
    }

    /**
     * Finds the highest average percentage among all students.
     *
     * @param students list of students
     * @return highest student average, or 0.0 if empty
     */
    public static double findHighestStudentAverage(ArrayList<Student> students) {
        Student top = findTopStudent(students);
        return top != null ? top.getAveragePercentage() : 0.0;
    }

    /**
     * Finds the lowest average percentage among all students.
     *
     * @param students list of students
     * @return lowest student average, or 0.0 if empty
     */
    public static double findLowestStudentAverage(ArrayList<Student> students) {
        Student lowest = findLowestAverageStudent(students);
        return lowest != null ? lowest.getAveragePercentage() : 0.0;
    }

    /**
     * Returns the student with the highest average percentage.
     *
     * @param students list of students
     * @return top-performing student, or null if list is empty
     */
    public static Student findTopStudent(ArrayList<Student> students) {
        if (students == null || students.isEmpty()) {
            return null;
        }
        Student top = students.get(0);
        for (int i = 1; i < students.size(); i++) {
            Student current = students.get(i);
            if (current.getAveragePercentage() > top.getAveragePercentage()) {
                top = current;
            }
        }
        return top;
    }

    /**
     * Returns the student with the lowest average percentage.
     *
     * @param students list of students
     * @return student with lowest average, or null if list is empty
     */
    public static Student findLowestAverageStudent(ArrayList<Student> students) {
        if (students == null || students.isEmpty()) {
            return null;
        }
        Student lowest = students.get(0);
        for (int i = 1; i < students.size(); i++) {
            Student current = students.get(i);
            if (current.getAveragePercentage() < lowest.getAveragePercentage()) {
                lowest = current;
            }
        }
        return lowest;
    }

    /**
     * Counts how many students passed (average >= 40%).
     *
     * @param students list of students
     * @return count of passed students
     */
    public static int countPassedStudents(ArrayList<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0;
        }
        int passed = 0;
        for (Student student : students) {
            if (student.isPassed()) {
                passed++;
            }
        }
        return passed;
    }

    /**
     * Counts how many students failed (average < 40%).
     *
     * @param students list of students
     * @return count of failed students
     */
    public static int countFailedStudents(ArrayList<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0;
        }
        return students.size() - countPassedStudents(students);
    }

    /**
     * Computes grade counts in the order: [A+, A, B, C, D, F].
     *
     * @param students list of students
     * @return integer array of size 6 representing grade counts
     */
    public static int[] getGradeDistribution(ArrayList<Student> students) {
        int[] counts = new int[6];
        if (students == null) {
            return counts;
        }
        for (Student student : students) {
            String grade = student.getFinalGrade();
            switch (grade) {
                case "A+": counts[0]++; break;
                case "A":  counts[1]++; break;
                case "B":  counts[2]++; break;
                case "C":  counts[3]++; break;
                case "D":  counts[4]++; break;
                default:   counts[5]++; break;
            }
        }
        return counts;
    }
}

