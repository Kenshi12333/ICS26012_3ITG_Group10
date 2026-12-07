package ics26012.group10.disk;

/**
 * The shared interface for disk scheduling algorithms. Scan and CScan both
 * implement it, so the disk screen can run either one the same way.
 *
 * Shared file - maintained by Arden (Leader)
 */
public interface DiskScheduler {

    /** Name shown on the screen. */
    String getName();

    /**
     * Schedules the requests and returns the head path and all the computed values.
     *
     * @param requests     cylinder numbers in the order they arrived
     * @param head         initial head position
     * @param diskSize     number of cylinders N (cylinders 0 to N-1)
     * @param towardHigher true if the head starts moving toward N-1, false if toward 0
     */
    DiskResult run(int[] requests, int head, int diskSize, boolean towardHigher);
}
