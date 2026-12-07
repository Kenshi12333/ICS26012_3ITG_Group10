package ics26012.group10.cpu;

import java.util.List;

/**
 * The shared interface for CPU scheduling algorithms. SRTF and PriorityNP
 * both implement it, so the CPU screen can run either one the same way.
 *
 */
public interface CpuScheduler {

    /** Name shown on the screen. */
    String getName();

    /** True if the algorithm needs the Priority column. */
    boolean usesPriority();

    /** Schedules the processes and returns the Gantt chart and all the computed times. */
    CpuResult run(List<Process> processes);
}
