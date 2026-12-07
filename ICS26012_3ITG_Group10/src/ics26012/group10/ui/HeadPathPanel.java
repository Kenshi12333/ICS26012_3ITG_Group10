package ics26012.group10.ui;

import ics26012.group10.disk.DiskResult;

import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Stroke;

/**
 * Draws the graph of the head's path, like the textbook diagrams: the cylinder
 * scale (0 to N-1) runs across the top and each step moves one row down.
 *   - filled dot   = a request was served there
 *   - hollow dot   = end of the disk (no request there)
 *   - dashed line  = C-SCAN return jump (still counted in the total)
 *
 * Owner: Luis (Video Lead)
 */
class HeadPathPanel extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;

    private static final int LEFT = 36;
    private static final int RIGHT = 44;
    private static final int AXIS_Y = 28;
    private static final int FIRST_ROW = 50;
    private static final int MIN_ROW_HEIGHT = 20;
    private static final int MAX_ROW_HEIGHT = 34;
    private static final int LEGEND_HEIGHT = 40;
    private static final Color PATH_COLOR = Theme.SERIES[0];
    private static final Stroke SOLID = new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final Stroke DASHED = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f,
            new float[] {7f, 6f}, 0f);

    private DiskResult result;
    private int rowHeight = MAX_ROW_HEIGHT;   // shrinks so that the whole path fits on the screen

    HeadPathPanel() {
        setBackground(Theme.SURFACE);
    }

    void setResult(DiskResult result) {
        this.result = result;
        revalidate();
        repaint();
    }

    void clear() {
        result = null;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (result == null) {
            return new Dimension(420, 200);
        }
        return new Dimension(420, FIRST_ROW + result.steps() * MIN_ROW_HEIGHT + LEGEND_HEIGHT + 16);
    }

    /** Converts a cylinder number to an x position on the screen. */
    private int xOf(int cylinder) {
        double usable = getWidth() - LEFT - RIGHT;
        return (int) Math.round(LEFT + usable * cylinder / (result.diskSize - 1));
    }

    /** The y position of row 'step' (row 0 is the starting position). */
    private int yOf(int step) {
        return FIRST_ROW + step * rowHeight;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (result == null) {
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.font(Font.PLAIN, 14));
            g2.drawString("The graph of the head's path appears here after you click Run Simulation.", LEFT, 40);
            g2.dispose();
            return;
        }

        int available = (getHeight() - FIRST_ROW - LEGEND_HEIGHT - 16) / Math.max(1, result.steps());
        rowHeight = Math.max(MIN_ROW_HEIGHT, Math.min(MAX_ROW_HEIGHT, available));
        drawAxis(g2, yOf(result.steps()));

        // Lines between consecutive head positions (dashed for the C-SCAN jump).
        for (int step = 1; step <= result.steps(); step++) {
            boolean jump = DiskResult.JUMP.equals(result.notes.get(step - 1));
            g2.setStroke(jump ? DASHED : SOLID);
            g2.setColor(jump ? Theme.TEXT_MUTED : PATH_COLOR);
            g2.drawLine(xOf(result.path.get(step - 1)), yOf(step - 1), xOf(result.path.get(step)), yOf(step));
        }
        g2.setStroke(new BasicStroke(1f));

        // Markers and cylinder labels.
        drawMarker(g2, xOf(result.head), yOf(0), null);
        drawLabel(g2, result.head + " (start)", xOf(result.head), yOf(0));
        for (int step = 1; step <= result.steps(); step++) {
            int cylinder = result.path.get(step);
            drawMarker(g2, xOf(cylinder), yOf(step), result.notes.get(step - 1));
            drawLabel(g2, String.valueOf(cylinder), xOf(cylinder), yOf(step));
        }
        drawLegend(g2, yOf(result.steps()) + 28);
        g2.dispose();
    }

    private void drawAxis(Graphics2D g2, int bottom) {
        int lastCylinder = result.diskSize - 1;
        int step = niceStep(lastCylinder);
        g2.setFont(Theme.font(Font.PLAIN, 12));
        for (int c = 0; c <= lastCylinder; c += step) {
            // Skip a grid label that would crowd the final N-1 label.
            drawTick(g2, c, bottom, lastCylinder - c >= step / 2);
        }
        drawTick(g2, lastCylinder, bottom, true);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawLine(xOf(0), AXIS_Y, xOf(lastCylinder), AXIS_Y);
    }

    private void drawTick(Graphics2D g2, int cylinder, int bottom, boolean withLabel) {
        int x = xOf(cylinder);
        g2.setColor(Theme.GRID);
        g2.drawLine(x, AXIS_Y, x, bottom);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawLine(x, AXIS_Y - 4, x, AXIS_Y);
        if (withLabel) {
            String label = String.valueOf(cylinder);
            g2.drawString(label, x - g2.getFontMetrics().stringWidth(label) / 2, AXIS_Y - 8);
        }
    }

    /** Picks a round grid spacing (1, 2, 5, 10, 20, 25, 50, ...) that gives at most about 8 labels. */
    private static int niceStep(int range) {
        int[] steps = {1, 2, 5, 10, 20, 25, 50, 100, 200, 250, 500, 1000, 2000, 2500, 5000};
        for (int step : steps) {
            if (range / step <= 8) {
                return step;
            }
        }
        return 10000;
    }

    /** note = null for the starting position, otherwise the reason for the move. */
    private void drawMarker(Graphics2D g2, int x, int y, String note) {
        if (note == null) {
            g2.setColor(Theme.NAVY);                     // start: navy square
            g2.fillRect(x - 6, y - 6, 12, 12);
        } else if (DiskResult.SERVE.equals(note)) {
            g2.setColor(Color.WHITE);                    // served request: filled dot with a white ring
            g2.fillOval(x - 7, y - 7, 14, 14);
            g2.setColor(PATH_COLOR);
            g2.fillOval(x - 5, y - 5, 10, 10);
        } else {
            g2.setColor(Color.WHITE);                    // disk end / jump target: hollow dot
            g2.fillOval(x - 6, y - 6, 12, 12);
            g2.setColor(DiskResult.JUMP.equals(note) ? Theme.TEXT_MUTED : PATH_COLOR);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(x - 6, y - 6, 12, 12);
            g2.setStroke(new BasicStroke(1f));
        }
    }

    private void drawLabel(Graphics2D g2, String text, int x, int y) {
        g2.setFont(Theme.font(Font.BOLD, 13));
        FontMetrics metrics = g2.getFontMetrics();
        int width = metrics.stringWidth(text);
        int textX = (x + width + 14 > getWidth()) ? x - width - 10 : x + 10;   // flip to the left near the edge
        g2.setColor(Theme.SURFACE);
        g2.fillRect(textX - 2, y - metrics.getAscent() + 4, width + 4, metrics.getAscent());
        g2.setColor(Theme.TEXT);
        g2.drawString(text, textX, y + 5);
    }

    private void drawLegend(Graphics2D g2, int y) {
        g2.setFont(Theme.font(Font.PLAIN, 13));
        int x = LEFT;
        drawMarker(g2, x + 6, y - 4, null);
        x = legendText(g2, "start", x + 16, y);
        drawMarker(g2, x + 6, y - 4, DiskResult.SERVE);
        x = legendText(g2, "served", x + 16, y);
        drawMarker(g2, x + 6, y - 4, DiskResult.TO_END);
        x = legendText(g2, "disk end", x + 16, y);
        g2.setColor(Theme.TEXT_MUTED);
        g2.setStroke(DASHED);
        g2.drawLine(x, y - 4, x + 24, y - 4);
        g2.setStroke(new BasicStroke(1f));
        legendText(g2, "jump (counted)", x + 30, y);
    }

    private int legendText(Graphics2D g2, String text, int x, int y) {
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(text, x, y);
        return x + g2.getFontMetrics().stringWidth(text) + 12;
    }

    // --- Scrollable: fill the visible width; scroll down when there are many steps ---

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return MIN_ROW_HEIGHT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return visible.height - MIN_ROW_HEIGHT;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
    }
}
