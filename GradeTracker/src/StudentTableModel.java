import javax.swing.table.AbstractTableModel;

/** Table model that exposes the students of a GradeManager to a JTable. */
public class StudentTableModel extends AbstractTableModel {

    private final GradeManager manager;
    private final String[] columns;

    public StudentTableModel(GradeManager manager) {
        this.manager = manager;
        int n = Student.SUBJECTS.length;
        columns = new String[n + 5];
        columns[0] = "ID";
        columns[1] = "Name";
        for (int i = 0; i < n; i++) columns[2 + i] = Student.SUBJECTS[i];
        columns[n + 2] = "Total";
        columns[n + 3] = "Average %";
        columns[n + 4] = "Grade";
    }

    public Student getStudentAt(int row) {
        return manager.getAll().get(row);
    }

    @Override public int getRowCount()    { return manager.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int c) { return columns[c]; }

    @Override
    public Class<?> getColumnClass(int c) {
        int n = Student.SUBJECTS.length;
        if (c < 2 || c == n + 4) return String.class;
        if (c == n + 3) return Double.class;
        return Integer.class;
    }

    @Override
    public Object getValueAt(int row, int col) {
        Student s = manager.getAll().get(row);
        int n = Student.SUBJECTS.length;
        if (col == 0) return s.getId();
        if (col == 1) return s.getName();
        if (col < n + 2) return s.getMark(col - 2);
        if (col == n + 2) return s.getTotal();
        if (col == n + 3) return s.getAverage();
        return s.getGrade();
    }
}
