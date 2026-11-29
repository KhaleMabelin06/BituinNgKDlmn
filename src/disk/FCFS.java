package disk;

import java.util.*;

public class FCFS {

    public static DiskResult run(
        int initialHead,
        List<Integer> requests) {

        DiskResult result = new DiskResult();

        int current = initialHead;
        result.sequence.add(initialHead);

        for (int request : requests) {

            int movement = Math.abs(current - request);

            result.from.add(current);
            result.to.add(request);
            result.movement.add(movement);

            result.totalMovement += movement;

            current = request;
            result.sequence.add(request);
        }

        if (!requests.isEmpty()) {
            result.averageSeek =
                (double) result.totalMovement / requests.size();
        }

        return result;
    }
}