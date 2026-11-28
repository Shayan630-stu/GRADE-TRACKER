import java.awt.Color;
import java.awt.Font;

/** Central place for colours and fonts so the whole UI looks consistent. */
public final class Theme {
    private Theme() { }

    public static final Color PRIMARY    = new Color(0x1F3A93);
    public static final Color PRIMARY_DK = new Color(0x16296B);
    public static final Color ACCENT     = new Color(0x2E86DE);
    public static final Color SUCCESS    = new Color(0x1E9E5A);
    public static final Color WARNING    = new Color(0xE08A00);
    public static final Color DANGER     = new Color(0xD64545);
    public static final Color NEUTRAL    = new Color(0x6B7280);

    public static final Color BACKGROUND = new Color(0xF3F5F9);
    public static final Color CARD       = Color.WHITE;
    public static final Color BORDER     = new Color(0xD9DEE8);
    public static final Color TEXT       = new Color(0x1F2937);
    public static final Color TEXT_MUTED = new Color(0x6B7280);
    public static final Color STRIPE     = new Color(0xF7F9FC);

    public static final Font TITLE   = new Font("SansSerif", Font.BOLD, 22);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font BOLD    = new Font("SansSerif", Font.BOLD, 13);
    public static final Font NORMAL  = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SMALL   = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font BIG     = new Font("SansSerif", Font.BOLD, 24);

    /** Colour used for a grade label. */
    public static Color gradeColor(String grade) {
        switch (grade) {
            case "A+":
            case "A":  return SUCCESS;
            case "B":
            case "C":  return ACCENT;
            case "D":  return WARNING;
            default:   return DANGER;
        }
    }
}
