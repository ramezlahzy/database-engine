import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.Hashtable;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.FileHandler;

public class Page implements Serializable {
    public Vector<Hashtable<String, String>> records;
    public Hashtable<String, String> conlumnTypes;
    public Object minRange;
    public Object maxRange;
    private static final long serialVersionUID = 2;
    public String ClusterKey;
    public int maxSize = 5;
    public Page(Object minRange, Object maxRange, String ClusterKey, Hashtable<String, String> conlumnTypes) throws IOException {
        Properties prop = new Properties();
        String fileName = "src/resources/DBApp.config";
        InputStream is = new FileInputStream(fileName);
        prop.load(is);
        this.maxSize = Integer.parseInt(prop.getProperty("MaximumRowsCountinTablePage"));
        this.records = new Vector<>();
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.ClusterKey = ClusterKey;
        this.conlumnTypes = conlumnTypes;
    }

    public void insert(Hashtable<String, Object> record) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        Hashtable<String, String> stringrecord = getStringHash(record);
        records.add(getIndexForRecord(stringrecord, true), stringrecord);
    }

    public int getIndexForRecord(Hashtable<String, String> record) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        return getIndexForRecord(record, false);
    }

    public int getIndexForRecord(Hashtable<String, String> record, boolean insert) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        int index = -1;
        int low = 0;
        int high = records.size() - 1;
        while (low <= high) {
            int mid;
            mid = (low + high) / 2;
            String s1 = record.get(ClusterKey);
            String s2 = records.get(mid).get(ClusterKey);
            String type = conlumnTypes.get(ClusterKey);
            Object o1 = Table.parseString(s1, type);
            Object o2 = Table.parseString(s2, type);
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
        System.out.println("maxSize "+maxSize);
        for (Hashtable<String, String> record : records) {
            out.append(record.toString()).append("\t");
        }
        return out.toString();
    }

    public void delete(Hashtable<String, Object> record) throws ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        for (int i = 0; i < records.size(); i++) {
            Hashtable<String, String> inPage = records.get(i);
            boolean flag = true;
            for (String key : record.keySet())
                if (!Table.parseString(inPage.get(key), conlumnTypes.get(key)).equals(Table.parseString(record.get(key).toString(), conlumnTypes.get(key)))) {
                    flag = false;
                    if (key.equals("gpa")){
                        System.out.println("here");
                        System.out.print(Table.parseString(inPage.get(key), conlumnTypes.get(key))+" ");
                        System.out.println(record.get(key));
                    }
                    break;
                }
            if (flag) {
                records.remove(inPage);
                i--;
            }
        }
    }

    public Hashtable<String, String> getStringHash(Hashtable<String, Object> record) {
        Hashtable<String, String> stringrecord = new Hashtable<>();
        for (String key : record.keySet()) {
            if (record.get(key) == null)
                stringrecord.put(key, "null");
            else
                stringrecord.put(key, record.get(key).toString());
        }
        return stringrecord;
    }

    public void update(Hashtable<String, Object> record) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        Hashtable<String, String> stringHash = getStringHash(record);
        int index = getIndexForRecord(stringHash);
        Hashtable<String, String> oldRecord = records.get(index);
        for (String s : record.keySet())
            oldRecord.put(s, record.get(s).toString());
    }
}
