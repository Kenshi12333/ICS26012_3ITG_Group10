package ics26012.group10.ui;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;

/**
 * The dark bar at the top of every module: a Back button, the algorithm name,
 * and a line with the category and the owner's name (so the presenter's name
 * is visible during the demonstration).
 *
 * Shared file - maintained by Arden (Leader)
 */
class ModuleHeader extends JPanel {

    private static final long serialVersionUID = 1L;

    ModuleHeader(String title, String subtitle, Color accent, Runnable onBack) {
        super(new BorderLayout(16, 0));
        setBackground(Theme.NAVY);
        setBorder(Theme.padding(12, 16, 12, 20));

        FlatButton back = new FlatButton("< Back to Menu", Theme.NAVY_LIGHT);
        back.setName("backButton");
        back.addActionListener(e -> onBack.run());
        add(back, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 22));
        titleLabel.setForeground(Theme.TEXT_ON_DARK);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(Font.PLAIN, 14));
        subtitleLabel.setForeground(Theme.TEXT_ON_DARK_MUTED);
        text.add(titleLabel);
        text.add(subtitleLabel);
        add(text, BorderLayout.CENTER);

        JPanel stripe = new JPanel();
        stripe.setBackground(accent);
        stripe.setPreferredSize(new Dimension(6, 1));
        add(stripe, BorderLayout.EAST);
    }
}
