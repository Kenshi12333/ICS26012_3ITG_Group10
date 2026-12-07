package ics26012.group10.disk;

import java.util.Arrays;

/**
 * C-SCAN DISK SCHEDULING (Circular SCAN)
 *
 * Owner: Faith (Testing Lead)
 *
 * Idea: like SCAN, but requests are served in ONE direction only. The head
 * moves toward one end serving requests, goes all the way to the END of the
 * disk, then JUMPS straight back to the other end without serving anything,
 * and continues in the same direction. The disk is treated like a circle.
 *
 * Steps (moving toward the higher end, e.g. toward 199):
 *   1. Sort the requests from lowest to highest.
 *   2. Going up: serve every request at or above the head, lowest first.
 *   3. Keep going to the last cylinder (N-1), even if no request is there.
 *   4. If requests are left below the head: jump from N-1 to cylinder 0
 *      (the jump IS counted), then keep going up and serve them, lowest first.
 * Moving toward 0 is the mirror image (serve downward, go to 0, jump to N-1,
 * keep going down).
 *
 * Rules (Convention 4.3):
 *   - Cylinders run from 0 to N-1 (default N = 200).
 *   - C-SCAN travels to the physical end of the disk before jumping.
 *   - The return jump is counted in the total head movement and shown in the path.
 *   - Duplicate requests are served one after the other (0 movement).
 */
public class CScan implements DiskScheduler {

    @Override
    public String getName() {
        return "C-SCAN (Circular SCAN)";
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
            // Step 4: if requests are left below the head, jump to 0 and keep going UP.
            if (sorted[0] < head) {
                result.jumpTo(0);
                for (int i = 0; i < sorted.length; i++) {
                    if (sorted[i] < head) {
                        result.serve(sorted[i]);
                    }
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
            // Step 4: if requests are left above the head, jump to N-1 and keep going DOWN.
            if (sorted[sorted.length - 1] > head) {
                result.jumpTo(lastCylinder);
                for (int i = sorted.length - 1; i >= 0; i--) {
                    if (sorted[i] > head) {
                        result.serve(sorted[i]);
                    }
                }
            }
        }
        return result;
    }
}
