import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** A simple custom-painted bar chart (no external libraries needed). */
public class BarChart extends JPanel {

    private final String title;
    private final Color barColor;
    private final boolean decimals;
    private String[] labels = new String[0];
    private double[] values = new double[0];
    private double fixedMax;              // 0 = automatic

    public BarChart(String title, Color barColor, double fixedMax, boolean decimals) {
        this.title = title;
        this.barColor = barColor;
        this.fixedMax = fixedMax;
        this.decimals = decimals;
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createLineBorder(Theme.BORDER));
    }

    public void setData(String[] labels, double[] values) {
        this.labels = labels;
        this.values = values;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g.setFont(Theme.HEADING);
        g.setColor(Theme.TEXT);
        g.drawString(title, 18, 28);

        int left = 46, right = 20, top = 52, bottom = 36;
        int chartW = w - left - right;
        int chartH = h - top - bottom;
        if (chartW <= 0 || chartH <= 0) { g.dispose(); return; }

        double max = fixedMax;
        if (max <= 0) {
            for (double v : values) max = Math.max(max, v);
            max = Math.max(5, Math.ceil(max / 5.0) * 5);
        }

        // grid lines + y axis labels
        g.setFont(Theme.SMALL);
        FontMetrics fm = g.getFontMetrics();
        int steps = 5;
        for (int i = 0; i <= steps; i++) {
            int y = top + chartH - (int) (chartH * i / (double) steps);
            g.setColor(new Color(0xE5E9F0));
            g.setStroke(new BasicStroke(1f));
            g.drawLine(left, y, left + chartW, y);
            g.setColor(Theme.TEXT_MUTED);
            String label = String.valueOf((int) Math.round(max * i / steps));
            g.drawString(label, left - 8 - fm.stringWidth(label), y + 4);
        }

        if (values.length == 0) { g.dispose(); return; }

        int slot = chartW / values.length;
        int barW = Math.max(12, Math.min(60, slot - 24));
        for (int i = 0; i < values.length; i++) {
            int barH = (int) (chartH * Math.min(values[i], max) / max);
            int x = left + i * slot + (slot - barW) / 2;
            int y = top + chartH - barH;

            g.setColor(barColor);
            g.fillRoundRect(x, y, barW, Math.max(barH, 1), 6, 6);

            g.setColor(Theme.TEXT);
            String val = decimals ? String.format("%.1f", values[i]) : String.valueOf((int) values[i]);
            g.drawString(val, x + (barW - fm.stringWidth(val)) / 2, y - 6);

            g.setColor(Theme.TEXT_MUTED);
            String lab = labels[i];
            g.drawString(lab, x + (barW - fm.stringWidth(lab)) / 2, top + chartH + 20);
        }
        g.dispose();
    }
}
