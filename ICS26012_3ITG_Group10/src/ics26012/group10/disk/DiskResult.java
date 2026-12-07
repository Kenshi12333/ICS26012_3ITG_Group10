package ics26012.group10.disk;

import java.util.ArrayList;
import java.util.List;

/**
 * Records where the disk head goes and computes the disk outputs: the order of
 * service, the head movement of each step, the total head movement and the
 * average seek distance. SCAN and C-SCAN both use this class, so head
 * movement is always counted the same way.
 *
 * Formulas (Convention 4.3):
 *   Movement of one step  = |next position - current position|
 *   Total head movement   = sum of all the steps (the C-SCAN jump is included)
 *   Average seek distance = total head movement / number of requests
 *
 * Shared file - maintained by Arden (Leader)
 */
public class DiskResult {

    public static final String SERVE = "Serve request";
    public static final String TO_END = "Go to end of disk";
    public static final String JUMP = "Return jump";

    public final String algorithm;
    public final int[] requests;      // the queue as entered
    public final int head;            // initial head position
    public final int diskSize;        // N; cylinders are 0 to N-1
    public final boolean towardHigher;

    public final List<Integer> path = new ArrayList<>();    // every head position, starting with the head
    public final List<String> notes = new ArrayList<>();    // why the head made each move
    public final List<Integer> served = new ArrayList<>();  // order of service (requests only)

    public DiskResult(String algorithm, int[] requests, int head, int diskSize, boolean towardHigher) {
        this.algorithm = algorithm;
        this.requests = requests;
        this.head = head;
        this.diskSize = diskSize;
        this.towardHigher = towardHigher;
        path.add(head);
    }

    /** Where the head is right now. */
    public int current() {
        return path.get(path.size() - 1);
    }

    /** Moves the head to a request and serves it. */
    public void serve(int cylinder) {
        path.add(cylinder);
        notes.add(SERVE);
        served.add(cylinder);
    }

    /** Moves the head to an end of the disk (skipped if it is already there). */
    public void goToEnd(int endCylinder) {
        if (current() != endCylinder) {
            path.add(endCylinder);
            notes.add(TO_END);
        }
    }

    /** The C-SCAN return jump to the other end. Nothing is served, but the distance counts. */
    public void jumpTo(int cylinder) {
        path.add(cylinder);
        notes.add(JUMP);
    }

    /** Head movement of step 'step' (step 1 is the first move). */
    public int movement(int step) {
        return Math.abs(path.get(step) - path.get(step - 1));
    }

    public int steps() {
        return path.size() - 1;
    }

    public int totalHeadMovement() {
        int total = 0;
        for (int step = 1; step <= steps(); step++) {
            total += movement(step);
        }
        return total;
    }

    public double averageSeekDistance() {
        return (double) totalHeadMovement() / requests.length;
    }

    /** The head path as text, e.g. "53 -> 65 -> 67". */
    public String pathText(String arrow) {
        StringBuilder text = new StringBuilder();
        for (int cylinder : path) {
            text.append(text.length() == 0 ? "" : arrow).append(cylinder);
        }
        return text.toString();
    }

    /** The calculation as text, e.g. "12 + 2 + 31". */
    public String movementText() {
        StringBuilder text = new StringBuilder();
        for (int step = 1; step <= steps(); step++) {
            text.append(step == 1 ? "" : " + ").append(movement(step));
        }
        return text.toString();
    }
}
