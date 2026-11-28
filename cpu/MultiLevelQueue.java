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

    public static CPUResult run(
            List<CPUProcess> input,
            List<QueueSetting> settings) {

        // Keep the original method behavior for existing callers.
        return run(input, settings, true);
    }

    // true allows immediate queue preemption; false waits for the
    // current queue's scheduling turn to end.
    public static CPUResult run(
            List<CPUProcess> input,
            List<QueueSetting> settings,
            boolean preemptiveBetweenQueues) {

        List<CPUProcess> processes = FCFS.copy(input);

        for (int i = 0; i < input.size(); i++) {
            processes.get(i).queue = input.get(i).queue;
            processes.get(i).priority = input.get(i).priority;
        }

        for (CPUProcess p : processes) {
            if (p.queue < 1 || p.queue > settings.size()) {
                throw new IllegalArgumentException(
                    "Invalid queue number for " + p.id
                );
            }
        }

        CPUResult result = new CPUResult();

        Map<Integer, Queue<CPUProcess>> rrQueues = new HashMap<>();
        Map<Integer, CPUProcess> rrCurrent = new HashMap<>();
        Map<Integer, Integer> rrUsed = new HashMap<>();
        Map<Integer, CPUProcess> nonRRCurrent = new HashMap<>();

        for (int q = 1; q <= settings.size(); q++) {
            rrQueues.put(q, new LinkedList<>());
            rrUsed.put(q, 0);
        }

        int time = 0;
        int completed = 0;

        // In non-preemptive mode, keep the selected queue active until
        // its current scheduling turn ends.
        int lockedQueue = -1;

        while (completed < processes.size()) {

            int activeQueue = -1;

            if (!preemptiveBetweenQueues &&
                lockedQueue != -1 &&
                hasReadyProcess(processes, lockedQueue, time)) {
                activeQueue = lockedQueue;
            } else {
                lockedQueue = -1;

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

                if (!preemptiveBetweenQueues && activeQueue != -1) {
                    lockedQueue = activeQueue;
                }
            }

            if (activeQueue == -1) {
                int nextArrival = Integer.MAX_VALUE;

                for (CPUProcess p : processes) {
                    if (p.remaining > 0) {
                        nextArrival = Math.min(nextArrival, p.arrival);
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
                        .thenComparingInt(p -> Integer.parseInt(p.id.substring(1)))
            );

            CPUProcess selected = null;

            if (algorithm.equals("Round Robin")) {

                Queue<CPUProcess> queue = rrQueues.get(activeQueue);
                CPUProcess current = rrCurrent.get(activeQueue);

                for (CPUProcess p : ready) {
                    if (p != current && !queue.contains(p)) {
                        queue.add(p);
                    }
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

            } else if (algorithm.equals("SRTF")) {

                selected = ready.stream()
                    .min(Comparator.comparingInt(p -> p.remaining))
                    .orElse(null);

            } else if (algorithm.equals("SJF")) {

                selected = nonRRCurrent.get(activeQueue);

                if (selected == null || selected.remaining == 0) {
                    selected = ready.stream()
                        .min(Comparator.comparingInt(p -> p.burst))
                        .orElse(null);

                    if (selected != null) {
                        nonRRCurrent.put(activeQueue, selected);
                    }
                }

            } else if (algorithm.equals("Priority")) {

                selected = nonRRCurrent.get(activeQueue);

                if (selected == null || selected.remaining == 0) {
                    selected = ready.stream()
                        .min(Comparator.comparingInt(p -> p.priority))
                        .orElse(null);

                    if (selected != null) {
                        nonRRCurrent.put(activeQueue, selected);
                    }
                }

            } else {

                selected = nonRRCurrent.get(activeQueue);

                if (selected == null || selected.remaining == 0) {
                    selected = ready.get(0);
                    nonRRCurrent.put(activeQueue, selected);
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
                nonRRCurrent.remove(activeQueue);

                if (algorithm.equals("Round Robin")) {
                    rrCurrent.remove(activeQueue);
                    rrUsed.put(activeQueue, 0);
                }

                // A completed process ends this queue's current turn.
                if (!preemptiveBetweenQueues) {
                    lockedQueue = -1;
                }

            } else if (algorithm.equals("Round Robin")) {

                int used = rrUsed.get(activeQueue) + 1;
                rrUsed.put(activeQueue, used);

                if (used >= setting.quantum) {
                    rrQueues.get(activeQueue).add(selected);
                    rrCurrent.remove(activeQueue);
                    rrUsed.put(activeQueue, 0);

                    // Round Robin yields at the end of its time quantum.
                    if (!preemptiveBetweenQueues) {
                        lockedQueue = -1;
                    }
                }
            }
        }

        result.processes = processes;
        CPUStatistics.calculate(result);

        return result;
    }

    private static boolean hasReadyProcess(
            List<CPUProcess> processes,
            int queueNumber,
            int time) {

        for (CPUProcess p : processes) {
            if (p.queue == queueNumber &&
                p.remaining > 0 &&
                p.arrival <= time) {
                return true;
            }
        }

        return false;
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