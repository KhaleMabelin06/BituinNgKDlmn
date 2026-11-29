package cpu;

import java.util.*;

public class RoundRobin {

    public static CPUResult run(
        List<CPUProcess> input, int quantum) {

        if (quantum <= 0) {
            throw new IllegalArgumentException(
                "Time quantum must be greater than zero."
            );
        }

        List<CPUProcess> processes = FCFS.copy(input);
        List<CPUProcess> arrivals = new ArrayList<>(processes);

        arrivals.sort(Comparator.comparingInt(p -> p.arrival));

        Queue<CPUProcess> ready = new LinkedList<>();

        CPUResult result = new CPUResult();

        int time = 0;
        int next = 0;
        int completed = 0;

        while (completed < processes.size()) {

            while (next < arrivals.size() &&
                   arrivals.get(next).arrival <= time) {
                ready.add(arrivals.get(next));
                next++;
            }

            if (ready.isEmpty()) {
                int arrival = arrivals.get(next).arrival;

                result.timeline.add(
                    new CPUResult.Segment("IDLE", time, arrival)
                );

                time = arrival;
                continue;
            }

            CPUProcess p = ready.poll();

            if (p.firstStart == -1) {
                p.firstStart = time;
            }

            int start = time;
            int run = Math.min(quantum, p.remaining);

            time += run;
            p.remaining -= run;

            result.timeline.add(
                new CPUResult.Segment(p.id, start, time)
            );

            while (next < arrivals.size() &&
                   arrivals.get(next).arrival <= time) {
                ready.add(arrivals.get(next));
                next++;
            }

            if (p.remaining > 0) {
                ready.add(p);
            } else {
                p.completion = time;
                completed++;
            }
        }

        result.processes = processes;
        CPUStatistics.calculate(result);

        return result;
    }
}