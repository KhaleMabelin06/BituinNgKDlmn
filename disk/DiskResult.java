package disk;

import java.util.*;

public class DiskResult {
    public List<Integer> sequence = new ArrayList<>();
    public List<Integer> from = new ArrayList<>();
    public List<Integer> to = new ArrayList<>();
    public List<Integer> movement = new ArrayList<>();

    public int totalMovement;
    public double averageSeek;
}