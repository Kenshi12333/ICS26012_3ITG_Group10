package ics26012.group10.cpu;

import java.util.ArrayList;
import java.util.List;


public class SRTF implements CpuScheduler {

    @Override
    public String getName() {
        return "Shortest Remaining Time First (SRTF)";
    }

    @Override
    public boolean usesPriority() {
        return false;
    }

    @Override
    public CpuResult run(List<Process> processes) {
        int n = processes.size();
        List<GanttBlock> gantt = new ArrayList<>();

        // remaining[i] = how much CPU time process i still needs (starts at its burst time)
        int[] remaining = new int[n];
        for (int i = 0; i < n; i++) {
            remaining[i] = processes.get(i).burst;
        }

        int time = 0;        // the current time
        int finished = 0;    // how many processes are done
        int running = -1;    // index of the process that ran in the last time unit (-1 = none)

        while (finished < n) {

            // Step 1 and 2: find the arrived, unfinished process with the least remaining time.
            int shortest = -1;
            for (int i = 0; i < n; i++) {
                Process p = processes.get(i);
                if (p.arrival > time || remaining[i] == 0) {
                    continue;   // not arrived yet, or already finished
                }
                if (shortest == -1
                        || remaining[i] < remaining[shortest]
                        || (remaining[i] == remaining[shortest] && p.arrival < processes.get(shortest).arrival)) {
                    shortest = i;   // (equal arrival too? we keep the one found first = lower PID)
                }
            }

            // No process has arrived yet: the CPU is idle for this time unit.
            if (shortest == -1) {
                GanttBlock.add(gantt, GanttBlock.IDLE, time, time + 1);
                time++;
                continue;
            }

            // Preemption rule: if the running process is not finished and the other
            // process is NOT strictly shorter, the running process keeps the CPU.
            if (running != -1 && remaining[running] > 0 && remaining[shortest] >= remaining[running]) {
                shortest = running;
            }
            running = shortest;

            // Step 3: run the chosen process for 1 time unit.
            GanttBlock.add(gantt, processes.get(running).pid, time, time + 1);
            remaining[running]--;
            time++;

            if (remaining[running] == 0) {
                finished++;   // this process is done
            }
        }

        // The completion, turnaround, waiting and response times are computed from the Gantt chart.
        return new CpuResult(getName(), processes, gantt);
    }
}
