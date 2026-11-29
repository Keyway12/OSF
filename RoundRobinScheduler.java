/**
 * RoundRobinScheduler.java
 * Owner: Joelliane Dingalan
 */
public class RoundRobinScheduler {

    public int n;
    public int[] pid;
    public int[] arrival;
    public int[] burst;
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

    public void run(int[] pidIn, int[] arrivalIn, int[] burstIn, int quantum) {

        n = pidIn.length;
        pid = pidIn;
        arrival = arrivalIn;
        burst = burstIn;

        completion = new int[n];
        turnaround = new int[n];
        waiting = new int[n];
        response = new int[n];

        int[] remaining = new int[n];
        int[] firstStart = new int[n];
        int totalBurst = 0;
        for (int i = 0; i < n; i++) {
            remaining[i] = burst[i];
            firstStart[i] = -1;
            totalBurst = totalBurst + burst[i];
        }

        ganttLabel = new String[totalBurst + n + 1];
        ganttStart = new int[totalBurst + n + 1];
        ganttEnd = new int[totalBurst + n + 1];
        ganttCount = 0;

        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                int a = order[j];
                int b = order[j + 1];
                boolean swap = false;
                if (arrival[a] > arrival[b]) {
                    swap = true;
                } else if (arrival[a] == arrival[b] && pid[a] > pid[b]) {
                    swap = true;
                }
                if (swap) {
                    order[j] = b;
                    order[j + 1] = a;
                }
            }
        }

        int[] queue = new int[n];
        int front = 0;
        int count = 0;

        int time = 0;
        int next = 0;
        int finished = 0; 

        while (finished < n) {

            while (next < n && arrival[order[next]] <= time) {
                queue[(front + count) % n] = order[next];
                count++;
                next++;
            }

            if (count == 0) {
                int jumpTo = arrival[order[next]];
                addGantt("IDLE", time, jumpTo);
                time = jumpTo;
                continue; 
            }

            int cur = queue[front];
            front = (front + 1) % n;
            count--;

            if (firstStart[cur] == -1) {
                firstStart[cur] = time;
            }

            int slice = quantum;
            if (remaining[cur] < quantum) {
                slice = remaining[cur];
            }
            addGantt("P" + pid[cur], time, time + slice);
            time = time + slice;
            remaining[cur] = remaining[cur] - slice;

            while (next < n && arrival[order[next]] <= time) {
                queue[(front + count) % n] = order[next];
                count++;
                next++;
            }

            if (remaining[cur] > 0) {
                queue[(front + count) % n] = cur;
                count++;
            } else {
                completion[cur] = time;
                finished++;
            }
        }

        totalTime = time;

        double sumCT = 0, sumTAT = 0, sumWT = 0, sumRT = 0;
        for (int i = 0; i < n; i++) {
            turnaround[i] = completion[i] - arrival[i];
            waiting[i] = turnaround[i] - burst[i];
            response[i] = firstStart[i] - arrival[i];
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

    private void addGantt(String label, int start, int end) {
        if (ganttCount > 0) {
            int last = ganttCount - 1;
            if (ganttLabel[last].equals(label) && ganttEnd[last] == start) {
                ganttEnd[last] = end;
                return;
            }
        }
        ganttLabel[ganttCount] = label;
        ganttStart[ganttCount] = start;
        ganttEnd[ganttCount] = end;
        ganttCount++;
    }
}
