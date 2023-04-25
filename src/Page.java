import java.io.Serializable;
import java.util.Hashtable;
import java.util.Vector;

public class Page implements Serializable {
    public Vector<Hashtable<String, Object>> records;
    public Object minRange;
    public Object maxRange;
    private static final long serialVersionUID = -3751200895591863099L;
    public String ClusterKey;
    public int maxSize = 5;
    //TODO maxsize = 200

    public Page(Object minRange, Object maxRange, String ClusterKey) {
        this.records = new Vector<>();
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.ClusterKey = ClusterKey;
    }

    public void insert(Hashtable<String, Object> record) throws DBAppException {
        records.add(getIndexForRecord(record, true), record);
    }

    public int getIndexForRecord(Hashtable<String, Object> record) throws DBAppException {
        return getIndexForRecord(record, false);
    }
    public int getIndexForRecord(Hashtable<String, Object> record, boolean insert) throws DBAppException {
        int index = -1;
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
                if (insert && Table.CompareTwoObject(o1, o2) == 0)
                    throw new DBAppException("Duplicate Entry");
            } else
                low = mid + 1;
        }
        if (index == -1)
            index = records.size();
        return index;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        for (Hashtable<String, Object> record : records) {
            out.append(record.toString()).append("\t");
        }
        return out.toString();
    }

    public void delete(Hashtable<String, Object> record) {
        for (Hashtable<String, Object> inPage : records) {
            boolean flag = true;
            for (String key : record.keySet())
                if (!inPage.get(key).equals(record.get(key))) {
                    flag = false;
                    break;
                }
            if (flag)
                records.remove(inPage);
        }
    }

    public void update(Hashtable<String, Object> record) throws DBAppException {
        int index = getIndexForRecord(record);
        Hashtable<String, Object> oldRecord = records.get(index);
        for (String s : record.keySet())
            oldRecord.put(s, record.get(s));
    }
}
