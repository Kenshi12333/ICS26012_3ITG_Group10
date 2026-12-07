package ics26012.group10.ui;

import ics26012.group10.data.GroupInfo;

import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Color;

/**
 * The About screen: course, section, group number and the members with their
 * roles and assigned algorithms.
 *
 * Shared file - maintained by Arden (Leader)
 */
class AboutDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    AboutDialog(JFrame owner) {
        super(owner, "About", true);
        setName("aboutDialog");

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.SURFACE);
        content.setBorder(Theme.padding(20, 24, 16, 24));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(label(GroupInfo.APP_TITLE, Font.BOLD, 22, Theme.TEXT));
        heading.add(label(GroupInfo.COURSE + "  |  " + GroupInfo.TERM, Font.PLAIN, 14, Theme.TEXT_MUTED));
        heading.add(label("Section " + GroupInfo.SECTION + "  |  Group " + GroupInfo.GROUP_NUMBER,
                Font.BOLD, 16, Theme.CPU_ACCENT));
        content.add(heading, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new String[] {"Member", "Role", "Assigned algorithm"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (String[] member : GroupInfo.MEMBERS) {
            model.addRow(member);
        }
        JTable members = new JTable(model);
        members.setRowHeight(28);
        members.setFont(Theme.font(Font.PLAIN, 15));
        members.getTableHeader().setFont(Theme.font(Font.BOLD, 14));
        members.getColumnModel().getColumn(0).setPreferredWidth(110);
        members.getColumnModel().getColumn(1).setPreferredWidth(180);
        members.getColumnModel().getColumn(2).setPreferredWidth(320);
        JScrollPane scroll = new JScrollPane(members);
        scroll.setPreferredSize(new Dimension(640, 150));
        content.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(Theme.mutedLabel("<html>Version " + GroupInfo.VERSION
                + ". Written in Java Swing using only the Java standard library.<br>"
                + "Conventions follow Section 4.3 of the Alternative Assessment guidelines.</html>"),
                BorderLayout.CENTER);
        FlatButton close = new FlatButton("Close", Theme.CPU_ACCENT);
        close.setName("closeAboutButton");
        close.addActionListener(e -> dispose());
        JPanel buttonHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonHolder.setOpaque(false);
        buttonHolder.add(close);
        footer.add(buttonHolder, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);

        setContentPane(content);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}
