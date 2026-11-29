//Owner: Yamada, Hidemi A.

public class PriorityNonPreemptiveScheduler {

    public boolean higherNumberFirst = false;

    public int n;
    public int[] pid;
    public int[] arrival;
    public int[] burst;
    public int[] priority;
    public int[] start;
    public int[] completion;
    public int[] turnaround;
    public int[] waiting;
    public int[] response;

    public int ganttCount;
    public String[] ganttLabel;
    public int[] ganttStart;
    public int[] ganttEnd;

    public int totalTime;
    public double avgCompletion;
    public double avgTurnaround;
    public double avgWaiting;
    public double avgResponse;
    public double cpuUtilization;
    public double throughput;

    public void run(int[] pidIn, int[] arrivalIn, int[] burstIn, int[] priorityIn) {

        n = pidIn.length;
        pid = pidIn;
        arrival = arrivalIn;
        burst = burstIn;
        priority = priorityIn;

        start = new int[n];
        completion = new int[n];
        turnaround = new int[n];
        waiting = new int[n];
        response = new int[n];

        boolean[] done = new boolean[n];
        int totalBurst = 0;
        for (int i = 0; i < n; i++) {
            done[i] = false;
            totalBurst = totalBurst + burst[i];
        }

        ganttLabel = new String[2 * n];
        ganttStart = new int[2 * n];
        ganttEnd = new int[2 * n];
        ganttCount = 0;

        int time = 0;
        int finished = 0;

        while (finished < n) {

            int best = -1;
            for (int i = 0; i < n; i++) {
                if (!done[i] && arrival[i] <= time) {
                    if (best == -1 || isBetter(i, best)) {
                        best = i;
                    }
                }
            }

            if (best == -1) {
                int jumpTo = -1;
                for (int i = 0; i < n; i++) {
                    if (!done[i]) {
                        if (jumpTo == -1 || arrival[i] < jumpTo) {
                            jumpTo = arrival[i];
                        }
                    }
                }
                addGantt("IDLE", time, jumpTo);
                time = jumpTo;
            } else {
                start[best] = time;
                addGantt("P" + pid[best], time, time + burst[best]);
                time = time + burst[best];
                completion[best] = time;
                done[best] = true;
                finished++;
            }
        }

        totalTime = time;

        double sumCT = 0, sumTAT = 0, sumWT = 0, sumRT = 0;
        for (int i = 0; i < n; i++) {
            turnaround[i] = completion[i] - arrival[i];
            waiting[i] = turnaround[i] - burst[i];
            response[i] = start[i] - arrival[i];
            sumCT = sumCT + completion[i];
            sumTAT = sumTAT + turnaround[i];
            sumWT = sumWT + waiting[i];
            sumRT = sumRT + response[i];
        }
        avgCompletion = sumCT / n;
        avgTurnaround = sumTAT / n;
        avgWaiting = sumWT / n;
        avgResponse = sumRT / n;
        cpuUtilization = (double) totalBurst / totalTime * 100;
        throughput = (double) n / totalTime;
    }

    private boolean isBetter(int a, int b) {
        if (priority[a] != priority[b]) {
            if (higherNumberFirst) {
                return priority[a] > priority[b];
            }
            return priority[a] < priority[b];
        }
        if (arrival[a] != arrival[b]) {
            return arrival[a] < arrival[b];
        }
        return pid[a] < pid[b];
    }

    private void addGantt(String label, int startTime, int endTime) {
        ganttLabel[ganttCount] = label;
        ganttStart[ganttCount] = startTime;
        ganttEnd[ganttCount] = endTime;
        ganttCount++;
    }
}