import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Dialog that shows the full summary report and lets the user save it. */
public class ReportDialog extends JDialog {

    public ReportDialog(Frame owner, String reportText) {
        super(owner, "Summary Report", true);
        setLayout(new BorderLayout());

        JTextArea area = new JTextArea(reportText);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setBackground(Color.WHITE);
        area.setMargin(new java.awt.Insets(12, 14, 12, 14));
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(scroll, BorderLayout.CENTER);

        FlatButton save = new FlatButton("Save as TXT", Theme.SUCCESS);
        FlatButton close = new FlatButton("Close", Theme.NEUTRAL);
        save.setPreferredSize(new java.awt.Dimension(130, 36));

        save.addActionListener(e -> saveReport(reportText));
        close.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.add(save);
        buttons.add(close);
        add(buttons, BorderLayout.SOUTH);

        setSize(900, 640);
        setLocationRelativeTo(owner);
    }

    private void saveReport(String text) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("grade_report.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.write(chooser.getSelectedFile().toPath(), text.getBytes(StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(this, "Report saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the report:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
