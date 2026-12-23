package Classes;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.Hashtable;
import java.util.Properties;
import java.util.Vector;

public class Page implements Serializable {
    public Vector<Hashtable<String, Object>> records;
    public Hashtable<String, String> conlumnTypes;
    public Object minRange;
    public Object maxRange;
    private static final long serialVersionUID = 2;
    public String ClusterKey;
    public int maxSize = 5;

    public Page(Object minRange, Object maxRange, String ClusterKey, Hashtable<String, String> conlumnTypes) throws IOException {

        Properties prop = new Properties();
        String fileName = "src/main/java/resources/TablesMetaData/DBApp.config";
        try (InputStream is = new FileInputStream(fileName)) {
            prop.load(is);
        }
        this.maxSize = Integer.parseInt(prop.getProperty("MaximumRowsCountinTablePage"));
        this.records = new Vector<>();
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.ClusterKey = ClusterKey;
        this.conlumnTypes = conlumnTypes;
    }

    public void insert(Hashtable<String, Object> record) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        for (String s : record.keySet()) {
            Table.valid(conlumnTypes.get(s), record.get(s));
        }
        records.add(getIndexForRecord(record, true), record);
    }

    public int getIndexForRecord(Hashtable<String, Object> record) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        return getIndexForRecord(record, false);
    }

    public int getIndexForRecord(Hashtable<String, Object> record, boolean insert) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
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

    public void delete(Hashtable<String, Object> record) throws ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        for (int i = 0; i < records.size(); i++) {
            Hashtable<String, Object> inPage = records.get(i);
            boolean flag = true;
            for (String key : record.keySet())
                if (!inPage.get(key).equals(record.get(key))) {
                    flag = false;
                    break;
                }
            if (flag) {
                records.remove(inPage);
                i--;
            }
        }
    }


    public Hashtable<String, Object> update(Hashtable<String, Object> record) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        int index = getIndexForRecord(record);
        if (index == records.size() || Table.CompareTwoObject(records.get(index).get(ClusterKey), record.get(ClusterKey)) != 0)
            throw new DBAppException("No row with this clustering key");
        Hashtable<String, Object> oldRecord = records.get(index);
        for (String s : record.keySet())
            oldRecord.put(s, record.get(s));
        return oldRecord;
    }
}
