
package cpu;

import java.util.*;

public class MultiLevelQueue {

    public static class QueueSetting {
        public String algorithm;
        public int quantum;

        public QueueSetting(String algorithm, int quantum) {
            this.algorithm = algorithm;
            this.quantum = quantum;
        }
    }

    private static final String[] ALGORITHMS = {
        "Round Robin (RR)",
        "First Come First Serve (FCFS)",
        "Shortest Job First (SJF)",
        "Shortest Remaining Time First (SRTF)",
        "Priority (Non-Preemptive)",
        "Priority (Preemptive)"
    };

    public static CPUResult run(
            List<CPUProcess> input,
            List<QueueSetting> settings) {

        if (settings == null || settings.size() < 2 ||
            settings.size() > 5) {
            throw new IllegalArgumentException(
                "MLQ must have between 2 and 5 queues."
            );
        }

        for (QueueSetting setting : settings) {
            if (setting == null ||
                !Arrays.asList(ALGORITHMS).contains(setting.algorithm)) {
                throw new IllegalArgumentException(
                    "Invalid scheduling algorithm."
                );
            }

            if ("Round Robin (RR)".equals(setting.algorithm) &&
                setting.quantum <= 0) {
                throw new IllegalArgumentException(
                    "Time quantum must be greater than zero."
                );
            }
        }

        List<CPUProcess> processes = FCFS.copy(input);

        for (int i = 0; i < input.size(); i++) {
            processes.get(i).queue = input.get(i).queue;
            processes.get(i).priority = input.get(i).priority;
        }

        for (CPUProcess p : processes) {
            if (p.queue < 1 || p.queue > settings.size()) {
                throw new IllegalArgumentException(
                    "Queue number for " + p.id +
                    " must be between 1 and " + settings.size() + "."
                );
            }
        }

        CPUResult result = new CPUResult();

        Map<Integer, Queue<CPUProcess>> rrReady = new HashMap<>();
        Map<Integer, CPUProcess> rrCurrent = new HashMap<>();
        Map<Integer, Integer> rrUsed = new HashMap<>();
        Map<Integer, CPUProcess> rrPending = new HashMap<>();
        Map<Integer, CPUProcess> nonPreemptiveCurrent = new HashMap<>();
        

        for (int q = 1; q <= settings.size(); q++) {
            rrReady.put(q, new LinkedList<>());
            rrUsed.put(q, 0);
        }

        int time = 0;
        int completed = 0;

        while (completed < processes.size()) {

            int activeQueue = -1;

            for (int q = 1; q <= settings.size(); q++) {
                for (CPUProcess p : processes) {
                    if (p.queue == q &&
                        p.remaining > 0 &&
                        p.arrival <= time) {
                        activeQueue = q;
                        break;
                    }
                }

                if (activeQueue != -1) {
                    break;
                }
            }

            if (activeQueue == -1) {

                int nextArrival = Integer.MAX_VALUE;

                for (CPUProcess p : processes) {
                    if (p.remaining > 0) {
                        nextArrival = Math.min(
                            nextArrival, p.arrival
                        );
                    }
                }

                if (nextArrival == Integer.MAX_VALUE) {
                    break;
                }

                appendSegment(
                    result.timeline, "IDLE", time, nextArrival
                );

                time = nextArrival;
                continue;
            }

            QueueSetting setting = settings.get(activeQueue - 1);
            String algorithm = setting.algorithm;

            List<CPUProcess> ready = new ArrayList<>();

            for (CPUProcess p : processes) {
                if (p.queue == activeQueue &&
                    p.remaining > 0 &&
                    p.arrival <= time) {
                    ready.add(p);
                }
            }

            ready.sort(
                Comparator.comparingInt((CPUProcess p) -> p.arrival)
                    .thenComparingInt(processes::indexOf)
            );

            CPUProcess selected = null;

            if ("Round Robin (RR)".equals(algorithm)) {
                Queue<CPUProcess> queue = rrReady.get(activeQueue);
                CPUProcess current = rrCurrent.get(activeQueue);
                CPUProcess pending = rrPending.get(activeQueue);

                for (CPUProcess p : ready) {
                    if (p != current && p != pending && !queue.contains(p)) {
                        queue.add(p);
                    }
                }

                if (pending != null) {
                    queue.add(pending);
                    rrPending.remove(activeQueue);
                }

                if (current == null || current.remaining == 0) {

                    while (!queue.isEmpty() &&
                        queue.peek().remaining == 0) {
                        queue.poll();
                    }

                    current = queue.poll();

                    if (current != null) {
                        rrCurrent.put(activeQueue, current);
                        rrUsed.put(activeQueue, 0);
                    }
                }

                selected = current;
            } else if ("Shortest Remaining Time First (SRTF)".equals(algorithm)) {

                selected = ready.stream()
                    .min(Comparator.comparingInt(
                        (CPUProcess p) -> p.remaining
                    ))
                    .orElse(null);

            } else if ("Priority (Preemptive)".equals(algorithm)) {

                selected = ready.stream()
                    .min(Comparator.comparingInt(
                        (CPUProcess p) -> p.priority
                    ))
                    .orElse(null);

            } else {

                CPUProcess current =
                    nonPreemptiveCurrent.get(activeQueue);

                if (current != null && current.remaining > 0) {
                    selected = current;
                } else {

                    if ("Shortest Job First (SJF)".equals(algorithm)) {

                        selected = ready.stream()
                            .min(Comparator.comparingInt(
                                (CPUProcess p) -> p.burst
                            ))
                            .orElse(null);

                    } else if ("Priority (Non-Preemptive)".equals(algorithm)) {

                        selected = ready.stream()
                            .min(Comparator.comparingInt(
                                (CPUProcess p) -> p.priority
                            ))
                            .orElse(null);

                    } else {

                        selected = ready.isEmpty()
                            ? null : ready.get(0);
                    }

                    if (selected != null) {
                        nonPreemptiveCurrent.put(
                            activeQueue, selected
                        );
                    }
                }
            }

            if (selected == null) {
                continue;
            }

            if (selected.firstStart == -1) {
                selected.firstStart = time;
            }

            int start = time;

            time++;
            selected.remaining--;

            appendSegment(
                result.timeline, selected.id, start, time
            );

            if (selected.remaining == 0) {

                selected.completion = time;
                completed++;

                nonPreemptiveCurrent.remove(activeQueue);

                if ("Round Robin (RR)".equals(algorithm)) {
                    rrCurrent.remove(activeQueue);
                    rrUsed.put(activeQueue, 0);
                }

            } else if ("Round Robin (RR)".equals(algorithm)) {

                int used = rrUsed.get(activeQueue) + 1;
                rrUsed.put(activeQueue, used);

                if (used >= setting.quantum) {

                    rrPending.put(activeQueue, selected);
                    rrCurrent.remove(activeQueue);
                    rrUsed.put(activeQueue, 0);
                }
            }
        }

        result.processes = processes;
        CPUStatistics.calculate(result);

        return result;
    }

    private static void appendSegment(
            List<CPUResult.Segment> timeline,
            String id,
            int start,
            int end) {

        if (!timeline.isEmpty()) {

            CPUResult.Segment last =
                timeline.get(timeline.size() - 1);

            if (last.process.equals(id) && last.end == start) {
                last.end = end;
                return;
            }
        }

        timeline.add(
            new CPUResult.Segment(id, start, end)
        );
    }
}
