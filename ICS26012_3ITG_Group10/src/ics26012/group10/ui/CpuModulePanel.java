package ics26012.group10.ui;

import ics26012.group10.cpu.CpuResult;
import ics26012.group10.cpu.CpuScheduler;
import ics26012.group10.cpu.Process;
import ics26012.group10.data.SampleData;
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
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The screen for one CPU scheduling algorithm (used for both SRTF and
 * Priority). Left side: the input table and the buttons. Right side: the
 * Gantt chart, the results table and the averages. This class only reads the
 * input and shows the output; the algorithm itself does all the computing.
 *
 * Shared file - maintained by Arden (Leader)
 */
class CpuModulePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int DEFAULT_PROCESS_COUNT = 5;

    private final CpuScheduler scheduler;

    // Input
    private final DefaultTableModel inputModel;
    private final JTable inputTable;
    private final JSpinner countSpinner;
    private final JComboBox<SampleData.CpuSample> sampleBox;
    private final JLabel statusLabel = Theme.mutedLabel(" ");

    // Output
    private final GanttChartPanel ganttChart = new GanttChartPanel();
    private final DefaultTableModel resultModel;
    private final StatTile avgWaitingTile = new StatTile("Avg waiting time");
    private final StatTile avgTurnaroundTile = new StatTile("Avg turnaround");
    private final StatTile avgResponseTile = new StatTile("Avg response time");
    private final StatTile utilizationTile = new StatTile("CPU utilization");
    private final StatTile throughputTile = new StatTile("Throughput");

    CpuModulePanel(CpuScheduler scheduler, String subtitle, List<SampleData.CpuSample> samples, Runnable onBack) {
        super(new BorderLayout());
        this.scheduler = scheduler;
        setBackground(Theme.BACKGROUND);
        add(new ModuleHeader(scheduler.getName(), subtitle, Theme.CPU_ACCENT, onBack), BorderLayout.NORTH);

        // ---------- Left side: input ----------
        String[] inputColumns = scheduler.usesPriority()
                ? new String[] {"PID", "Arrival Time", "Burst Time", "Priority"}
                : new String[] {"PID", "Arrival Time", "Burst Time"};
        inputModel = new DefaultTableModel(inputColumns, 0);
        inputTable = new JTable(inputModel);
        inputTable.setName("processTable");
        styleTable(inputTable);
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        countSpinner = new JSpinner(new SpinnerNumberModel(DEFAULT_PROCESS_COUNT, 1, InputValidator.MAX_PROCESSES, 1));
        countSpinner.setName("processCountSpinner");
        countSpinner.addChangeListener(e -> setRowCount((Integer) countSpinner.getValue()));
        JPanel countRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        countRow.setOpaque(false);
        countRow.add(new JLabel("Number of processes (1-" + InputValidator.MAX_PROCESSES + "):  "));
        countRow.add(countSpinner);

        JScrollPane inputScroll = new JScrollPane(inputTable);
        inputScroll.setPreferredSize(new Dimension(360, 250));

        String hint = scheduler.usesPriority()
                ? "<html>Whole numbers only. A <b>lower</b> priority number means a <b>higher</b> priority. "
                    + "Ties: earlier arrival, then lower PID.</html>"
                : "<html>Whole numbers only. Ties: earlier arrival, then lower PID. "
                    + "Preempts only if strictly shorter.</html>";

        JPanel processPanel = new JPanel(new BorderLayout(0, 8));
        processPanel.setOpaque(false);
        processPanel.add(countRow, BorderLayout.NORTH);
        processPanel.add(inputScroll, BorderLayout.CENTER);
        processPanel.add(Theme.mutedLabel(hint), BorderLayout.SOUTH);

        sampleBox = new JComboBox<>(samples.toArray(new SampleData.CpuSample[0]));
        sampleBox.setName("sampleCombo");
        FlatButton loadButton = new FlatButton("Load Sample Data", Theme.CPU_ACCENT, true);
        loadButton.setName("loadSampleButton");
        loadButton.addActionListener(e -> loadSample());
        FlatButton runButton = new FlatButton("Run Simulation", Theme.CPU_ACCENT);
        runButton.setName("runButton");
        runButton.addActionListener(e -> runSimulation());
        FlatButton resetButton = new FlatButton("Reset / Clear", Theme.NEUTRAL_BUTTON, true);
        resetButton.setName("resetButton");
        resetButton.addActionListener(e -> reset());

        JPanel topButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        topButtons.setOpaque(false);
        topButtons.add(loadButton);
        topButtons.add(resetButton);
        JPanel buttonRow = new JPanel(new BorderLayout(0, 8));
        buttonRow.setOpaque(false);
        buttonRow.add(topButtons, BorderLayout.NORTH);
        buttonRow.add(runButton, BorderLayout.SOUTH);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        sampleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, sampleBox.getPreferredSize().height));
        actions.add(leftAligned(Theme.mutedLabel("Practice problem set:")));
        actions.add(leftAligned(sampleBox));
        actions.add(Box.createVerticalStrut(8));
        actions.add(leftAligned(buttonRow));
        actions.add(Box.createVerticalStrut(6));
        actions.add(leftAligned(statusLabel));

        JPanel inputSide = new JPanel(new BorderLayout(0, 12));
        inputSide.setOpaque(false);
        inputSide.setPreferredSize(new Dimension(430, 10));
        inputSide.add(Theme.card("1. Enter the processes", processPanel), BorderLayout.CENTER);
        inputSide.add(Theme.card("2. Run", actions), BorderLayout.SOUTH);

        // ---------- Right side: output ----------
        JScrollPane ganttScroll = new JScrollPane(ganttChart);
        ganttScroll.setBorder(BorderFactory.createEmptyBorder());
        ganttScroll.setPreferredSize(new Dimension(600, 112));

        List<String> resultColumns = new ArrayList<>();
        resultColumns.add("PID");
        resultColumns.add("Arrival");
        resultColumns.add("Burst");
        if (scheduler.usesPriority()) {
            resultColumns.add("Priority");
        }
        resultColumns.add("Completion");
        resultColumns.add("Turnaround");
        resultColumns.add("Waiting");
        resultColumns.add("Response");
        resultModel = new DefaultTableModel(resultColumns.toArray(new String[0]), 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // the results table is read-only
            }
        };
        JTable resultTable = new JTable(resultModel);
        resultTable.setName("resultTable");
        styleTable(resultTable);
        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(JLabel.CENTER);
        resultTable.setDefaultRenderer(Object.class, centered);

        JPanel tiles = new JPanel(new GridLayout(1, 5, 10, 0));
        tiles.setOpaque(false);
        tiles.add(avgWaitingTile);
        tiles.add(avgTurnaroundTile);
        tiles.add(avgResponseTile);
        tiles.add(utilizationTile);
        tiles.add(throughputTile);

        JPanel outputSide = new JPanel(new BorderLayout(0, 12));
        outputSide.setOpaque(false);
        outputSide.add(Theme.card("Gantt chart", ganttScroll), BorderLayout.NORTH);
        outputSide.add(Theme.card("Results per process", new JScrollPane(resultTable)), BorderLayout.CENTER);
        outputSide.add(tiles, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(Theme.padding(14, 14, 14, 14));
        body.add(inputSide, BorderLayout.WEST);
        body.add(outputSide, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        reset();
    }

    private static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(Theme.font(Font.PLAIN, 15));
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 14));
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
    }

    private static Component leftAligned(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    /** Adds or removes rows so the table has 'count' processes. New rows get the PIDs P1, P2, ... */
    private void setRowCount(int count) {
        stopEditing();
        while (inputModel.getRowCount() < count) {
            String[] row = new String[inputModel.getColumnCount()];
            row[0] = "P" + (inputModel.getRowCount() + 1);
            for (int c = 1; c < row.length; c++) {
                row[c] = "";
            }
            inputModel.addRow(row);
        }
        while (inputModel.getRowCount() > count) {
            inputModel.removeRow(inputModel.getRowCount() - 1);
        }
    }

    /** Saves the cell the user is still typing in, so its value is not lost. */
    private void stopEditing() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }

    /** "Load Sample Data": copies the chosen practice problem into the table. */
    private void loadSample() {
        SampleData.CpuSample sample = (SampleData.CpuSample) sampleBox.getSelectedItem();
        stopEditing();
        countSpinner.setValue(sample.processes.size());
        setRowCount(sample.processes.size());
        for (int i = 0; i < sample.processes.size(); i++) {
            Process p = sample.processes.get(i);
            inputModel.setValueAt(p.pid, i, 0);
            inputModel.setValueAt(String.valueOf(p.arrival), i, 1);
            inputModel.setValueAt(String.valueOf(p.burst), i, 2);
            if (scheduler.usesPriority()) {
                inputModel.setValueAt(String.valueOf(p.priority), i, 3);
            }
        }
        clearOutput();
        statusLabel.setText("Loaded: " + sample.source + ". Click Run Simulation.");
    }

    /** "Run Simulation": validates the table, runs the algorithm and shows the result. */
    private void runSimulation() {
        stopEditing();
        List<String[]> rows = new ArrayList<>();
        for (int r = 0; r < inputModel.getRowCount(); r++) {
            String[] row = new String[4];
            for (int c = 0; c < inputModel.getColumnCount(); c++) {
                Object value = inputModel.getValueAt(r, c);
                row[c] = (value == null) ? "" : value.toString();
            }
            rows.add(row);
        }
        try {
            List<Process> processes = InputValidator.readProcesses(rows, scheduler.usesPriority());
            showResult(scheduler.run(processes));
            statusLabel.setText("Done: " + processes.size() + " processes scheduled.");
        } catch (ValidationException ex) {
            statusLabel.setText("Please fix the input and run again.");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showResult(CpuResult result) {
        ganttChart.setResult(result);

        resultModel.setRowCount(0);
        for (int i = 0; i < result.count(); i++) {
            Process p = result.processes.get(i);
            List<Object> cells = new ArrayList<>();
            cells.add(p.pid);
            cells.add(p.arrival);
            cells.add(p.burst);
            if (scheduler.usesPriority()) {
                cells.add(p.priority);
            }
            cells.add(result.completion[i]);
            cells.add(result.turnaround[i]);
            cells.add(result.waiting[i]);
            cells.add(result.response[i]);
            resultModel.addRow(cells.toArray());
        }
        List<Object> averageRow = new ArrayList<>();
        averageRow.add("Average");
        while (averageRow.size() < resultModel.getColumnCount() - 3) {
            averageRow.add("");
        }
        averageRow.add(format(result.averageTurnaround()));
        averageRow.add(format(result.averageWaiting()));
        averageRow.add(format(result.averageResponse()));
        resultModel.addRow(averageRow.toArray());

        // Each tile shows the value and how it was computed, so it can be checked by hand.
        int n = result.count();
        avgWaitingTile.show(format(result.averageWaiting()), CpuResult.sum(result.waiting) + " / " + n);
        avgTurnaroundTile.show(format(result.averageTurnaround()), CpuResult.sum(result.turnaround) + " / " + n);
        avgResponseTile.show(format(result.averageResponse()), CpuResult.sum(result.response) + " / " + n);
        utilizationTile.show(format(result.cpuUtilization()) + "%",
                result.busyTime + " / " + result.totalTime + " x 100");
        throughputTile.show(format(result.throughput()) + " /unit", n + " / " + result.totalTime);
    }

    private static String format(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private void clearOutput() {
        ganttChart.clear();
        resultModel.setRowCount(0);
        avgWaitingTile.clear();
        avgTurnaroundTile.clear();
        avgResponseTile.clear();
        utilizationTile.clear();
        throughputTile.clear();
    }

    /** "Reset / Clear": empties every input and output and goes back to five empty rows. */
    private void reset() {
        stopEditing();
        inputModel.setRowCount(0);
        countSpinner.setValue(DEFAULT_PROCESS_COUNT);
        setRowCount(DEFAULT_PROCESS_COUNT);
        clearOutput();
        statusLabel.setText("Enter the processes or load a practice problem.");
    }
}
