/**
 * SSTF.java
 * Owner: [Your Name]
 *
 * Shortest Seek Time First (SSTF) disk scheduling.
 * Rules: ties go to the lower cylinder, duplicates are served one after another.
 * Logic only. No user interface code here.
 */
public class SSTF {

    // RESULTS
    public int startHead;       // initial head position
    public int[] order;         // cylinders in the order they were served
    public int[] movement;      // head movement for each step
    public int total;           // total head movement
    public double average;      // average seek distance

    // Runs SSTF.
    public void run(int[] requests, int head) {

        int n = requests.length;
        startHead = head;
        order = new int[n];
        movement = new int[n];
        total = 0;

        // served[i] is true once request i has been served
        boolean[] served = new boolean[n];
        int current = head;

        for (int step = 0; step < n; step++) {

            // find the closest request that is not served yet
            int best = -1;
            for (int i = 0; i < n; i++) {
                if (served[i]) {
                    continue;
                }
                if (best == -1) {
                    best = i;
                } else {
                    int distI = Math.abs(requests[i] - current);
                    int distBest = Math.abs(requests[best] - current);
                    if (distI < distBest) {
                        best = i;
                    } else if (distI == distBest && requests[i] < requests[best]) {
                        best = i;   // tie: the lower cylinder goes first
                    }
                }
            }

            // move the head to it
            served[best] = true;
            order[step] = requests[best];
            movement[step] = Math.abs(requests[best] - current);
            total = total + movement[step];
            current = requests[best];
        }

        average = (double) total / n;
    }
}

//todo:
//remove sample problem in sstf panel
//re-upload lianne's new code
//combine all algos into one
//make script and video