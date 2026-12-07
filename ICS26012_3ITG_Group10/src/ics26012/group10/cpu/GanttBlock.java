package ics26012.group10.cpu;

import java.util.List;

/**
 * One block of the Gantt chart, for example P1 from 0 to 3, or Idle from 3 to 5.
 *
 */
public class GanttBlock {

    public static final String IDLE = "Idle";

    public final String pid;   // the process that ran, or "Idle"
    public final int start;
    public int end;            // not final: a block grows when the same process keeps running

    public GanttBlock(String pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public boolean isIdle() {
        return IDLE.equals(pid);
    }

    /**
     * Adds "pid ran from start to end" to the Gantt chart. If the last block is
     * the same process and ends exactly at 'start', that block is just made
     * longer, so P1(0-1) + P1(1-2) becomes P1(0-2).
     */
    public static void add(List<GanttBlock> gantt, String pid, int start, int end) {
        if (!gantt.isEmpty()) {
            GanttBlock last = gantt.get(gantt.size() - 1);
            if (last.pid.equals(pid) && last.end == start) {
                last.end = end;
                return;
            }
        }
        gantt.add(new GanttBlock(pid, start, end));
    }

    @Override
    public String toString() {
        return pid + "(" + start + "-" + end + ")";
    }
}
