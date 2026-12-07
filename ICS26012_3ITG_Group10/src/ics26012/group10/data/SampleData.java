package ics26012.group10.data;

import ics26012.group10.cpu.Process;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SampleData {

    /** A named list of processes. */
    public static class CpuSample {
        public final String title;
        public final String source;
        public final List<Process> processes;

        CpuSample(String title, String source, Process... processes) {
            this.title = title;
            this.source = source;
            this.processes = Arrays.asList(processes);
        }

        @Override
        public String toString() {
            return title;   // text shown in the drop-down list
        }
    }

    /** A named disk scheduling problem. */
    public static class DiskSample {
        public final String title;
        public final String source;
        public final int diskSize;
        public final int head;
        public final boolean towardHigher;
        public final int[] requests;

        DiskSample(String title, String source, int diskSize, int head, boolean towardHigher, int... requests) {
            this.title = title;
            this.source = source;
            this.diskSize = diskSize;
            this.head = head;
            this.towardHigher = towardHigher;
            this.requests = requests;
        }

        /** The queue as the user would type it, e.g. "98, 183, 37". */
        public String requestsText() {
            StringBuilder text = new StringBuilder();
            for (int request : requests) {
                text.append(text.length() == 0 ? "" : ", ").append(request);
            }
            return text.toString();
        }

        @Override
        public String toString() {
            return title;   // text shown in the drop-down list
        }
    }

    private static Process p(String pid, int arrival, int burst) {
        return new Process(pid, arrival, burst, 0);
    }

    private static Process p(String pid, int arrival, int burst, int priority) {
        return new Process(pid, arrival, burst, priority);
    }

    /** SRTF problem sets. Practice 1 is the main worked example. */
    public static List<CpuSample> srtfSamples() {
        List<CpuSample> list = new ArrayList<>();
        list.add(new CpuSample("Practice 1 - Slide 5.28 (4 processes)", "CPU Scheduling lecture, slide 5.28",
                p("P1", 0, 5), p("P2", 1, 3), p("P3", 2, 3), p("P4", 4, 1)));
        list.add(new CpuSample("Practice 2 - Slide 5.27 (4 processes)", "CPU Scheduling lecture, slide 5.27",
                p("A", 0, 8), p("B", 1, 4), p("C", 2, 9), p("D", 3, 5)));
        list.add(new CpuSample("Practice 3 - Slide 5.21 (5 processes)", "CPU Scheduling lecture, slides 5.21-5.22",
                p("P0", 3, 1), p("P1", 1, 4), p("P2", 4, 2), p("P3", 0, 6), p("P4", 2, 3)));
        list.add(new CpuSample("Practice 4 - Slide 5.25 (4 processes)", "CPU Scheduling lecture, slide 5.25",
                p("A", 0, 3), p("B", 1, 6), p("C", 4, 4), p("D", 6, 2)));
        list.add(new CpuSample("Practice 5 - Slide 5.26 (3 processes)", "CPU Scheduling lecture, slide 5.26",
                p("P1", 0, 7), p("P2", 1, 4), p("P3", 2, 8)));
        list.add(new CpuSample("Practice 6 - Slide 5.24 (4 processes)", "CPU Scheduling lecture, slide 5.24",
                p("P1", 0, 6), p("P2", 2, 8), p("P3", 4, 7), p("P4", 5, 3)));
        list.add(new CpuSample("Edge case - idle CPU and ties", "group-made edge case",
                p("P1", 0, 2), p("P2", 4, 3), p("P3", 4, 3), p("P4", 5, 1)));
        list.add(new CpuSample("Edge case - single process", "group-made edge case",
                p("P1", 3, 5)));
        return list;
    }

    /** Priority (non-preemptive) problem sets. Practice 1 is the main worked example. */
    public static List<CpuSample> priorityNpSamples() {
        List<CpuSample> list = new ArrayList<>();
        list.add(new CpuSample("Practice 1 - Slide 5.31 (all arrive at 0)", "CPU Scheduling lecture, slide 5.31",
                p("P1", 0, 10, 3), p("P2", 0, 1, 1), p("P3", 0, 2, 4), p("P4", 0, 1, 5), p("P5", 0, 5, 2)));
        list.add(new CpuSample("Practice 2 - Slide 5.29 (with arrivals)", "CPU Scheduling lecture, slides 5.29-5.30",
                p("P1", 0, 4, 2), p("P2", 1, 3, 3), p("P3", 2, 1, 4), p("P4", 3, 5, 5), p("P5", 4, 2, 5)));
        list.add(new CpuSample("Practice 3 - Slide 5.37 (priorities only)",
                "CPU Scheduling lecture, slide 5.37 (without round robin)",
                p("P1", 0, 4, 3), p("P2", 0, 5, 2), p("P3", 0, 8, 2), p("P4", 0, 7, 1), p("P5", 0, 3, 3)));
        list.add(new CpuSample("Edge case - idle CPU and ties", "group-made edge case",
                p("P1", 0, 3, 2), p("P2", 1, 4, 1), p("P3", 1, 2, 1), p("P4", 10, 2, 3)));
        list.add(new CpuSample("Edge case - single process", "group-made edge case",
                p("P1", 3, 5, 1)));
        return list;
    }

    /** Disk problem sets (the same ones are used for SCAN and C-SCAN). Practice 1 is the main worked example. */
    public static List<DiskSample> diskSamples() {
        List<DiskSample> list = new ArrayList<>();
        list.add(new DiskSample("Practice 1 - Worked example (head 53)",
                "Disk Scheduling Algorithms deck, worked example", 200, 53, true,
                98, 183, 37, 122, 14, 124, 65, 67));
        list.add(new DiskSample("Practice 2 - Try it yourself (head 50)",
                "Disk Scheduling Algorithms deck, practice problem", 200, 50, true,
                82, 170, 43, 140, 24, 16, 190));
        list.add(new DiskSample("Practice 3 - Class activity (head 53)",
                "disk scheduling activity sheet (N = 200, toward 199)", 200, 53, true,
                98, 183, 41, 122, 14, 124));
        list.add(new DiskSample("Practice 4 - Module 8 (toward 0)",
                "Module 8 - Secondary Storage Management", 200, 53, false,
                98, 183, 37, 122, 14, 124, 65, 67));
        list.add(new DiskSample("Edge case - head at boundary, duplicates",
                "group-made edge case", 100, 99, true,
                99, 40, 40, 75, 0));
        list.add(new DiskSample("Edge case - all requests on one side",
                "group-made edge case", 200, 20, true,
                50, 90));
        return list;
    }
}
