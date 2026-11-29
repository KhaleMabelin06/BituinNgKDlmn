package cpu;

import java.util.*;

public class FCFS {

    public static CPUResult run(List<CPUProcess> input) {
        List<CPUProcess> processes = copy(input);

        processes.sort(
            Comparator.comparingInt(p -> p.arrival)
        );

        CPUResult result = new CPUResult();
        int time = 0;

        for (CPUProcess p : processes) {

            if (time < p.arrival) {
                result.timeline.add(
                    new CPUResult.Segment("IDLE", time, p.arrival)
                );

                time = p.arrival;
            }

            p.firstStart = time;

            int start = time;
            time += p.burst;

            p.completion = time;

            result.timeline.add(
                new CPUResult.Segment(p.id, start, time)
            );
        }

        result.processes = processes;
        CPUStatistics.calculate(result);

        return result;
    }

    public static List<CPUProcess> copy(List<CPUProcess> input) {
        List<CPUProcess> result = new ArrayList<>();

        for (CPUProcess p : input) {
            CPUProcess copy = new CPUProcess(
                p.id, p.arrival, p.burst
            );

            copy.queue = p.queue;
            copy.priority = p.priority;

            result.add(copy);
        }

        return result;
    }
}