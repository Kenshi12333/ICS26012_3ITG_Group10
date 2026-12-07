package ics26012.group10.cpu;

import java.util.List;

/**
 * Computes every CPU output from the finished Gantt chart: completion,
 * turnaround, waiting and response time per process, their averages, CPU
 * utilization and throughput. Both CPU algorithms use this same class, so the
 * formulas are always computed the same way.
 *
 * Formulas (Convention 4.3):
 *   Turnaround  = Completion - Arrival
 *   Waiting     = Turnaround - Burst
 *   Response    = First time on the CPU - Arrival
 *   Utilization = busy time / total time x 100
 *   Throughput  = number of processes / total time
 *
 */
public class CpuResult {

    public final String algorithm;
    public final List<Process> processes;
    public final List<GanttBlock> gantt;

    // One value per process, in the same order as the input table.
    public final int[] completion;
    public final int[] turnaround;
    public final int[] waiting;
    public final int[] response;

    public final int totalTime;   // from time 0 until the last process finishes
    public final int busyTime;    // time units in which the CPU was not idle

    public CpuResult(String algorithm, List<Process> processes, List<GanttBlock> gantt) {
        this.algorithm = algorithm;
        this.processes = processes;
        this.gantt = gantt;

        int n = processes.size();
        completion = new int[n];
        turnaround = new int[n];
        waiting = new int[n];
        response = new int[n];

        for (int i = 0; i < n; i++) {
            Process p = processes.get(i);
            int firstStart = -1;
            for (GanttBlock block : gantt) {
                if (block.pid.equals(p.pid)) {
                    if (firstStart == -1) {
                        firstStart = block.start;   // first time this process got the CPU
                    }
                    completion[i] = block.end;      // the last block of the process is when it finishes
                }
            }
            turnaround[i] = completion[i] - p.arrival;
            waiting[i] = turnaround[i] - p.burst;
            response[i] = firstStart - p.arrival;
        }

        int busy = 0;
        for (GanttBlock block : gantt) {
            if (!block.isIdle()) {
                busy += block.end - block.start;
            }
        }
        busyTime = busy;
        totalTime = gantt.get(gantt.size() - 1).end;
    }

    public int count() {
        return processes.size();
    }

    public static int sum(int[] values) {
        int total = 0;
        for (int value : values) {
            total += value;
        }
        return total;
    }

    public double averageTurnaround() {
        return (double) sum(turnaround) / count();
    }

    public double averageWaiting() {
        return (double) sum(waiting) / count();
    }

    public double averageResponse() {
        return (double) sum(response) / count();
    }

    public double cpuUtilization() {
        return busyTime * 100.0 / totalTime;
    }

    public double throughput() {
        return (double) count() / totalTime;
    }

    /** The Gantt chart as text, e.g. "P1(0-1) P2(1-4)". */
    public String ganttText() {
        StringBuilder text = new StringBuilder();
        for (GanttBlock block : gantt) {
            text.append(text.length() == 0 ? "" : " ").append(block);
        }
        return text.toString();
    }
}
