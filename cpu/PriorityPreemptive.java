package cpu;

import java.util.*;

public class PriorityPreemptive {

    public static CPUResult run(List<CPUProcess> input) {

        List<CPUProcess> processes = FCFS.copy(input);

        for (int i = 0; i < input.size(); i++) {
            processes.get(i).priority = input.get(i).priority;
        }

        CPUResult result = new CPUResult();

        int time = 0;
        int completed = 0;

        while (completed < processes.size()) {

            CPUProcess selected = null;

            for (CPUProcess p : processes) {

                if (p.remaining > 0 && p.arrival <= time) {

                    if (selected == null ||
                        p.priority < selected.priority) {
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

            if (selected.firstStart == -1) {
                selected.firstStart = time;
            }

            int start = time;
            time++;

            selected.remaining--;

            if (!result.timeline.isEmpty()) {

                CPUResult.Segment last =
                    result.timeline.get(result.timeline.size() - 1);

                if (last.process.equals(selected.id) &&
                    last.end == start) {

                    last.end = time;

                } else {

                    result.timeline.add(
                        new CPUResult.Segment(
                            selected.id, start, time
                        )
                    );
                }

            } else {

                result.timeline.add(
                    new CPUResult.Segment(
                        selected.id, start, time
                    )
                );
            }

            if (selected.remaining == 0) {
                selected.completion = time;
                completed++;
            }
        }

        result.processes = processes;
        CPUStatistics.calculate(result);

        return result;
    }
}
