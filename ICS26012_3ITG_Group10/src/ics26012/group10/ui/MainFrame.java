package ics26012.group10.ui;

import ics26012.group10.cpu.PriorityNP;
import ics26012.group10.cpu.SRTF;
import ics26012.group10.data.GroupInfo;
import ics26012.group10.data.SampleData;
import ics26012.group10.disk.CScan;
import ics26012.group10.disk.Scan;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;

/**
 * The main window. It holds the main menu and the four algorithm screens and
 * switches between them (CardLayout shows one screen at a time).
 *
 * Shared file - maintained by Arden (Leader)
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);

    public MainFrame() {
        super(GroupInfo.APP_TITLE + " - " + GroupInfo.SECTION + " Group " + GroupInfo.GROUP_NUMBER);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Runnable backToMenu = () -> cards.show(screens, "menu");
        screens.add(buildMenu(), "menu");
        screens.add(new CpuModulePanel(new SRTF(), "CPU Scheduling  |  Preemptive  |  Owner: Gerome",
                SampleData.srtfSamples(), backToMenu), "srtf");
        screens.add(new CpuModulePanel(new PriorityNP(), "CPU Scheduling  |  Non-preemptive  |  Owner: Arden",
                SampleData.priorityNpSamples(), backToMenu), "priority");
        screens.add(new DiskModulePanel(new Scan(), "Disk Scheduling  |  Owner: Luis",
                SampleData.diskSamples(), backToMenu), "scan");
        screens.add(new DiskModulePanel(new CScan(), "Disk Scheduling  |  Owner: Faith",
                SampleData.diskSamples(), backToMenu), "cscan");
        setContentPane(screens);

        setSize(1280, 760);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
    }

    /** Builds the main menu: CPU Scheduling and Disk Scheduling groups, plus About and Exit. */
    private JPanel buildMenu() {
        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(Theme.BACKGROUND);

        // Title bar
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.NAVY);
        header.setBorder(Theme.padding(28, 40, 26, 40));
        JLabel title = new JLabel(GroupInfo.APP_TITLE);
        title.setFont(Theme.font(Font.BOLD, 32));
        title.setForeground(Theme.TEXT_ON_DARK);
        JLabel subtitle = new JLabel(GroupInfo.COURSE + "   |   Section " + GroupInfo.SECTION
                + "   |   Group " + GroupInfo.GROUP_NUMBER);
        subtitle.setFont(Theme.font(Font.PLAIN, 17));
        subtitle.setForeground(Theme.TEXT_ON_DARK_MUTED);
        header.add(title);
        header.add(subtitle);
        menu.add(header, BorderLayout.NORTH);

        // The two algorithm groups
        JPanel groups = new JPanel(new GridLayout(1, 2, 24, 0));
        groups.setOpaque(false);
        groups.setBorder(Theme.padding(40, 40, 20, 40));
        groups.add(menuGroup("CPU Scheduling", "Decides which ready process gets the CPU next.", Theme.CPU_ACCENT,
                menuButton("Shortest Remaining Time First (SRTF)", "Preemptive  |  Gerome", Theme.CPU_ACCENT, "srtf"),
                menuButton("Priority (Non-preemptive)", "Non-preemptive  |  Arden", Theme.CPU_ACCENT, "priority")));
        groups.add(menuGroup("Disk Scheduling", "Decides the order in which the disk head serves requests.",
                Theme.DISK_ACCENT,
                menuButton("SCAN (Elevator)", "Goes to the end, then turns around  |  Luis", Theme.DISK_ACCENT, "scan"),
                menuButton("C-SCAN (Circular SCAN)", "Goes to the end, then jumps back  |  Faith",
                        Theme.DISK_ACCENT, "cscan")));
        JPanel middle = new JPanel(new BorderLayout());   // keeps the two groups at their natural height
        middle.setOpaque(false);
        middle.add(groups, BorderLayout.NORTH);
        JLabel rules = Theme.mutedLabel("<html><b>Conventions used (Section 4.3):</b> time starts at 0; "
                + "idle time is shown; ties go to the earlier arrival, then the lower PID; a lower priority number "
                + "means a higher priority; cylinders run from 0 to N-1; SCAN and C-SCAN go to the end of the disk; "
                + "the C-SCAN return jump is counted.</html>");
        rules.setFont(Theme.font(Font.PLAIN, 14));
        rules.setVerticalAlignment(JLabel.TOP);
        rules.setBorder(Theme.padding(4, 42, 0, 42));
        middle.add(rules, BorderLayout.CENTER);
        menu.add(middle, BorderLayout.CENTER);

        // About and Exit
        FlatButton about = new FlatButton("About", Theme.NAVY, true);
        about.setName("aboutButton");
        about.addActionListener(e -> new AboutDialog(this).setVisible(true));
        FlatButton exit = new FlatButton("Exit", Theme.NEUTRAL_BUTTON);
        exit.setName("exitButton");
        exit.addActionListener(e -> confirmExit());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        bottom.setOpaque(false);
        bottom.setBorder(Theme.padding(0, 40, 30, 40));
        bottom.add(about);
        bottom.add(exit);
        menu.add(bottom, BorderLayout.SOUTH);
        return menu;
    }

    private JPanel menuGroup(String name, String description, Color accent, JButton first, JButton second) {
        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 14));
        buttons.setOpaque(false);
        buttons.add(first);
        buttons.add(second);

        JLabel title = new JLabel(name);
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(accent);
        JLabel text = new JLabel(description);
        text.setFont(Theme.font(Font.PLAIN, 15));
        text.setForeground(Theme.TEXT_MUTED);
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 2));
        heading.setOpaque(false);
        heading.setBorder(Theme.padding(0, 0, 16, 0));
        heading.add(title);
        heading.add(text);

        JPanel top = new JPanel(new BorderLayout());   // keeps the buttons at their natural height
        top.setOpaque(false);
        top.add(buttons, BorderLayout.NORTH);

        JPanel group = new JPanel(new BorderLayout());
        group.setBackground(Theme.SURFACE);
        group.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 1, 1, 1, accent),
                Theme.padding(20, 22, 22, 22)));
        group.add(heading, BorderLayout.NORTH);
        group.add(top, BorderLayout.CENTER);
        return group;
    }

    private JButton menuButton(String name, String detail, Color accent, String screen) {
        FlatButton button = new FlatButton("<html><span style='font-size:15pt'><b>" + name + "</b></span><br>"
                + "<span style='font-size:12pt'>" + detail + "</span></html>", accent, true);
        button.setBorder(Theme.padding(18, 22, 18, 22));
        button.setName(screen + "MenuButton");
        button.setHorizontalAlignment(JButton.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> cards.show(screens, screen));
        return button;
    }

    private void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(this, "Exit the simulator?", "Exit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    /** Opens the main window on the Swing event thread. */
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainFrame().setVisible(true);
        });
    }
}
