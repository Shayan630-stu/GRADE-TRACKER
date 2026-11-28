import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * GradeManager - stores students in an ArrayList and provides all
 * calculations (average, highest, lowest), CSV storage and report generation.
 */
public class GradeManager {

    private final ArrayList<Student> students = new ArrayList<>();

    // ---------------------------------------------------------------- CRUD

    public List<Student> getAll() {
        return Collections.unmodifiableList(students);
    }

    public int size() {
        return students.size();
    }

    public boolean isEmpty() {
        return students.isEmpty();
    }

    public Student findById(String id) {
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(id.trim())) return s;
        }
        return null;
    }

    public void add(Student s) {
        if (findById(s.getId()) != null) {
            throw new IllegalArgumentException("A student with ID \"" + s.getId() + "\" already exists.");
        }
        students.add(s);
    }

    /** Replace the student identified by oldId with the new data. */
    public void update(String oldId, Student updated) {
        Student existing = findById(oldId);
        if (existing == null) {
            throw new IllegalArgumentException("Student not found.");
        }
        Student clash = findById(updated.getId());
        if (clash != null && clash != existing) {
            throw new IllegalArgumentException("Another student already uses ID \"" + updated.getId() + "\".");
        }
        students.set(students.indexOf(existing), updated);
    }

    public void remove(String id) {
        Student s = findById(id);
        if (s != null) students.remove(s);
    }

    public void clear() {
        students.clear();
    }

    // ---------------------------------------------------------- Statistics

    public double getClassAverage() {
        if (students.isEmpty()) return 0;
        double sum = 0;
        for (Student s : students) sum += s.getAverage();
        return sum / students.size();
    }

    public Student getHighest() {
        return students.isEmpty() ? null
                : Collections.max(students, Comparator.comparingDouble(Student::getAverage));
    }

    public Student getLowest() {
        return students.isEmpty() ? null
                : Collections.min(students, Comparator.comparingDouble(Student::getAverage));
    }

    public double getSubjectAverage(int subject) {
        if (students.isEmpty()) return 0;
        double sum = 0;
        for (Student s : students) sum += s.getMark(subject);
        return sum / students.size();
    }

    public int getPassCount() {
        int count = 0;
        for (Student s : students) if (s.isPass()) count++;
        return count;
    }

    public double getPassRate() {
        return students.isEmpty() ? 0 : getPassCount() * 100.0 / students.size();
    }

    /** Number of students per grade, in the order of Student.GRADES. */
    public int[] getGradeDistribution() {
        int[] counts = new int[Student.GRADES.length];
        for (Student s : students) {
            for (int i = 0; i < Student.GRADES.length; i++) {
                if (Student.GRADES[i].equals(s.getGrade())) {
                    counts[i]++;
                    break;
                }
            }
        }
        return counts;
    }

    // ----------------------------------------------------------- CSV files

    public void saveCsv(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        StringBuilder header = new StringBuilder("ID,Name");
        for (String subject : Student.SUBJECTS) header.append(',').append(subject);
        lines.add(header.toString());

        for (Student s : students) {
            StringBuilder sb = new StringBuilder();
            sb.append(quote(s.getId())).append(',').append(quote(s.getName()));
            for (int i = 0; i < Student.SUBJECTS.length; i++) sb.append(',').append(s.getMark(i));
            lines.add(sb.toString());
        }
        Files.write(file.toPath(), lines, StandardCharsets.UTF_8);
    }

    /**
     * Load students from CSV, replacing current data.
     * @return number of students loaded
     */
    public int loadCsv(File file) throws IOException {
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        List<Student> loaded = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {          // line 0 is the header
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            List<String> parts = splitCsv(line);
            if (parts.size() < 2 + Student.SUBJECTS.length) continue;
            try {
                int[] marks = new int[Student.SUBJECTS.length];
                for (int k = 0; k < marks.length; k++) {
                    marks[k] = Math.max(0, Math.min(100, Integer.parseInt(parts.get(2 + k).trim())));
                }
                Student s = new Student(parts.get(0), parts.get(1), marks);
                boolean duplicate = false;
                for (Student x : loaded) if (x.getId().equalsIgnoreCase(s.getId())) duplicate = true;
                if (!duplicate && !s.getId().isEmpty() && !s.getName().isEmpty()) loaded.add(s);
            } catch (NumberFormatException ignored) {
                // skip malformed line
            }
        }
        if (loaded.isEmpty()) {
            throw new IOException("No valid student records were found in this file.");
        }
        students.clear();
        students.addAll(loaded);
        return loaded.size();
    }

    private static String quote(String text) {
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    private static List<String> splitCsv(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                else if (c == '"') inQuotes = false;
                else cur.append(c);
            } else if (c == '"') inQuotes = true;
            else if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
            else cur.append(c);
        }
        out.add(cur.toString());
        return out;
    }

    // -------------------------------------------------------------- Report

    public String buildReport() {
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(98);
        String dash = "-".repeat(98);
        sb.append(line).append('\n');
        sb.append(center("STUDENT GRADE TRACKER - SUMMARY REPORT", 98)).append('\n');
        sb.append(line).append('\n');
        sb.append("Generated on : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))).append('\n');
        sb.append("Subjects     : ").append(String.join(", ", Student.SUBJECTS)).append("  (each out of 100)\n\n");

        if (students.isEmpty()) {
            sb.append("No student records available.\n");
            return sb.toString();
        }

        // Ranked table
        List<Student> ranked = new ArrayList<>(students);
        ranked.sort(Comparator.comparingDouble(Student::getAverage).reversed());

        StringBuilder head = new StringBuilder(String.format("%-5s %-8s %-20s", "RANK", "ID", "NAME"));
        for (String subject : Student.SUBJECTS) head.append(String.format(" %8s", shorten(subject, 8)));
        head.append(String.format(" %7s %8s %6s", "TOTAL", "AVG %", "GRADE"));
        sb.append(head).append('\n').append(dash).append('\n');

        int rank = 1;
        for (Student s : ranked) {
            StringBuilder row = new StringBuilder(String.format("%-5d %-8s %-20s",
                    rank++, shorten(s.getId(), 8), shorten(s.getName(), 20)));
            for (int i = 0; i < Student.SUBJECTS.length; i++) row.append(String.format(" %8d", s.getMark(i)));
            row.append(String.format(" %7d %8.2f %6s", s.getTotal(), s.getAverage(), s.getGrade()));
            sb.append(row).append('\n');
        }
        sb.append(dash).append("\n\n");

        // Summary
        Student top = getHighest();
        Student low = getLowest();
        sb.append("SUMMARY\n").append(dash).append('\n');
        sb.append(String.format("Total students      : %d%n", students.size()));
        sb.append(String.format("Class average       : %.2f%%%n", getClassAverage()));
        sb.append(String.format("Highest average     : %.2f%%  (%s)%n", top.getAverage(), top.getName()));
        sb.append(String.format("Lowest average      : %.2f%%  (%s)%n", low.getAverage(), low.getName()));
        sb.append(String.format("Passed / Failed     : %d / %d  (pass rate %.1f%%)%n",
                getPassCount(), students.size() - getPassCount(), getPassRate()));
        sb.append('\n');

        sb.append("SUBJECT-WISE AVERAGE\n").append(dash).append('\n');
        for (int i = 0; i < Student.SUBJECTS.length; i++) {
            sb.append(String.format("%-12s : %6.2f%n", Student.SUBJECTS[i], getSubjectAverage(i)));
        }
        sb.append('\n');

        sb.append("GRADE DISTRIBUTION\n").append(dash).append('\n');
        int[] dist = getGradeDistribution();
        for (int i = 0; i < dist.length; i++) {
            sb.append(String.format("%-3s : %-3d %s%n", Student.GRADES[i], dist[i], "#".repeat(dist[i])));
        }
        sb.append(line).append('\n');
        return sb.toString();
    }

    private static String center(String text, int width) {
        int pad = Math.max(0, (width - text.length()) / 2);
        return " ".repeat(pad) + text;
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }

    // --------------------------------------------------------- Sample data

    public void loadSampleData() {
        students.clear();
        Object[][] data = {
            {"S001", "Ayesha Khan",   new int[]{92, 88, 95, 90, 85}},
            {"S002", "Ali Raza",      new int[]{76, 70, 82, 88, 74}},
            {"S003", "Fatima Noor",   new int[]{98, 94, 91, 96, 92}},
            {"S004", "Hamza Ahmed",   new int[]{55, 62, 48, 70, 58}},
            {"S005", "Sana Malik",    new int[]{84, 79, 88, 81, 90}},
            {"S006", "Usman Tariq",   new int[]{40, 35, 52, 45, 38}},
            {"S007", "Zainab Iqbal",  new int[]{67, 72, 64, 78, 69}},
            {"S008", "Bilal Hussain", new int[]{88, 83, 79, 92, 86}},
        };
        for (Object[] row : data) {
            students.add(new Student((String) row[0], (String) row[1], (int[]) row[2]));
        }
    }
}
