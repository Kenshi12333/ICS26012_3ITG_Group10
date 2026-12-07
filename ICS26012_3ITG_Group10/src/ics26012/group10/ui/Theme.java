package ics26012.group10.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Component;

/**
 * Colors, fonts and small helpers shared by every screen, so all modules look
 * the same. Fonts are large enough to stay readable in the screen recording.
 *
 * Shared file - maintained by Arden (Leader)
 */
final class Theme {

    static final Color NAVY = new Color(0x1E2A44);
    static final Color NAVY_LIGHT = new Color(0x2E3D5F);
    static final Color BACKGROUND = new Color(0xF3F5F9);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(0xD9DEE7);
    static final Color TEXT = new Color(0x191919);
    static final Color TEXT_MUTED = new Color(0x5B6472);
    static final Color TEXT_ON_DARK = Color.WHITE;
    static final Color TEXT_ON_DARK_MUTED = new Color(0xC9D2E3);

    static final Color CPU_ACCENT = new Color(0x1F6FD1);
    static final Color DISK_ACCENT = new Color(0x0E7C66);
    static final Color NEUTRAL_BUTTON = new Color(0x5B6472);

    /** Categorical chart colors, assigned to processes in this fixed order (never cycled). */
    static final Color[] SERIES = {
        new Color(0x257DE0), new Color(0xF47230), new Color(0x00B894), new Color(0xF2A600),
        new Color(0xEE7FAC), new Color(0x008A17), new Color(0x6A4CE2), new Color(0xEC4647)
    };
    /** Color for the 9th process onward; their PID label still identifies them. */
    static final Color OTHER_SERIES = new Color(0x8C96A8);
    static final Color IDLE_FILL = new Color(0xE6E9EF);
    static final Color IDLE_HATCH = new Color(0xB8BFCC);
    static final Color GRID = new Color(0xE4E8EF);

    static final String FONT_FAMILY = "SansSerif";

    private Theme() {
    }

    static Font font(int style, float size) {
        return new Font(FONT_FAMILY, style, Math.round(size));
    }

    /** Installs the Nimbus look and feel (part of the JDK) with larger default fonts. */
    static void install() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Falls back to the default look and feel; the program still works.
        }
        FontUIResource base = new FontUIResource(FONT_FAMILY, Font.PLAIN, 15);
        UIManager.getLookAndFeelDefaults().put("defaultFont", base);
        UIManager.put("defaultFont", base);
        UIManager.put("control", BACKGROUND);
        UIManager.put("nimbusBase", NAVY);
        UIManager.put("nimbusSelectionBackground", CPU_ACCENT);
        UIManager.put("Table.alternateRowColor", new Color(0xF6F8FB));
    }

    /** A white card with a thin border and a bold section title. */
    static JPanel card(String title, Component content) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        if (title != null) {
            JLabel heading = new JLabel(title);
            heading.setFont(font(Font.BOLD, 16));
            heading.setForeground(TEXT);
            card.add(heading, BorderLayout.NORTH);
        }
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, 13));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    /** Picks black or white text for good contrast on the given fill. */
    static Color textOn(Color fill) {
        double luminance = (0.299 * fill.getRed() + 0.587 * fill.getGreen() + 0.114 * fill.getBlue()) / 255;
        return luminance > 0.62 ? TEXT : Color.WHITE;
    }
}
