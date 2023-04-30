//https://github.com/ramezlahzy/DataBaseEngine.git

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

public class Table implements Serializable {
    Vector<String> pages;
    private long idPage;
    private String tableName;
    private String ClusteringKey;
    private Hashtable<String, String> columnTypes;
    private static final long serialVersionUID = 0;

    public Table(String tableName, String clusteringKey, Hashtable<String, String> columnTypes, Hashtable<String, String> minValues, Hashtable<String, String> maxValues) throws DBAppException, Exception {
        this.tableName = tableName;
        this.ClusteringKey = clusteringKey;
        this.columnTypes = columnTypes;
        idPage = 0;
        pages = new Vector<>();
        FileWriter fw = new FileWriter("src/TablesMetaData/MetaData.csv", true);
        BufferedWriter bw = new BufferedWriter(fw);
        Object[] names = columnTypes.keySet().toArray();
        checkTypes(tableName, clusteringKey, columnTypes, minValues, maxValues);
        for (int i = 0; i < names.length; i++) {
            String name = names[i].toString();
            if (clusteringKey.equals(name))
                bw.write(tableName + "," + name + "," + columnTypes.get(name) + ",True,null,null," + minValues.get(name) + "," + maxValues.get(name) + '\n');
            else
                bw.write(tableName + "," + name + "," + columnTypes.get(name) + ",False,null,null," + minValues.get(name) + "," + maxValues.get(name) + '\n');
        }
        bw.close();

        writeObject(this, "src/Tables/" + tableName + ".ser");
    }

    public static Object parseString(String s1, String type) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        if (s1.equals("null"))
            return null;
        if (type.equals("java.lang.double"))
            type = "java.lang.Double";
        Class c = Class.forName(type);
        Constructor constructor = c.getConstructor(String.class);
        return constructor.newInstance(s1);
    }


    public boolean checkNoPages(Hashtable<String, Object> record) throws IOException, DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        if (pages.size() == 0) {
            Page page = new Page(record.get(ClusteringKey), record.get(ClusteringKey), ClusteringKey, columnTypes);
            page.insert(record);
            writeObject(page, "src/Pages/" + tableName + idPage + ".ser");
            pages.add("src/Pages/" + tableName + idPage + ".ser");
            idPage++;
            return true;
        }
        return false;
    }

    public void insert(Hashtable<String, Object> record) throws IOException, ClassNotFoundException, DBAppException, NoSuchMethodException, InstantiationException, IllegalAccessException, InvocationTargetException {
        if (record.get(ClusteringKey) == null)
            throw new DBAppException("Clustering key is null");
        for (String key : record.keySet()) {
            if (!columnTypes.containsKey(key))
                throw new DBAppException("Invalid column name");
            valid(columnTypes.get(key), record.get(key));
            checkRanges(tableName, key, record.get(key));
            checkRanges(tableName, key, record.get(key));
        }
        for (String key : columnTypes.keySet())
            if (!record.containsKey(key))
                record.put(key, new Null());
        if (!checkNoPages(record)) {
            int ans = getIndexPageForRecord(record, false);
            insert(record, ans);
        }
        writeObject(this, "src/Tables/" + tableName + ".ser");
    }

    public static void checkRanges(String tableName, String key, Object value) throws ClassNotFoundException, DBAppException, IOException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {

        FileReader fr = new FileReader("src/TablesMetaData/MetaData.csv");
        BufferedReader br = new BufferedReader(fr);
        String line = br.readLine();
        String min = null, max = null, type = null;
        while (line != null) {
            String[] arr = line.split(",");
            if (arr[0].equals(tableName) && arr[1].equals(key)) {
                min = arr[6];
                max = arr[7];
                type = arr[2];
                break;
            }
            line = br.readLine();
        }
        if (type.equals("java.lang.double"))
            type = "java.lang.Double";
        Class c = Class.forName(type);
        Constructor constructor = c.getConstructor(String.class);
        Object minObject = constructor.newInstance(min);
        Object maxObject = constructor.newInstance(max);
        Comparable minComparable = (Comparable) minObject;
        Comparable maxComparable = (Comparable) maxObject;
        Comparable valueComparable = (Comparable) value;
        if (minComparable.compareTo(valueComparable) > 0 || maxComparable.compareTo(valueComparable) < 0)
            throw new DBAppException("Invalid range " + min + " " + max + " " + value);
    }

    public static void valid(String type, Object o) throws DBAppException, ClassNotFoundException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        if (type.equals("java.lang.double"))
            type = "java.lang.Double";
        Class c = Class.forName(type);
        Constructor constructor = c.getConstructor(String.class);
        if (type.equals("java.util.Date") && o instanceof Date) {
            return;
        }
        constructor.newInstance(o.toString());

    }

    public int getIndexPageForRecord(Hashtable<String, Object> record, boolean upDate) throws IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException, DBAppException {
        int low = 0;
        int high = pages.size() - 1;
        int mid;
        int ans = 0;
        while (low <= high) {
            mid = (low + high) / 2;
            Page prevPage = null;
            Page nextPage = null;
            if (mid != pages.size() - 1)
                nextPage = getPageWithIndex(mid + 1);
            if (mid != 0)
                prevPage = getPageWithIndex(mid - 1);
            if (nextPage == null && prevPage == null) {
                ans = mid;
                break;
            }
            if (nextPage == null) {
                Object o1 = record.get(ClusteringKey);
                Object o2 = prevPage.records.get(prevPage.records.size() - 1).get(ClusteringKey);
                if (CompareTwoObject(o1, o2) > 0) {
                    ans = mid;
                    high = mid - 1;
                } else
                    low = mid + 1;
            } else if (prevPage == null) {
                Object o1 = record.get(ClusteringKey);
                Object o2 = nextPage.records.get(0).get(ClusteringKey);
                if (CompareTwoObject(o1, o2) < 0) {
                    ans = mid;
                    high = mid - 1;
                } else
                    low = mid + 1;

            } else {
                Object prev = prevPage.records.get(prevPage.records.size() - 1).get(ClusteringKey);
                Object next = nextPage.records.get(0).get(ClusteringKey);
                Object wantToInserted = record.get(ClusteringKey);
                if (CompareTwoObject(prev, wantToInserted) > 0)
                    high = mid - 1;
                else if (CompareTwoObject(wantToInserted, next) > 0)
                    low = mid + 1;
                else {
                    ans = mid;
                    if (upDate) {
                        if (upDate && CompareTwoObject(wantToInserted, prev) > 0 && CompareTwoObject(wantToInserted, next) < 0)
                            break;
                        if (CompareTwoObject(wantToInserted, prev) == 0)
                            high = mid - 1;
                        else if (CompareTwoObject(wantToInserted, next) == 0)
                            low = mid + 1;
                        else
                            throw new DBAppException("Invalid clustering key");
                    } else
                        high = mid - 1;
                }
            }
        }
        return ans;
    }

    public Page getPageWithIndex(int index) throws IOException, ClassNotFoundException {
        return (Page) readObject(pages.get(index));
    }

    public void insert(Hashtable<String, Object> record, int indexForPage) throws IOException, ClassNotFoundException, DBAppException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        if (indexForPage == pages.size()) {
            Page page = new Page(record.get(ClusteringKey), record.get(ClusteringKey), ClusteringKey, columnTypes);
            writeObject(page, "src/Pages/" + tableName + idPage + ".ser");
            pages.add("src/Pages/" + tableName + idPage + ".ser");
            idPage++;
        }
        String address = pages.get(indexForPage);
        Page page = (Page) readObject(address);
        page.insert(record);
        record = null;
        if (page.records.size() > page.maxSize)
            record = page.records.remove(page.records.size() - 1);
        writeObject(page, address);
        if (record != null)
            insert(record, indexForPage + 1);
    }

    public static Object readObject(String address) throws IOException, ClassNotFoundException {
        Object object;
        FileInputStream fileIn = new FileInputStream(address);
        ObjectInputStream in = new ObjectInputStream(fileIn);
        object = in.readObject();
        in.close();
        fileIn.close();
        return object;
    }

    public static Object writeObject(Object object, String address) throws IOException {
        File file = new File(address);
        file.createNewFile();
        FileOutputStream fileOut = new FileOutputStream(address);
        ObjectOutputStream out = new ObjectOutputStream(fileOut);
        out.writeObject(object);
        out.close();
        fileOut.close();
        return object;
    }

    public static void removeObject(String address) throws IOException {
        File file = new File(address);
        file.delete();
    }

    public static int CompareTwoObject(Object o1, Object o2) {
        if (o1 instanceof Integer) {
            return ((Integer) o1).compareTo((Integer) o2);
        }
        if (o1 instanceof String) {
            return ((String) o1).compareTo((String) o2);
        }
        if (o1 instanceof Date) {
            return ((Date) o1).compareTo((Date) o2);
        }
        return ((Double) o1).compareTo((Double) o2);
    }


    public void checkTypes(String tableName, String clusteringKey, Hashtable<String, String> columnTypes, Hashtable<String, String> minValues, Hashtable<String, String> maxValues) throws DBAppException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        Object[] names = columnTypes.keySet().toArray();
        for (int i = 0; i < names.length; i++) {
            String name = names[i].toString();
            valid(columnTypes.get(name), minValues.get(name));
            valid(columnTypes.get(name), maxValues.get(name));
        }
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < pages.size(); i++) {
            try {
                out.append(getPageWithIndex(i).toString());
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
            out.append("\n");
        }
        out.append("\n");
        return out.toString();
    }


    public void delete(Hashtable<String, Object> record) throws DBAppException, IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        for (String key : record.keySet()) {
            if (!columnTypes.containsKey(key))
                throw new DBAppException("Invalid column name : " + key);
            valid(columnTypes.get(key), record.get(key));
            try {
                checkRanges(tableName, key, record.get(key));
            } catch (Exception e) {
                return;
            }
        }
        for (int i = 0; i < pages.size(); i++) {
            String pageAddress = pages.get(i);
            Page page = (Page) readObject(pageAddress);
            page.delete(record);
            if (page.records.size() == 0) {
                removeObject(pageAddress);
                pages.remove(i);
                i--;
            } else
                writeObject(page, pageAddress);
        }
        writeObject(this, "src/Tables/" + tableName + ".ser");
    }

    public void update(String key, Hashtable<String, Object> record) throws IOException, ClassNotFoundException, DBAppException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        for (String k : record.keySet()) {
            valid(columnTypes.get(k), record.get(k));
            checkRanges(tableName, k, record.get(k));
        }
        String type = columnTypes.get(ClusteringKey);
        valid(type, key);
        Object value = parseString(key, type);
        record.put(ClusteringKey, value);
        int index = getIndexPageForRecord(record, true);
        Page upDatedPage = (Page) readObject(pages.get(index));
        System.out.println(index);
        upDatedPage.update(record);
        writeObject(upDatedPage, pages.get(index));
    }
}


