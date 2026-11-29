package cpu;

import java.util.*;

public class CPUResult {
    public List<CPUProcess> processes = new ArrayList<>();
    public List<Segment> timeline = new ArrayList<>();

    public double averageCT;
    public double averageTAT;
    public double averageWT;
    public double averageRT;
    public double utilization;
    public double throughput;

    public int totalTime;

    public static class Segment {
        public String process;
        public int start;
        public int end;

        public Segment(String process, int start, int end) {
            this.process = process;
            this.start = start;
            this.end = end;
        }
    }
}