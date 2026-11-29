package cpu;

public class CPUStatistics {
    public static void calculate(CPUResult result) {
        double ct = 0;
        double tat = 0;
        double wt = 0;
        double rt = 0;
        double burst = 0;
        int totalTime = 0;

        for (CPUProcess p : result.processes) {
            ct += p.completion;
            tat += p.turnaround();
            wt += p.waiting();
            rt += p.response();
            burst += p.burst;

            totalTime = Math.max(totalTime, p.completion);
        }

        int count = result.processes.size();

        if (count == 0) {
            return;
        }

        result.averageCT = ct / count;
        result.averageTAT = tat / count;
        result.averageWT = wt / count;
        result.averageRT = rt / count;

        result.totalTime = totalTime;

        result.utilization = totalTime > 0
                ? burst / totalTime * 100 : 0;

        result.throughput = totalTime > 0
                ? (double) count / totalTime : 0;
    }
}