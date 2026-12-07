package ics26012.group10.ui;

import ics26012.group10.data.SampleData;
import ics26012.group10.disk.DiskResult;
import ics26012.group10.disk.DiskScheduler;
import ics26012.group10.input.InputValidator;
import ics26012.group10.input.ValidationException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Locale;

/**
 * The screen for one disk scheduling algorithm (used for both SCAN and
 * C-SCAN). Left side: the inputs and the buttons. Right side: the order of
 * service, the graph of the head's path, the movement of each step and the
 * totals. This class only reads the input and shows the output; the algorithm
 * itself does all the computing.
 *
 * Shared file - maintained by Arden (Leader)
 */
class DiskModulePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DiskScheduler scheduler;
    private final JTextField diskSizeField = new JTextField(8);
    private final JTextField headField = new JTextField(8);
    private static final String UP = "Toward N-1 (higher cylinders)";
    private static final String DOWN = "Toward 0 (lower cylinders)";
    private final JComboBox<String> directionBox = new JComboBox<>(new String[] {UP, DOWN});
    private final JTextArea queueArea = new JTextArea(4, 20);
    private final JLabel queueCountLabel = Theme.mutedLabel(" ");
    private final JComboBox<SampleData.DiskSample> sampleBox;
    private final JLabel statusLabel = Theme.mutedLabel(" ");

    private final JTextArea sequenceArea = new JTextArea(3, 40);
    private final HeadPathPanel pathPanel = new HeadPathPanel();
    private final DefaultTableModel stepsModel;
    private final StatTile totalTile = new StatTile("Total head movement");
    private final StatTile averageTile = new StatTile("Average seek distance");
    private final StatTile requestsTile = new StatTile("Requests served");
    private final StatTile rangeTile = new StatTile("Disk range");

    DiskModulePanel(DiskScheduler scheduler, String subtitle, List<SampleData.DiskSample> samples, Runnable onBack) {
        super(new BorderLayout());
        this.scheduler = scheduler;
        setBackground(Theme.BACKGROUND);
        add(new ModuleHeader(scheduler.getName(), subtitle, Theme.DISK_ACCENT, onBack), BorderLayout.NORTH);

        // ---------- Left side: input ----------
        diskSizeField.setName("diskSizeField");
        headField.setName("headField");
        directionBox.setName("directionCombo");
        queueArea.setName("queueArea");
        queueArea.setLineWrap(true);
        queueArea.setWrapStyleWord(true);
        queueArea.setFont(Theme.font(Font.PLAIN, 15));
        queueArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateQueueCount();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateQueueCount();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateQueueCount();
            }
        });

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 0, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        addRow(form, c, 0, "Disk size (N):", diskSizeField);
        addRow(form, c, 1, "Head position:", headField);
        addRow(form, c, 2, "Direction:", directionBox);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.insets = new Insets(10, 0, 4, 0);
        form.add(new JLabel("Request queue (in arrival order):"), c);
        c.gridy = 4;
        c.insets = new Insets(0, 0, 4, 0);
        c.weightx = 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(queueArea), c);
        c.gridy = 5;
        c.weighty = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(queueCountLabel, c);
        c.gridy = 6;
        form.add(Theme.mutedLabel("<html>Separate the numbers with commas or spaces. "
                + "Cylinders run from 0 to N-1.</html>"), c);

        sampleBox = new JComboBox<>(samples.toArray(new SampleData.DiskSample[0]));
        sampleBox.setName("sampleCombo");
        FlatButton loadButton = new FlatButton("Load Sample Data", Theme.DISK_ACCENT, true);
        loadButton.setName("loadSampleButton");
        loadButton.addActionListener(e -> loadSample());
        FlatButton runButton = new FlatButton("Run Simulation", Theme.DISK_ACCENT);
        runButton.setName("runButton");
        runButton.addActionListener(e -> runSimulation());
        FlatButton resetButton = new FlatButton("Reset / Clear", Theme.NEUTRAL_BUTTON, true);
        resetButton.setName("resetButton");
        resetButton.addActionListener(e -> reset());

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.add(leftAligned(Theme.mutedLabel("Practice problem set:")));
        sampleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, sampleBox.getPreferredSize().height));
        actions.add(leftAligned(sampleBox));
        actions.add(Box.createVerticalStrut(8));
        JPanel topButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        topButtons.setOpaque(false);
        topButtons.add(loadButton);
        topButtons.add(resetButton);
        JPanel buttonRow = new JPanel(new BorderLayout(0, 8));
        buttonRow.setOpaque(false);
        buttonRow.add(topButtons, BorderLayout.NORTH);
        buttonRow.add(runButton, BorderLayout.SOUTH);
        actions.add(leftAligned(buttonRow));
        actions.add(Box.createVerticalStrut(6));
        actions.add(leftAligned(statusLabel));

        JPanel inputColumn = new JPanel(new BorderLayout(0, 12));
        inputColumn.setOpaque(false);
        inputColumn.setPreferredSize(new Dimension(430, 10));
        inputColumn.add(Theme.card("1. Enter the disk requests", form), BorderLayout.CENTER);
        inputColumn.add(Theme.card("2. Run", actions), BorderLayout.SOUTH);

        // ---------- Right side: output ----------
        sequenceArea.setEditable(false);
        sequenceArea.setLineWrap(true);
        sequenceArea.setWrapStyleWord(true);
        sequenceArea.setOpaque(false);
        sequenceArea.setFont(Theme.font(Font.BOLD, 15));
        sequenceArea.setForeground(Theme.TEXT);
        sequenceArea.setName("sequenceArea");

        JScrollPane pathScroll = new JScrollPane(pathPanel);
        pathScroll.setBorder(BorderFactory.createEmptyBorder());

        stepsModel = new DefaultTableModel(new String[] {"Step", "From", "To", "Moved", "Note"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable stepsTable = new JTable(stepsModel);
        stepsTable.setName("stepsTable");
        stepsTable.setRowHeight(26);
        stepsTable.setFont(Theme.font(Font.PLAIN, 14));
        stepsTable.getTableHeader().setFont(Theme.font(Font.BOLD, 13));
        stepsTable.getTableHeader().setReorderingAllowed(false);
        stepsTable.setFillsViewportHeight(true);
        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(JLabel.CENTER);
        int[] widths = {42, 48, 44, 62, 140};
        for (int i = 0; i < widths.length; i++) {
            stepsTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            if (i < 4) {
                stepsTable.getColumnModel().getColumn(i).setCellRenderer(centered);
            }
        }
        JScrollPane stepsScroll = new JScrollPane(stepsTable);
        stepsScroll.setPreferredSize(new Dimension(345, 200));

        JPanel middle = new JPanel(new BorderLayout(12, 0));
        middle.setOpaque(false);
        middle.add(Theme.card("Graph of the head's path", pathScroll), BorderLayout.CENTER);
        middle.add(Theme.card("Head movement for each step", stepsScroll), BorderLayout.EAST);

        JPanel tiles = new JPanel(new GridLayout(1, 4, 10, 0));
        tiles.setOpaque(false);
        tiles.add(totalTile);
        tiles.add(averageTile);
        tiles.add(requestsTile);
        tiles.add(rangeTile);

        JPanel outputColumn = new JPanel(new BorderLayout(0, 12));
        outputColumn.setOpaque(false);
        outputColumn.add(Theme.card("Order of service (seek sequence)", sequenceArea), BorderLayout.NORTH);
        outputColumn.add(middle, BorderLayout.CENTER);
        outputColumn.add(tiles, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(Theme.padding(14, 14, 14, 14));
        body.add(inputColumn, BorderLayout.WEST);
        body.add(outputColumn, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        reset();
    }

    private static void addRow(JPanel form, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 1;
        c.weightx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        form.add(field, c);
    }

    private static Component leftAligned(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    private void updateQueueCount() {
        String text = queueArea.getText().trim();
        int count = text.isEmpty() ? 0 : text.split("[,\\s]+").length;
        queueCountLabel.setText(count + (count == 1 ? " request" : " requests") + " entered (maximum "
                + InputValidator.MAX_REQUESTS + ")");
    }

    /** "Load Sample Data": copies the chosen practice problem into the inputs. */
    private void loadSample() {
        SampleData.DiskSample sample = (SampleData.DiskSample) sampleBox.getSelectedItem();
        diskSizeField.setText(String.valueOf(sample.diskSize));
        headField.setText(String.valueOf(sample.head));
        directionBox.setSelectedItem(sample.towardHigher ? UP : DOWN);
        queueArea.setText(sample.requestsText());
        clearOutput();
        statusLabel.setText("Loaded: " + sample.source + ". Click Run Simulation.");
    }

    /** "Run Simulation": validates the inputs, runs the algorithm and shows the result. */
    private void runSimulation() {
        try {
            int diskSize = InputValidator.readNumber(diskSizeField.getText(), "Disk size",
                    InputValidator.MIN_DISK_SIZE, InputValidator.MAX_DISK_SIZE);
            int head = InputValidator.readNumber(headField.getText(), "Initial head position", 0, diskSize - 1);
            int[] requests = InputValidator.readRequests(queueArea.getText(), diskSize);
            boolean towardHigher = UP.equals(directionBox.getSelectedItem());

            showResult(scheduler.run(requests, head, diskSize, towardHigher));
            statusLabel.setText("Done: " + requests.length + " requests scheduled.");
        } catch (ValidationException ex) {
            statusLabel.setText("Please fix the input and run again.");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showResult(DiskResult result) {
        StringBuilder order = new StringBuilder();
        for (int cylinder : result.served) {
            order.append(order.length() == 0 ? "" : ", ").append(cylinder);
        }
        sequenceArea.setText("Order of service: " + order
                + "\nHead path: " + result.pathText(" \u2192 ")
                + "\nTotal = " + result.movementText() + " = " + result.totalHeadMovement() + " cylinders");

        pathPanel.setResult(result);

        stepsModel.setRowCount(0);
        for (int step = 1; step <= result.steps(); step++) {
            stepsModel.addRow(new Object[] {step, result.path.get(step - 1), result.path.get(step),
                result.movement(step), result.notes.get(step - 1)});
        }
        stepsModel.addRow(new Object[] {"", "", "Total", result.totalHeadMovement(), ""});

        totalTile.show(result.totalHeadMovement() + " cylinders", "sum of " + result.steps() + " movements");
        averageTile.show(String.format(Locale.US, "%.2f", result.averageSeekDistance()),
                result.totalHeadMovement() + " / " + result.requests.length + " requests");
        requestsTile.show(String.valueOf(result.served.size()), "in the queue");
        rangeTile.show("0 - " + (result.diskSize - 1), "N = " + result.diskSize);
    }

    private void clearOutput() {
        sequenceArea.setText("The order of service and the total head movement appear here after you click "
                + "Run Simulation.");
        pathPanel.clear();
        stepsModel.setRowCount(0);
        totalTile.clear();
        averageTile.clear();
        requestsTile.clear();
        rangeTile.clear();
    }

    /** "Reset / Clear": empties every input and output; the disk size goes back to N = 200. */
    private void reset() {
        diskSizeField.setText(String.valueOf(InputValidator.DEFAULT_DISK_SIZE));
        headField.setText("");
        directionBox.setSelectedItem(UP);
        queueArea.setText("");
        updateQueueCount();
        clearOutput();
        statusLabel.setText("Enter the requests or load a practice problem.");
    }
}
