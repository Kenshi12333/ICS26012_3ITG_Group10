package ics26012.group10.test;

import ics26012.group10.cpu.CpuResult;
import ics26012.group10.cpu.CpuScheduler;
import ics26012.group10.cpu.PriorityNP;
import ics26012.group10.cpu.SRTF;
import ics26012.group10.data.SampleData;
import ics26012.group10.disk.CScan;
import ics26012.group10.disk.DiskResult;
import ics26012.group10.disk.DiskScheduler;
import ics26012.group10.disk.Scan;

import java.util.List;
import java.util.Locale;

/**
 * Runs every practice problem through the program and compares the output
 * with the answer worked out by hand (expected vs actual). The printed table
 * is the test log in Appendix C of the documentation.
 *
 * Run:  java -cp build ics26012.group10.test.TestRunner
 *
 * Owner: Faith (Testing Lead)
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        List<SampleData.CpuSample> srtf = SampleData.srtfSamples();
        List<SampleData.CpuSample> priority = SampleData.priorityNpSamples();
        List<SampleData.DiskSample> disk = SampleData.diskSamples();

        System.out.println("=== SRTF (owner: Gerome) ===");
        checkCpu(new SRTF(), srtf.get(0), "P1(0-1) P2(1-4) P4(4-5) P3(5-8) P1(8-12)", 5.50, 2.50, 0.75, 100.00);
        checkCpu(new SRTF(), srtf.get(1), "A(0-1) B(1-5) D(5-10) A(10-17) C(17-26)", 13.00, 6.50, 4.25, 100.00);
        checkCpu(new SRTF(), srtf.get(2), "P3(0-1) P1(1-3) P0(3-4) P1(4-6) P2(6-8) P4(8-11) P3(11-16)",
                7.00, 3.80, 1.60, 100.00);
        checkCpu(new SRTF(), srtf.get(3), "A(0-3) B(3-4) C(4-8) D(8-10) B(10-15)", 6.25, 2.50, 1.00, 100.00);
        checkCpu(new SRTF(), srtf.get(4), "P1(0-1) P2(1-5) P1(5-11) P3(11-19)", 10.67, 4.33, 3.00, 100.00);
        checkCpu(new SRTF(), srtf.get(5), "P1(0-6) P4(6-9) P3(9-16) P2(16-24)", 11.00, 5.00, 5.00, 100.00);
        checkCpu(new SRTF(), srtf.get(6), "P1(0-2) Idle(2-4) P2(4-5) P4(5-6) P2(6-8) P3(8-11)",
                3.50, 1.25, 1.00, 81.82);
        checkCpu(new SRTF(), srtf.get(7), "Idle(0-3) P1(3-8)", 5.00, 0.00, 0.00, 62.50);

        System.out.println("\n=== Priority, non-preemptive (owner: Arden) ===");
        checkCpu(new PriorityNP(), priority.get(0), "P2(0-1) P5(1-6) P1(6-16) P3(16-18) P4(18-19)",
                12.00, 8.20, 8.20, 100.00);
        checkCpu(new PriorityNP(), priority.get(1), "P1(0-4) P2(4-7) P3(7-8) P4(8-13) P5(13-15)",
                7.40, 4.40, 4.40, 100.00);
        checkCpu(new PriorityNP(), priority.get(2), "P4(0-7) P2(7-12) P3(12-20) P1(20-24) P5(24-27)",
                18.00, 12.60, 12.60, 100.00);
        checkCpu(new PriorityNP(), priority.get(3), "P1(0-3) P2(3-7) P3(7-9) Idle(9-10) P4(10-12)",
                4.75, 2.00, 2.00, 91.67);
        checkCpu(new PriorityNP(), priority.get(4), "Idle(0-3) P1(3-8)", 5.00, 0.00, 0.00, 62.50);

        System.out.println("\n=== SCAN (owner: Luis) ===");
        checkDisk(new Scan(), disk.get(0), "53 -> 65 -> 67 -> 98 -> 122 -> 124 -> 183 -> 199 -> 37 -> 14", 331);
        checkDisk(new Scan(), disk.get(1), "50 -> 82 -> 140 -> 170 -> 190 -> 199 -> 43 -> 24 -> 16", 332);
        checkDisk(new Scan(), disk.get(2), "53 -> 98 -> 122 -> 124 -> 183 -> 199 -> 41 -> 14", 331);
        checkDisk(new Scan(), disk.get(3), "53 -> 37 -> 14 -> 0 -> 65 -> 67 -> 98 -> 122 -> 124 -> 183", 236);
        checkDisk(new Scan(), disk.get(4), "99 -> 99 -> 75 -> 40 -> 40 -> 0", 99);
        checkDisk(new Scan(), disk.get(5), "20 -> 50 -> 90 -> 199", 179);

        System.out.println("\n=== C-SCAN (owner: Faith) ===");
        checkDisk(new CScan(), disk.get(0), "53 -> 65 -> 67 -> 98 -> 122 -> 124 -> 183 -> 199 -> 0 -> 14 -> 37", 382);
        checkDisk(new CScan(), disk.get(1), "50 -> 82 -> 140 -> 170 -> 190 -> 199 -> 0 -> 16 -> 24 -> 43", 391);
        checkDisk(new CScan(), disk.get(2), "53 -> 98 -> 122 -> 124 -> 183 -> 199 -> 0 -> 14 -> 41", 386);
        checkDisk(new CScan(), disk.get(3),
                "53 -> 37 -> 14 -> 0 -> 199 -> 183 -> 124 -> 122 -> 98 -> 67 -> 65", 386);
        checkDisk(new CScan(), disk.get(4), "99 -> 99 -> 0 -> 0 -> 40 -> 40 -> 75", 174);
        checkDisk(new CScan(), disk.get(5), "20 -> 50 -> 90 -> 199", 179);

        System.out.println("\nRESULT: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void checkCpu(CpuScheduler algorithm, SampleData.CpuSample sample, String expectedGantt,
                                 double expectedTat, double expectedWt, double expectedRt, double expectedUtil) {
        CpuResult actual = algorithm.run(sample.processes);
        boolean ok = actual.ganttText().equals(expectedGantt)
                && same(actual.averageTurnaround(), expectedTat)
                && same(actual.averageWaiting(), expectedWt)
                && same(actual.averageResponse(), expectedRt)
                && same(actual.cpuUtilization(), expectedUtil);
        report(ok, sample.title,
                "expected " + expectedGantt + " | TAT " + f(expectedTat) + " WT " + f(expectedWt)
                        + " RT " + f(expectedRt) + " CPU " + f(expectedUtil) + "%",
                "actual   " + actual.ganttText() + " | TAT " + f(actual.averageTurnaround())
                        + " WT " + f(actual.averageWaiting()) + " RT " + f(actual.averageResponse())
                        + " CPU " + f(actual.cpuUtilization()) + "%");
    }

    private static void checkDisk(DiskScheduler algorithm, SampleData.DiskSample sample, String expectedPath,
                                  int expectedTotal) {
        DiskResult actual = algorithm.run(sample.requests, sample.head, sample.diskSize, sample.towardHigher);
        boolean ok = actual.pathText(" -> ").equals(expectedPath) && actual.totalHeadMovement() == expectedTotal;
        report(ok, sample.title,
                "expected " + expectedPath + " | total " + expectedTotal,
                "actual   " + actual.pathText(" -> ") + " | total " + actual.totalHeadMovement()
                        + " | average seek " + f(actual.averageSeekDistance()));
    }

    /** Values are compared after rounding to 2 decimal places, like the answer keys. */
    private static boolean same(double a, double b) {
        return f(a).equals(f(b));
    }

    private static String f(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static void report(boolean ok, String title, String expected, String actual) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + title);
        System.out.println("       " + expected);
        System.out.println("       " + actual);
    }
}
