package ics26012.group10.disk;

import java.util.Arrays;

/**
 * SCAN DISK SCHEDULING (also called the Elevator algorithm)
 *
 * Owner: Luis (Video Lead)
 *
 * Idea: the head works like an elevator. It moves in one direction and serves
 * every request it passes, goes all the way to the END of the disk, then turns
 * around and serves the remaining requests on the way back.
 *
 * Steps (moving toward the higher end, e.g. toward 199):
 *   1. Sort the requests from lowest to highest.
 *   2. Going up: serve every request at or above the head, lowest first.
 *   3. Keep going to the last cylinder (N-1), even if no request is there.
 *   4. Turn around: serve the requests below the head, highest first.
 * Moving toward 0 is the mirror image (serve downward, go to 0, turn around).
 *
 * Rules (Convention 4.3):
 *   - Cylinders run from 0 to N-1 (default N = 200).
 *   - SCAN travels to the physical end of the disk before turning around.
 *   - Duplicate requests are served one after the other (0 movement).
 *   - Total head movement = sum of |next - current| starting from the head.
 */
public class Scan implements DiskScheduler {

    @Override
    public String getName() {
        return "SCAN (Elevator)";
    }

    @Override
    public DiskResult run(int[] requests, int head, int diskSize, boolean towardHigher) {
        DiskResult result = new DiskResult(getName(), requests, head, diskSize, towardHigher);
        int lastCylinder = diskSize - 1;

        // Step 1: sort the requests from lowest to highest cylinder.
        int[] sorted = requests.clone();
        Arrays.sort(sorted);

        if (towardHigher) {
            // Step 2: going UP - serve the requests at or above the head, lowest first.
            for (int i = 0; i < sorted.length; i++) {
                if (sorted[i] >= head) {
                    result.serve(sorted[i]);
                }
            }
            // Step 3: continue to the last cylinder (the physical end of the disk).
            result.goToEnd(lastCylinder);
            // Step 4: turn around - going DOWN, serve the requests below the head, highest first.
            for (int i = sorted.length - 1; i >= 0; i--) {
                if (sorted[i] < head) {
                    result.serve(sorted[i]);
                }
            }
        } else {
            // Step 2: going DOWN - serve the requests at or below the head, highest first.
            for (int i = sorted.length - 1; i >= 0; i--) {
                if (sorted[i] <= head) {
                    result.serve(sorted[i]);
                }
            }
            // Step 3: continue to cylinder 0 (the physical end of the disk).
            result.goToEnd(0);
            // Step 4: turn around - going UP, serve the requests above the head, lowest first.
            for (int i = 0; i < sorted.length; i++) {
                if (sorted[i] > head) {
                    result.serve(sorted[i]);
                }
            }
        }
        return result;
    }
}
