package ics26012.group10;

import ics26012.group10.ui.MainFrame;

import javax.swing.JOptionPane;

/**
 * Starts the CPU & Disk Scheduling Simulator.
 * ICS26012 - Operating Systems | 3ITG | Group 10
 *
 * Shared file - maintained by Arden (Leader)
 */
public class Main {

    public static void main(String[] args) {
        // Safety net: if anything unexpected goes wrong, show a message instead of crashing silently.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                JOptionPane.showMessageDialog(null, "Something went wrong: " + error,
                        "Unexpected error", JOptionPane.ERROR_MESSAGE));
        MainFrame.launch();
    }
}
