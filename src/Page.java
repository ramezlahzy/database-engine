import java.io.Serializable;
import java.util.Hashtable;
import java.util.Vector;

public class Page implements Serializable {
    public Vector<Hashtable<String, Object>> records;
    public Object minRange;
    public Object maxRange;
    public String ClusterKey;
    public int maxSize = 5;
    public Page(Object minRange, Object maxRange, String ClusterKey) {
        this.records = new Vector<>();
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.ClusterKey = ClusterKey;
    }
    public void insert(Hashtable<String, Object> record) {
        int index = 0;
        int low = 0;
        int high = records.size() - 1;
        while (low <= high) {
            int mid;
            mid = (low + high) / 2;
            Object o1 = record.get(ClusterKey);
            Object o2 = records.get(mid).get(ClusterKey);
            if (Table.CompareTwoObject(o1, o2) <= 0) {
                high = mid - 1;
                index = mid;

            } else
                low = mid + 1;
        }
        records.add(index, record);
    }
}
