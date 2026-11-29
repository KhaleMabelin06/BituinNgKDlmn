package cpu;

import java.util.*;

public class SJF {

    public static CPUResult run(List<CPUProcess> input) {

        List<CPUProcess> processes = FCFS.copy(input);
        CPUResult result = new CPUResult();

        int time = 0;
        int completed = 0;

        while (completed < processes.size()) {

            CPUProcess selected = null;

            for (CPUProcess p : processes) {

                if (p.remaining > 0 && p.arrival <= time) {

                    if (selected == null ||
                        p.burst < selected.burst) {
                        selected = p;
                    }
                }
            }

            if (selected == null) {

                int next = Integer.MAX_VALUE;

                for (CPUProcess p : processes) {
                    if (p.remaining > 0) {
                        next = Math.min(next, p.arrival);
                    }
                }

                result.timeline.add(
                    new CPUResult.Segment("IDLE", time, next)
                );

                time = next;
                continue;
            }

            selected.firstStart = time;

            int start = time;
            time += selected.burst;

            selected.remaining = 0;
            selected.completion = time;

            result.timeline.add(
                new CPUResult.Segment(selected.id, start, time)
            );

            completed++;
        }

        result.processes = processes;
        CPUStatistics.calculate(result);

        return result;
    }
}
