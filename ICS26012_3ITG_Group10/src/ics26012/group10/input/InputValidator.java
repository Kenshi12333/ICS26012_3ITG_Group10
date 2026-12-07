package ics26012.group10.input;

import ics26012.group10.cpu.Process;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks what the user typed before anything is scheduled. Empty, negative,
 * non-numeric and out-of-range values produce a clear message instead of a
 * crash.
 *
 * Owner: Faith (Testing Lead)
 */
public class InputValidator {

    public static final int MAX_PROCESSES = 20;
    public static final int MAX_TIME = 999;
    public static final int MAX_PRIORITY = 99;
    public static final int MAX_PID_LENGTH = 10;

    public static final int DEFAULT_DISK_SIZE = 200;
    public static final int MIN_DISK_SIZE = 2;
    public static final int MAX_DISK_SIZE = 10000;
    public static final int MAX_REQUESTS = 100;

    /**
     * Reads one whole number and checks that it is between min and max.
     * 'field' names the value in the error message, e.g. "P2 - Burst time".
     */
    public static int readNumber(String text, String field, int min, int max) throws ValidationException {
        text = (text == null) ? "" : text.trim();
        if (text.isEmpty()) {
            throw new ValidationException(field + " is empty.");
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number from " + min + " to " + max
                    + " (you entered \"" + text + "\").");
        }
        if (value < 0) {
            throw new ValidationException(field + " cannot be negative (you entered " + value + ").");
        }
        if (value < min || value > max) {
            throw new ValidationException(field + " must be from " + min + " to " + max
                    + " (you entered " + value + ").");
        }
        return value;
    }

    /**
     * Reads the process table. Each row is {PID, arrival, burst, priority}.
     * The priority is only checked when the algorithm uses it.
     */
    public static List<Process> readProcesses(List<String[]> rows, boolean usesPriority)
            throws ValidationException {
        if (rows.isEmpty() || rows.size() > MAX_PROCESSES) {
            throw new ValidationException("Number of processes must be from 1 to " + MAX_PROCESSES + ".");
        }
        List<Process> processes = new ArrayList<>();
        List<String> usedPids = new ArrayList<>();

        for (int r = 0; r < rows.size(); r++) {
            String[] row = rows.get(r);
            String pid = (row[0] == null) ? "" : row[0].trim();

            if (pid.isEmpty()) {
                throw new ValidationException("Row " + (r + 1) + ": the PID is empty. Enter a name such as P"
                        + (r + 1) + ".");
            }
            if (pid.length() > MAX_PID_LENGTH) {
                throw new ValidationException("Row " + (r + 1) + ": the PID \"" + pid + "\" is too long (at most "
                        + MAX_PID_LENGTH + " characters).");
            }
            if (usedPids.contains(pid.toUpperCase())) {
                throw new ValidationException("The PID \"" + pid + "\" is used more than once. "
                        + "Each process needs its own PID.");
            }
            usedPids.add(pid.toUpperCase());

            int arrival = readNumber(row[1], pid + " - Arrival time", 0, MAX_TIME);
            int burst = readNumber(row[2], pid + " - Burst time", 1, MAX_TIME);
            int priority = usesPriority ? readNumber(row[3], pid + " - Priority", 0, MAX_PRIORITY) : 0;
            processes.add(new Process(pid, arrival, burst, priority));
        }
        return processes;
    }

    /**
     * Reads the request queue: cylinder numbers separated by commas or spaces,
     * each from 0 to diskSize - 1.
     */
    public static int[] readRequests(String text, int diskSize) throws ValidationException {
        text = (text == null) ? "" : text.trim();
        if (text.isEmpty()) {
            throw new ValidationException("The request queue is empty. Enter cylinder numbers separated by "
                    + "commas or spaces, for example: 98, 183, 37");
        }
        String[] parts = text.split("[,\\s]+");
        if (parts.length > MAX_REQUESTS) {
            throw new ValidationException("Too many requests: you entered " + parts.length
                    + ", the maximum is " + MAX_REQUESTS + ".");
        }
        int[] requests = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            requests[i] = readNumber(parts[i], "Request #" + (i + 1), 0, diskSize - 1);
        }
        return requests;
    }
}
