package ics26012.group10.cpu;

/**
 * One process from the input table.
 *
 */
public class Process {

    public final String pid;      // name of the process, e.g. "P1"
    public final int arrival;     // arrival time
    public final int burst;       // CPU burst time
    public final int priority;    // lower number = higher priority (only used by Priority scheduling)

    public Process(String pid, int arrival, int burst, int priority) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
    }
}
