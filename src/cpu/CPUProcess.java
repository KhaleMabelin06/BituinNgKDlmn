package cpu;

public class CPUProcess {
    public String id;
    public int arrival;
    public int burst;
    public int remaining;
    public int completion;
    public int queue;
    public int priority;
    public int firstStart = -1;

    public CPUProcess(String id, int arrival, int burst) {
        this.id = id;
        this.arrival = arrival;
        this.burst = burst;
        this.remaining = burst;
    }

    public int turnaround() {
        return completion - arrival;
    }

    public int waiting() {
        return turnaround() - burst;
    }

    public int response() {
        return firstStart - arrival;
    }
}