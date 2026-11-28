import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

/** Main window of the Student Grade Tracker. */
public class MainFrame extends JFrame {

    private final GradeManager manager = new GradeManager();
    private final StudentTableModel tableModel = new StudentTableModel(manager);
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<StudentTableModel> sorter = new TableRowSorter<>(tableModel);

    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JSpinner[] spMarks = new JSpinner[Student.SUBJECTS.length];
    private final JTextField txtSearch = new JTextField();

    private final StatCard cardTotal   = new StatCard("Total Students", Theme.PRIMARY);
    private final StatCard cardAverage = new StatCard("Class Average", Theme.ACCENT);
    private final StatCard cardHighest = new StatCard("Highest Average", Theme.SUCCESS);
    private final StatCard cardLowest  = new StatCard("Lowest Average", Theme.DANGER);
    private final StatCard cardPass    = new StatCard("Pass Rate", Theme.WARNING);

    private final BarChart subjectChart = new BarChart("Subject-wise Average", Theme.ACCENT, 100, true);
    private final BarChart gradeChart   = new BarChart("Grade Distribution (students)", Theme.SUCCESS, 0, false);

    private final JLabel status = new JLabel("Ready");
    private File currentFile = null;

    public MainFrame() {
        super("Student Grade Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout());

        setJMenuBar(buildMenuBar());
        add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 14));
        body.setBackground(Theme.BACKGROUND);
        body.setBorder(BorderFactory.createEmptyBorder(14, 14, 8, 14));
        body.add(buildFormPanel(), BorderLayout.WEST);
        body.add(buildCenterPanel(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        refresh();
    }

    // ------------------------------------------------------------ Building

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        JMenuItem open = new JMenuItem("Open CSV...");
        JMenuItem save = new JMenuItem("Save");
        JMenuItem saveAs = new JMenuItem("Save As...");
        JMenuItem sample = new JMenuItem("Load Sample Data");
        JMenuItem exit = new JMenuItem("Exit");
        open.setAccelerator(KeyStroke.getKeyStroke("control O"));
        save.setAccelerator(KeyStroke.getKeyStroke("control S"));
        open.addActionListener(e -> openFile());
        save.addActionListener(e -> saveFile(false));
        saveAs.addActionListener(e -> saveFile(true));
        sample.addActionListener(e -> loadSample());
        exit.addActionListener(e -> System.exit(0));
        file.add(open);
        file.add(save);
        file.add(saveAs);
        file.addSeparator();
        file.add(sample);
        file.addSeparator();
        file.add(exit);

        JMenu report = new JMenu("Report");
        JMenuItem summary = new JMenuItem("Summary Report");
        summary.setAccelerator(KeyStroke.getKeyStroke("control R"));
        summary.addActionListener(e -> showReport());
        report.add(summary);

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Student Grade Tracker\nJava Swing application\n\n"
                        + "Add students, calculate average / highest / lowest scores,\n"
                        + "view analytics and export a summary report.",
                "About", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);

        bar.add(file);
        bar.add(report);
        bar.add(help);
        return bar;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JLabel title = new JLabel("Student Grade Tracker");
        title.setFont(Theme.TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage grades, track performance and generate reports");
        subtitle.setFont(Theme.NORMAL);
        subtitle.setForeground(new Color(0xC9D6F5));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);
        header.add(text, BorderLayout.WEST);

        FlatButton reportBtn = new FlatButton("Summary Report", Theme.ACCENT);
        reportBtn.setPreferredSize(new Dimension(150, 38));
        reportBtn.addActionListener(e -> showReport());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.setOpaque(false);
        right.add(reportBtn);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        panel.setPreferredSize(new Dimension(300, 0));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(2, 0, 2, 0);
        int row = 0;

        JLabel heading = new JLabel("Student Details");
        heading.setFont(Theme.HEADING);
        heading.setForeground(Theme.PRIMARY);
        g.gridy = row++;
        g.insets = new Insets(0, 0, 10, 0);
        panel.add(heading, g);
        g.insets = new Insets(2, 0, 2, 0);

        row = addField(panel, g, row, "Roll No / ID", txtId);
        row = addField(panel, g, row, "Full Name", txtName);

        JLabel marksHeading = new JLabel("Marks (out of 100)");
        marksHeading.setFont(Theme.BOLD);
        marksHeading.setForeground(Theme.TEXT);
        g.gridy = row++;
        g.insets = new Insets(10, 0, 4, 0);
        panel.add(marksHeading, g);
        g.insets = new Insets(3, 0, 3, 0);

        for (int i = 0; i < Student.SUBJECTS.length; i++) {
            spMarks[i] = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
            JLabel lbl = new JLabel(Student.SUBJECTS[i]);
            lbl.setFont(Theme.NORMAL);
            lbl.setForeground(Theme.TEXT);
            g.gridy = row++;
            g.gridwidth = 1;
            g.weightx = 0.5;
            panel.add(lbl, g);
            g.gridx = 1;
            panel.add(spMarks[i], g);
            g.gridx = 0;
        }
        g.gridwidth = 2;
        g.weightx = 1;

        FlatButton add = new FlatButton("Add", Theme.SUCCESS);
        FlatButton update = new FlatButton("Update", Theme.ACCENT);
        FlatButton delete = new FlatButton("Delete", Theme.DANGER);
        FlatButton clear = new FlatButton("Clear", Theme.NEUTRAL);
        add.addActionListener(e -> addStudent());
        update.addActionListener(e -> updateStudent());
        delete.addActionListener(e -> deleteStudent());
        clear.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);
        g.gridy = row++;
        g.insets = new Insets(16, 0, 0, 0);
        panel.add(buttons, g);

        // push everything to the top
        g.gridy = row;
        g.weighty = 1;
        g.insets = new Insets(0, 0, 0, 0);
        panel.add(new JPanel() {{ setOpaque(false); }}, g);
        return panel;
    }

    private int addField(JPanel panel, GridBagConstraints g, int row, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.BOLD);
        lbl.setForeground(Theme.TEXT);
        g.gridy = row++;
        g.insets = new Insets(6, 0, 2, 0);
        panel.add(lbl, g);
        field.setFont(Theme.NORMAL);
        field.setPreferredSize(new Dimension(100, 30));
        g.gridy = row++;
        g.insets = new Insets(0, 0, 2, 0);
        panel.add(field, g);
        return row;
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 92));
        cards.add(cardTotal);
        cards.add(cardAverage);
        cards.add(cardHighest);
        cards.add(cardLowest);
        cards.add(cardPass);
        center.add(cards, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BOLD);
        tabs.addTab("  Student Records  ", buildTablePanel());
        tabs.addTab("  Analytics  ", buildAnalyticsPanel());
        center.add(tabs, BorderLayout.CENTER);
        return center;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Theme.CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(Theme.BOLD);
        txtSearch.setFont(Theme.NORMAL);
        txtSearch.setPreferredSize(new Dimension(100, 30));
        txtSearch.setToolTipText("Type an ID or a name to filter the table");
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        searchRow.add(searchLabel, BorderLayout.WEST);
        searchRow.add(txtSearch, BorderLayout.CENTER);
        panel.add(searchRow, BorderLayout.NORTH);

        table.setRowSorter(sorter);
        table.setFont(Theme.NORMAL);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(0xD6E4FF));
        table.setSelectionForeground(Theme.TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.BOLD);
        header.setBackground(Theme.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new HeaderRenderer());

        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.setDefaultRenderer(Integer.class, new CellRenderer());
        table.setDefaultRenderer(Double.class, new CellRenderer());
        table.setDefaultRenderer(String.class, new CellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedIntoForm();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAnalyticsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 14, 0));
        panel.setBackground(Theme.CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(subjectChart);
        panel.add(gradeChart);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        status.setFont(Theme.SMALL);
        status.setForeground(Theme.TEXT_MUTED);
        bar.add(status, BorderLayout.WEST);
        return bar;
    }

    // ------------------------------------------------------------- Actions

    private void addStudent() {
        Student s = readForm();
        if (s == null) return;
        try {
            manager.add(s);
            refresh();
            clearForm();
            setStatus("Added " + s.getName() + ".");
        } catch (IllegalArgumentException ex) {
            warn(ex.getMessage());
        }
    }

    private void updateStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            warn("Please select a student from the table first.");
            return;
        }
        Student old = tableModel.getStudentAt(table.convertRowIndexToModel(row));
        Student s = readForm();
        if (s == null) return;
        try {
            manager.update(old.getId(), s);
            refresh();
            setStatus("Updated " + s.getName() + ".");
        } catch (IllegalArgumentException ex) {
            warn(ex.getMessage());
        }
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            warn("Please select a student from the table first.");
            return;
        }
        Student s = tableModel.getStudentAt(table.convertRowIndexToModel(row));
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + s.getName() + " (" + s.getId() + ")?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            manager.remove(s.getId());
            refresh();
            clearForm();
            setStatus("Deleted " + s.getName() + ".");
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        for (JSpinner sp : spMarks) sp.setValue(0);
        table.clearSelection();
        txtId.requestFocusInWindow();
    }

    private Student readForm() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        if (id.isEmpty()) {
            warn("Please enter the Roll No / ID.");
            txtId.requestFocusInWindow();
            return null;
        }
        if (name.isEmpty()) {
            warn("Please enter the student's name.");
            txtName.requestFocusInWindow();
            return null;
        }
        int[] marks = new int[spMarks.length];
        for (int i = 0; i < marks.length; i++) {
            try {
                spMarks[i].commitEdit();
            } catch (java.text.ParseException ex) {
                warn("Marks for " + Student.SUBJECTS[i] + " must be a whole number between 0 and 100.");
                return null;
            }
            marks[i] = (Integer) spMarks[i].getValue();
        }
        return new Student(id, name, marks);
    }

    private void loadSelectedIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Student s = tableModel.getStudentAt(table.convertRowIndexToModel(row));
        txtId.setText(s.getId());
        txtName.setText(s.getName());
        for (int i = 0; i < spMarks.length; i++) spMarks[i].setValue(s.getMark(i));
    }

    private void applyFilter() {
        String text = txtSearch.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text), 0, 1));
        }
    }

    private void showReport() {
        new ReportDialog(this, manager.buildReport()).setVisible(true);
    }

    private void openFile() {
        JFileChooser chooser = csvChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = chooser.getSelectedFile();
        try {
            int n = manager.loadCsv(f);
            currentFile = f;
            refresh();
            clearForm();
            setStatus("Loaded " + n + " students from " + f.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not open the file:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveFile(boolean forceDialog) {
        if (manager.isEmpty()) {
            warn("There is no data to save.");
            return;
        }
        File target = currentFile;
        if (target == null || forceDialog) {
            JFileChooser chooser = csvChooser();
            chooser.setSelectedFile(new File("students.csv"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".csv")) {
                target = new File(target.getParentFile(), target.getName() + ".csv");
            }
        }
        try {
            manager.saveCsv(target);
            currentFile = target;
            setStatus("Saved to " + target.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the file:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSample() {
        if (!manager.isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "This will replace all current records with sample data. Continue?",
                    "Load sample data", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
        }
        manager.loadSampleData();
        currentFile = null;
        refresh();
        clearForm();
        setStatus("Sample data loaded.");
    }

    private JFileChooser csvChooser() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        return chooser;
    }

    // ------------------------------------------------------------- Refresh

    private void refresh() {
        tableModel.fireTableDataChanged();

        int total = manager.size();
        cardTotal.setValue(String.valueOf(total), total == 1 ? "student" : "students");
        if (total == 0) {
            cardAverage.setValue("-", "no data");
            cardHighest.setValue("-", "no data");
            cardLowest.setValue("-", "no data");
            cardPass.setValue("-", "no data");
        } else {
            Student top = manager.getHighest();
            Student low = manager.getLowest();
            cardAverage.setValue(String.format("%.2f%%", manager.getClassAverage()), "across all subjects");
            cardHighest.setValue(String.format("%.2f%%", top.getAverage()), top.getName());
            cardLowest.setValue(String.format("%.2f%%", low.getAverage()), low.getName());
            cardPass.setValue(String.format("%.0f%%", manager.getPassRate()),
                    manager.getPassCount() + " of " + total + " passed");
        }

        double[] subjectAvg = new double[Student.SUBJECTS.length];
        for (int i = 0; i < subjectAvg.length; i++) subjectAvg[i] = manager.getSubjectAverage(i);
        subjectChart.setData(Student.SUBJECTS, subjectAvg);

        int[] dist = manager.getGradeDistribution();
        double[] distValues = new double[dist.length];
        for (int i = 0; i < dist.length; i++) distValues[i] = dist[i];
        gradeChart.setData(Student.GRADES, distValues);

        setStatus(total + (total == 1 ? " student" : " students") + " in the list.");
    }

    private void setStatus(String text) {
        status.setText(text);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Check your input", JOptionPane.WARNING_MESSAGE);
    }

    // ----------------------------------------------------------- Renderers

    /** Renders table cells with stripes, alignment and coloured grades. */
    private class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            int n = Student.SUBJECTS.length;
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(col < 2 ? SwingConstants.LEFT : SwingConstants.CENTER);

            if (col == n + 3 && value instanceof Double) {
                setText(String.format("%.2f", (Double) value));
            }
            if (!selected) {
                setBackground(row % 2 == 0 ? Color.WHITE : Theme.STRIPE);
            }
            setForeground(Theme.TEXT);
            setFont(Theme.NORMAL);

            if (col >= 2 && col < n + 2 && value instanceof Integer && (Integer) value < Student.PASS_MARK) {
                setForeground(Theme.DANGER);
            }
            if (col == n + 4 && value != null) {
                setForeground(Theme.gradeColor(value.toString()));
                setFont(Theme.BOLD);
            }
            return c;
        }
    }

    /** Dark blue header cells with white text. */
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            setBackground(Theme.PRIMARY);
            setForeground(Color.WHITE);
            setFont(Theme.BOLD);
            setHorizontalAlignment(col < 2 ? SwingConstants.LEFT : SwingConstants.CENTER);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return this;
        }
    }
}
