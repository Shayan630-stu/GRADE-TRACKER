import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** A small dashboard card showing a title, a big value and a subtitle. */
public class StatCard extends JPanel {

    private final JLabel valueLabel = new JLabel("-");
    private final JLabel subLabel = new JLabel(" ");

    public StatCard(String title, Color accent) {
        setLayout(new BorderLayout(0, 2));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14))));

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(Theme.SMALL);
        titleLabel.setForeground(Theme.TEXT_MUTED);

        valueLabel.setFont(Theme.BIG);
        valueLabel.setForeground(accent);

        subLabel.setFont(Theme.SMALL);
        subLabel.setForeground(Theme.TEXT_MUTED);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subLabel, BorderLayout.SOUTH);
    }

    public void setValue(String value, String subtitle) {
        valueLabel.setText(value);
        subLabel.setText(subtitle == null || subtitle.isEmpty() ? " " : subtitle);
    }
}
