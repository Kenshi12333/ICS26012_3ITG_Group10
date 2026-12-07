package ics26012.group10.ui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Font;

/**
 * A small box that shows one metric: its name, its value and how it was
 * computed (for example "10 / 4"), so the result can be checked by hand.
 *
 * Shared file - maintained by Arden (Leader)
 */
class StatTile extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel value = new JLabel("-");
    private final JLabel formula = new JLabel(" ");

    StatTile(String name) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                Theme.padding(8, 12, 8, 12)));
        JLabel title = new JLabel(name);
        title.setFont(Theme.font(Font.PLAIN, 13));
        title.setForeground(Theme.TEXT_MUTED);
        value.setFont(Theme.font(Font.BOLD, 22));
        value.setForeground(Theme.TEXT);
        formula.setFont(Theme.font(Font.PLAIN, 13));
        formula.setForeground(Theme.TEXT_MUTED);
        add(title);
        add(value);
        add(formula);
    }

    void show(String valueText, String formulaText) {
        value.setText(valueText);
        formula.setText(formulaText);
    }

    void clear() {
        show("-", " ");
    }
}
