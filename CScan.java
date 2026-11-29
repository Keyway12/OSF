package cscan.algorithm;

//Kyla Marie C. Magisa


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CScan_Algo {

    public enum Direction { UP, DOWN }

    public int startHead;
    public int[] order;
    public int[] movement;
    public int total;
    public double average;
    public int jumpStep = -1;

    public void run(int[] requests, int head, int diskSize) {
        run(requests, head, diskSize, Direction.UP);
    }

    public void run(int[] requests, int head, int diskSize, Direction direction) {

        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be greater than 0.");
        }
        if (requests == null || requests.length == 0) {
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

        int sweepEnd = movingUp ? maxCylinder : 0;
        int wrapTarget = movingUp ? 0 : maxCylinder;

        List<Integer> seekSequence = new ArrayList<>();
        List<Integer> stepMovements = new ArrayList<>();

        int current = head;
        int totalMovement = 0;

        // 1. Move through the requests ahead of the head
        for (int req : firstSweep) {
            int move = Math.abs(req - current);
            stepMovements.add(move);
            totalMovement += move;
            current = req;
            seekSequence.add(current);
        }

        // 2. Go to the physical end of the disk
        if (current != sweepEnd) {
            int moveToEnd = Math.abs(sweepEnd - current);
            stepMovements.add(moveToEnd);
            totalMovement += moveToEnd;
            current = sweepEnd;
            seekSequence.add(current);
        }

        // 3. Jump to the opposite end (the return jump is counted)
        jumpStep = seekSequence.size();
        int wrapMove = Math.abs(wrapTarget - current);
        stepMovements.add(wrapMove);
        totalMovement += wrapMove;
        current = wrapTarget;
        seekSequence.add(current);

        // 4. Move through the remaining requests in the same direction
        for (int req : secondSweep) {
            int move = Math.abs(req - current);
            stepMovements.add(move);
            totalMovement += move;
            current = req;
            seekSequence.add(current);
        }

        startHead = head;
        order = toArray(seekSequence);
        movement = toArray(stepMovements);
        total = totalMovement;
        average = (double) totalMovement / stepMovements.size();
    }

    private static int[] toArray(List<Integer> list) {
        int[] array = new int[list.size()];
        for (int i = 0; i < array.length; i++) {
            array[i] = list.get(i);
        }
        return array;
    }
}
