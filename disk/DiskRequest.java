package disk;

public class DiskRequest {
    public String id;
    public int cylinder;

    public DiskRequest(String id, int cylinder) {
        this.id = id;
        this.cylinder = cylinder;
    }
}