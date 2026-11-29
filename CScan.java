// Owner: Kyla Marie C. Magisa
// (CScan_Algo and CScan_Results are merged into this one class)

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * C-SCAN disk scheduling.
 * Logic only. No user interface code here.
 *
 * Usage: CScan scan = new CScan();
 *        scan.run(head, diskSize, requests, CScan.Direction.UP);
 *        then read the results with the get methods.
 */
public class CScan {

    public enum Direction { UP, DOWN }

    // RESULTS
    private int initialHead;
    private int trackSize;
    private List<Integer> seekSequence = new ArrayList<>();
    private List<Integer> stepMovements = new ArrayList<>();
    private int totalMovement;
    private double avgSeekDistance;

    // Runs C-SCAN. Throws IllegalArgumentException with a clear message for bad input.
    public void run(int head, int diskSize, List<Integer> requests, Direction direction) {

        if (diskSize <= 0) {
            throw new IllegalArgumentException("Track size must be greater than 0.");
        }
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Please enter at least one request.");
        }
        if (direction == null) {
            direction = Direction.UP;
        }

        int maxCylinder = diskSize - 1;

        if (head < 0 || head > maxCylinder) {
            throw new IllegalArgumentException(
                    "Initial head must be between 0 and " + maxCylinder + ".");
        }
        for (int req : requests) {
            if (req < 0 || req > maxCylinder) {
                throw new IllegalArgumentException(
                        "Request " + req + " is out of range (0 to " + maxCylinder + ").");
            }
        }

        boolean movingUp = (direction == Direction.UP);

        List<Integer> firstSweep = new ArrayList<>();
        List<Integer> secondSweep = new ArrayList<>();

        for (int req : requests) {
            if (movingUp ? req >= head : req <= head) {
                firstSweep.add(req);
            } else {
                secondSweep.add(req);
            }
        }

        Collections.sort(firstSweep);
        Collections.sort(secondSweep);

        if (!movingUp) {
            Collections.reverse(firstSweep);
            Collections.reverse(secondSweep);
        }

        int sweepEnd = movingUp ? maxCylinder : 0;     // physical end the head travels to
        int wrapTarget = movingUp ? 0 : maxCylinder;   // opposite end the head jumps to

        List<Integer> sequence = new ArrayList<>();
        List<Integer> movements = new ArrayList<>();

        int current = head;
        int total = 0;

        // 1. Move through the requests ahead of the head
        for (int req : firstSweep) {
            int move = Math.abs(req - current);
            movements.add(move);
            total += move;
            current = req;
            sequence.add(current);
        }

        // 2. Always go to the physical end of the disk (pure C-SCAN)
        if (current != sweepEnd) {
            int moveToEnd = Math.abs(sweepEnd - current);
            movements.add(moveToEnd);
            total += moveToEnd;
            current = sweepEnd;
            sequence.add(current);
        }

        // 3. Always jump to the opposite end (the return jump is counted)
        int wrapMove = Math.abs(wrapTarget - current);
        movements.add(wrapMove);
        total += wrapMove;
        current = wrapTarget;
        sequence.add(current);

        // 4. Move through the remaining requests in the same direction
        for (int req : secondSweep) {
            int move = Math.abs(req - current);
            movements.add(move);
            total += move;
            current = req;
            sequence.add(current);
        }

        initialHead = head;
        trackSize = diskSize;
        seekSequence = sequence;
        stepMovements = movements;
        totalMovement = total;
        avgSeekDistance = (double) total / movements.size();
    }

    public int getInitialHead() {
        return initialHead;
    }

    public int getTrackSize() {
        return trackSize;
    }

    public List<Integer> getSeekSequence() {
        return Collections.unmodifiableList(seekSequence);
    }

    public List<Integer> getStepMovements() {
        return Collections.unmodifiableList(stepMovements);
    }

    public int getTotalMovement() {
        return totalMovement;
    }

    public double getAvgSeekDistance() {
        return avgSeekDistance;
    }

    // The head position first, then every stop (used to draw the path graph).
    public List<Integer> getPathForGraph() {
        List<Integer> path = new ArrayList<>();
        path.add(initialHead);
        path.addAll(seekSequence);
        return path;
    }
}
