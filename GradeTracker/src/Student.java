/**
 * Student - model class holding a student's ID, name and subject marks.
 */
public class Student {

    /** Subjects used throughout the application (change here to customise). */
    public static final String[] SUBJECTS = {"Math", "English", "Science", "Computer", "Urdu"};

    /** Grade labels in descending order. */
    public static final String[] GRADES = {"A+", "A", "B", "C", "D", "F"};

    /** Minimum average (%) required to pass. */
    public static final double PASS_MARK = 50.0;

    private String id;
    private String name;
    private final int[] marks;

    public Student(String id, String name, int[] marks) {
        if (marks == null || marks.length != SUBJECTS.length) {
            throw new IllegalArgumentException("Marks must be provided for all " + SUBJECTS.length + " subjects.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.marks = marks.clone();
    }

    public String getId()            { return id; }
    public String getName()          { return name; }
    public int getMark(int subject)  { return marks[subject]; }
    public int[] getMarks()          { return marks.clone(); }

    public void setId(String id)     { this.id = id.trim(); }
    public void setName(String name) { this.name = name.trim(); }

    public int getTotal() {
        int sum = 0;
        for (int m : marks) sum += m;
        return sum;
    }

    /** Average percentage across all subjects (marks are out of 100). */
    public double getAverage() {
        return getTotal() / (double) marks.length;
    }

    public int getHighestMark() {
        int max = marks[0];
        for (int m : marks) if (m > max) max = m;
        return max;
    }

    public int getLowestMark() {
        int min = marks[0];
        for (int m : marks) if (m < min) min = m;
        return min;
    }

    public String getGrade() {
        double avg = getAverage();
        if (avg >= 90) return "A+";
        if (avg >= 80) return "A";
        if (avg >= 70) return "B";
        if (avg >= 60) return "C";
        if (avg >= 50) return "D";
        return "F";
    }

    public boolean isPass() {
        return getAverage() >= PASS_MARK;
    }
}
