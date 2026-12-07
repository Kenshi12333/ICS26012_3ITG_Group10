package ics26012.group10.ui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A simple filled button with rounded corners. It paints its own background,
 * so it looks the same on Windows, macOS and Linux.
 *
 * Shared file - maintained by Arden (Leader)
 */
class FlatButton extends JButton {

    private static final long serialVersionUID = 1L;

    private final Color fill;
    private final boolean outlined;

    /** A solid button: colored fill with white text. */
    FlatButton(String text, Color fill) {
        this(text, fill, false);
    }

    /**
     * @param outlined true for a light button with a colored border and colored text
     */
    FlatButton(String text, Color fill, boolean outlined) {
        super(text);
        this.fill = fill;
        this.outlined = outlined;
        setFont(Theme.font(Font.BOLD, 15));
        setForeground(outlined ? fill : Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(Theme.padding(8, 16, 8, 16));
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        return new Dimension(size.width, Math.max(size.height, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean pressed = getModel().isArmed() && getModel().isPressed();
        boolean hover = getModel().isRollover();
        if (outlined) {
            g2.setColor(pressed ? new Color(0xE3E8F0) : hover ? new Color(0xEEF2F7) : Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(fill);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        } else {
            Color base = isEnabled() ? fill : new Color(0xA9B1BE);
            g2.setColor(pressed ? base.darker().darker() : hover ? base.darker() : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
