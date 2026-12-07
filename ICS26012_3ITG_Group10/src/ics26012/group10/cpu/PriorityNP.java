package ics26012.group10.cpu;

import java.util.ArrayList;
import java.util.List;


public class PriorityNP implements CpuScheduler {

    @Override
    public String getName() {
        return "Priority (Non-preemptive)";
    }

    @Override
    public boolean usesPriority() {
        return true;
    }

    @Override
    public CpuResult run(List<Process> processes) {
        int n = processes.size();
        List<GanttBlock> gantt = new ArrayList<>();
        boolean[] done = new boolean[n];   // done[i] = true once process i has run

        int time = 0;        // the current time
        int finished = 0;    // how many processes are done

        while (finished < n) {

            // Step 1 and 2: find the arrived process (not yet run) with the highest priority.
            int best = -1;
            for (int i = 0; i < n; i++) {
                Process p = processes.get(i);
                if (p.arrival > time || done[i]) {
                    continue;   // not arrived yet, or already finished
                }
                if (best == -1
                        || p.priority < processes.get(best).priority
                        || (p.priority == processes.get(best).priority && p.arrival < processes.get(best).arrival)) {
                    best = i;   // (equal arrival too? we keep the one found first = lower PID)
                }
            }

            // No process has arrived yet: the CPU is idle until the next arrival.
            if (best == -1) {
                int nextArrival = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!done[i] && processes.get(i).arrival < nextArrival) {
                        nextArrival = processes.get(i).arrival;
                    }
                }
                GanttBlock.add(gantt, GanttBlock.IDLE, time, nextArrival);
                time = nextArrival;
                continue;
            }

            // Step 3: run the chosen process for its WHOLE burst (no preemption).
            Process p = processes.get(best);
            GanttBlock.add(gantt, p.pid, time, time + p.burst);
            time += p.burst;
            done[best] = true;
            finished++;
        }

        // The completion, turnaround, waiting and response times are computed from the Gantt chart.
        return new CpuResult(getName(), processes, gantt);
    }
}
