package disk;

import java.util.*;

public class SSTF {

    public static DiskResult run(
        int initialHead,
        List<Integer> requests) {

        List<Integer> remaining = new ArrayList<>(requests);
        List<Integer> order = new ArrayList<>();

        int current = initialHead;

        while (!remaining.isEmpty()) {

            int nearestIndex = 0;

            for (int i = 1; i < remaining.size(); i++) {

                int candidate = remaining.get(i);
                int nearest = remaining.get(nearestIndex);

                if (Math.abs(current - candidate) <
                        Math.abs(current - nearest) ||
                    (Math.abs(current - candidate) ==
                        Math.abs(current - nearest) && candidate < nearest)) {

                    nearestIndex = i;
                }
            }

            int selected = remaining.remove(nearestIndex);

            order.add(selected);
            current = selected;
        }

        return FCFS.run(initialHead, order);
    }
}