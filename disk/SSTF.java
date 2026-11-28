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

                int currentDistance = Math.abs(current - remaining.get(i));
                int nearestDistance = Math.abs(current - remaining.get(nearestIndex));

                if (currentDistance < nearestDistance ||
                    (currentDistance == nearestDistance &&
                    remaining.get(i) < remaining.get(nearestIndex))) {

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