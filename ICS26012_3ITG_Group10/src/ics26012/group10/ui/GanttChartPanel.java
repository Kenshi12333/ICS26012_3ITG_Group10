package ics26012.group10.ui;

import ics26012.group10.cpu.CpuResult;
import ics26012.group10.cpu.GanttBlock;

import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

/**
 * Draws the Gantt chart on a time scale. Each block is one process (labeled
 * with its PID); idle time is drawn as a gray hatched block labeled "Idle".
 * Every start/end time is written under the chart.
 *
 * Owner: Gerome (Documentation Lead)
 */
class GanttChartPanel extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;

    private static final int MARGIN = 20;
    private static final int BAR_TOP = 12;
    private static final int BAR_HEIGHT = 50;
    private static final int MIN_UNIT_WIDTH = 30;
    private static final int GAP = 2;

    private CpuResult result;
    private final Map<String, Color> colors = new HashMap<>();

    GanttChartPanel() {
        setBackground(Theme.SURFACE);
    }

    void setResult(CpuResult result) {
        this.result = result;
        // Each process keeps one color (in table order); the PID label inside the block still identifies it.
        colors.clear();
        for (int i = 0; i < result.count(); i++) {
            Color color = i < Theme.SERIES.length ? Theme.SERIES[i] : Theme.OTHER_SERIES;
            colors.put(result.processes.get(i).pid, color);
        }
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
        int height = BAR_TOP + BAR_HEIGHT + 34;
        if (result == null) {
            return new Dimension(400, height);
        }
        return new Dimension(2 * MARGIN + result.totalTime * MIN_UNIT_WIDTH, height);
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
            g2.drawString("The Gantt chart appears here after you click Run Simulation.", MARGIN, BAR_TOP + 30);
            g2.dispose();
            return;
        }

        double unit = Math.max(MIN_UNIT_WIDTH, (getWidth() - 2.0 * MARGIN) / result.totalTime);
        TreeSet<Integer> boundaries = new TreeSet<>();

        for (GanttBlock block : result.gantt) {
            int x = (int) Math.round(MARGIN + block.start * unit);
            int xEnd = (int) Math.round(MARGIN + block.end * unit);
            int width = xEnd - x - GAP;   // small gap between blocks
            boundaries.add(block.start);
            boundaries.add(block.end);

            if (block.isIdle()) {
                drawIdleBlock(g2, x, width);
                drawCenteredLabel(g2, GanttBlock.IDLE, x, width, Theme.TEXT_MUTED);
            } else {
                Color fill = colors.get(block.pid);
                g2.setColor(fill);
                g2.fillRoundRect(x, BAR_TOP, width, BAR_HEIGHT, 8, 8);
                drawCenteredLabel(g2, block.pid, x, width, Theme.textOn(fill));
            }
        }
        drawTimeLabels(g2, boundaries, unit);
        g2.dispose();
    }

    private void drawIdleBlock(Graphics2D g2, int x, int width) {
        g2.setColor(Theme.IDLE_FILL);
        g2.fillRoundRect(x, BAR_TOP, width, BAR_HEIGHT, 8, 8);
        Shape oldClip = g2.getClip();
        g2.clipRect(x, BAR_TOP, width, BAR_HEIGHT);
        g2.setColor(Theme.IDLE_HATCH);
        for (int offset = -BAR_HEIGHT; offset < width; offset += 9) {
            g2.drawLine(x + offset, BAR_TOP + BAR_HEIGHT, x + offset + BAR_HEIGHT, BAR_TOP);
        }
        g2.setClip(oldClip);
    }

    private void drawCenteredLabel(Graphics2D g2, String text, int x, int width, Color color) {
        Font font = Theme.font(Font.BOLD, 15);
        FontMetrics metrics = g2.getFontMetrics(font);
        if (metrics.stringWidth(text) > width - 4) {
            font = Theme.font(Font.BOLD, 11);
            metrics = g2.getFontMetrics(font);
        }
        g2.setFont(font);
        g2.setColor(color);
        int textX = x + (width - metrics.stringWidth(text)) / 2;
        int textY = BAR_TOP + (BAR_HEIGHT + metrics.getAscent() - metrics.getDescent()) / 2;
        g2.drawString(text, textX, textY);
    }

    /** Writes each start/end time under the chart, skipping a label only if it would overlap. */
    private void drawTimeLabels(Graphics2D g2, TreeSet<Integer> boundaries, double unit) {
        g2.setFont(Theme.font(Font.PLAIN, 13));
        FontMetrics metrics = g2.getFontMetrics();
        int lastRight = Integer.MIN_VALUE;
        int tickTop = BAR_TOP + BAR_HEIGHT + 2;
        for (int time : boundaries) {
            int x = (int) Math.round(MARGIN + time * unit) - GAP / 2;
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawLine(x, tickTop, x, tickTop + 5);
            String label = String.valueOf(time);
            int labelX = x - metrics.stringWidth(label) / 2;
            if (labelX > lastRight + 3) {
                g2.setColor(Theme.TEXT);
                g2.drawString(label, labelX, tickTop + 7 + metrics.getAscent());
                lastRight = labelX + metrics.stringWidth(label);
            }
        }
    }

    // --- Scrollable: stretch to the visible width when the chart is short, scroll when it is long ---

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return MIN_UNIT_WIDTH;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return visible.width - MIN_UNIT_WIDTH;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent() instanceof JViewport && getParent().getWidth() > getPreferredSize().width;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
    }
}
