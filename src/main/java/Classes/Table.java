package Classes;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.Iterator;

public class Table implements Serializable {
    Vector<String> pages;
    private long idPage;
    public String tableName;
    private String ClusteringKey;
    private Hashtable<String, String> columnTypes;
    private Vector<Index> indices;
    private static final long serialVersionUID = 0;


    public Table(String tableName, String clusteringKey, Hashtable<String, String> columnTypes, Hashtable<String, String> minValues, Hashtable<String, String> maxValues) throws DBAppException, Exception {
        this.tableName = tableName;
        this.ClusteringKey = clusteringKey;
        this.columnTypes = columnTypes;
        this.indices = new Vector<>();
        idPage = 0;
        pages = new Vector<>();
        FileWriter fw = new FileWriter("src/main/java/resources/TablesMetaData/MetaData.csv", true);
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

        writeObject(this, "src/main/java/resources/Tables/" + tableName + ".ser");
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
            writeObject(page, "src/main/java/resources/Pages/" + tableName + idPage + ".ser");
            pages.add("src/main/java/resources/Pages/" + tableName + idPage + ".ser");
            addToIndicies(record, pages.get(0));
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
        }
        for (String key : columnTypes.keySet())
            if (!record.containsKey(key))
                record.put(key, new Null());
        if (!checkNoPages(record)) {
            int ans = getIndexPageForRecord(record, false);
            insert(record, ans);
        }
        writeObject(this, "src/main/java/resources/Tables/" + tableName + ".ser");
    }

    public static void checkRanges(String tableName, String key, Object value) throws ClassNotFoundException, DBAppException, IOException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {

        FileReader fr = new FileReader("src/main/java/resources/TablesMetaData/MetaData.csv");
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
        br.close();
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
            writeObject(page, "src/main/java/resources/Pages/" + tableName + idPage + ".ser");
            pages.add("src/main/java/resources/Pages/" + tableName + idPage + ".ser");
            idPage++;
        }
        String address = pages.get(indexForPage);
        Page page = (Page) readObject(address);
        page.insert(record);
        addToIndicies(record, address);
        record = null;
        if (page.records.size() > page.maxSize)
            record = page.records.remove(page.records.size() - 1);
        writeObject(page, address);
        if (record != null) {
            removefromIndicies(record, address);
            insert(record, indexForPage + 1);
        }
    }

    public void addToIndicies(Hashtable<String, Object> record, String pageAddress) throws DBAppException, IOException {
        for (Index index : indices)
            index.add(record, pageAddress);
    }

    public void removefromIndicies(Hashtable<String, Object> record, String pageAddress) throws IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        for (Index index : indices)
            index.remove(record, pageAddress);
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
        file.getParentFile().mkdirs();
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
        // TODO support partial query
        Vector<String> columnsName = new Vector<>();
        for (String key : record.keySet())
            columnsName.add(key);
        String[] key = searchForIndex(columnsName, indices);
        Vector<String> pages;
        if (key != null) {
            Index index = null;
            String indexName = getIndexName(key);
            for (Index index1 : indices) {
                if (index1.indexName.equals(indexName)) {
                    index = index1;
                    break;
                }
            }
            pages = index.root.search(record.get(key[0]), record.get(key[1]), record.get(key[2]));
        } else
            pages = this.pages;

        Set<String> removed = new HashSet<>();
        for (int i = 0; i < pages.size(); i++) {
            String pageAddress = pages.get(i);
            Page page = (Page) readObject(pageAddress);
            page.delete(record);
            if (page.records.size() == 0)
                removed.add(pageAddress);
            writeObject(page, pageAddress);
        }
        pages = this.pages;
        for (int i = 0; i < pages.size(); i++)
            if (removed.contains(pages.get(i))) {
                pages.remove(i);
                i--;
            }
        writeObject(this, "src/main/java/resources/Tables/" + tableName + ".ser");
    }

    private String[] searchForIndex(Vector<String> columnsName, Vector<Index> record) throws DBAppException {
        for (int i = 0; i < columnsName.size(); i++)
            for (int i1 = i + 1; i1 < columnsName.size(); i1++)
                for (int i2 = i1 + 1; i2 < columnsName.size(); i2++) {
                    String[] columns = new String[]{columnsName.get(i), columnsName.get(i1), columnsName.get(i2)};
                    Arrays.sort(columns);
                    String indexName = getIndexName(columns);
                    for (Index index : indices)
                        if (index.indexName.equals(indexName))
                            return columns;
                }

        return null;
    }

    public void update(String key, Hashtable<String, Object> record) throws IOException, ClassNotFoundException, DBAppException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        if (record.containsKey(ClusteringKey))
            throw new DBAppException("The clustering key cannot be updated");
        for (String k : record.keySet()) {
            valid(columnTypes.get(k), record.get(k));
            checkRanges(tableName, k, record.get(k));
        }

        // TODO support partial query
        String type = columnTypes.get(ClusteringKey);
        valid(type, key);
        Object value = parseString(key, type);
        record.put(ClusteringKey, value);
        int index = getIndexPageForRecord(record, true);
        Page upDatedPage = (Page) readObject(pages.get(index));
        Hashtable<String, Object> updatedRecord = upDatedPage.update(record);
        writeObject(upDatedPage, pages.get(index));
        addToIndicies(updatedRecord, pages.get(index));
        writeObject(this, "src/main/java/resources/Tables/" + tableName + ".ser");
    }

    public void createIndex(String[] strarrColName) throws IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException, DBAppException {
        String indexName = getIndexName(strarrColName);
        for (Index index : indices)
            if (index.indexName.equals(indexName))
                throw new DBAppException("This index already exist");
        indices.add(new Index(strarrColName, this, indexName));
        writeObject(this, "src/main/java/resources/Tables/" + tableName + ".ser");
    }

    public static String getIndexName(String[] strarrColName) throws DBAppException {
        if (strarrColName.length != 3)
            throw new DBAppException("write 3 different columns names");
        Set<String> set = new TreeSet<>();
        for (String s : strarrColName)
            if (set.contains(s))
                throw new DBAppException("write 3 different columns names");
            else
                set.add(s);
        StringBuilder sb = new StringBuilder();
        for (String s : set)
            sb.append(s);
        return sb.toString();
    }

    public Iterator select(SQLTerm[] arrSQLTerms, String[] strarrOperators) throws DBAppException, IOException, ClassNotFoundException {
        Vector<Hashtable<String, Object>> vector = get(0, strarrOperators, arrSQLTerms, null);
        return vector.iterator();
    }

    private Vector<Hashtable<String, Object>> get(int index, String[] strarrOperators, SQLTerm[] arrSQLTerms, Vector<Hashtable<String, Object>> oldSet) throws DBAppException, IOException, ClassNotFoundException {
        if (index >= arrSQLTerms.length)
            return oldSet;
        Vector<Hashtable<String, Object>> newSet;
        //TODO ERROR should make index first
        if (index + 2 < arrSQLTerms.length &&             // x<1//n  &   (y>3   &    z<2 &   D>8)/log   &    w<0   &  C>3  |  4  |  3<x  |   z<3  |  y>2  xor  5  &  13
                strarrOperators[index].equals("AND") &&
                strarrOperators[index + 1].equals("AND") &&
                containIndex(getIndexName(new String[]{
                        arrSQLTerms[index]._strColumnName,
                        arrSQLTerms[index + 1]._strColumnName,
                        arrSQLTerms[index + 2]._strColumnName})))
            newSet = and(arrSQLTerms, index, index + 2);
        else
            newSet = getSql(arrSQLTerms[index]);
        if (index > 0)
            switch (strarrOperators[index - 1]) {
                case "AND":
                    newSet = andTwoSets(newSet, oldSet);
                    break;
                case "OR":
                    newSet = orTwoSets(newSet, oldSet);
                    break;
                case "XOR":
                    newSet = xorTwoSets(newSet, oldSet);
                    break;
            }
        return get(index + 1, strarrOperators, arrSQLTerms, newSet);
    }

    public boolean containIndex(String indexName) {
        for (Index index : indices)
            if (index.indexName.equals(indexName))
                return true;
        return false;
    }

    public Vector<Hashtable<String, Object>> andTwoSets(Vector<Hashtable<String, Object>> first, Vector<Hashtable<String, Object>> second) {
        Vector<Hashtable<String, Object>> anded = new Vector<>();
        for (Hashtable<String, Object> hash : first)
            if (second.contains(hash))
                anded.add(hash);
        return anded;
    }

    public Vector<Hashtable<String, Object>> orTwoSets(Vector<Hashtable<String, Object>> first, Vector<Hashtable<String, Object>> second) {
        for (Hashtable<String, Object> hash : first)
            if (!second.contains(hash))
                second.add(hash);
        return second;
    }

    public Vector<Hashtable<String, Object>> xorTwoSets(Vector<Hashtable<String, Object>> first, Vector<Hashtable<String, Object>> second) {
        Vector<Hashtable<String, Object>> anded = new Vector<>();
        for (Hashtable<String, Object> hash : first)
            if (!second.contains(hash))
                anded.add(hash);
        for (Hashtable<String, Object> hash : second) {
            if (!first.contains(hash))
                anded.add(hash);
        }
        return anded;
    }

    public Vector<Hashtable<String, Object>> and(SQLTerm[] arrSQLTerms, int i, int j) throws DBAppException, IOException, ClassNotFoundException {
        TreeMap<String, Integer> positions = new TreeMap<>();
        for (int k = i; k <= j; k++)                                                  //   z<5 &  y>3  &  x<2
            positions.put(arrSQLTerms[k]._strColumnName, k);
        Vector<SQLTerm> terms = new Vector<>();
        for (String s : positions.keySet())
            terms.add(arrSQLTerms[positions.get(s)]);

        int index = 0;
        String name = getIndexName(new String[]{terms.get(0)._strColumnName, terms.get(1)._strColumnName, terms.get(2)._strColumnName});
        for (int k = 0; k < indices.size(); k++)
            if (indices.get(k).indexName.equals(name))
                index = k;
        return indices.get(index).find(terms.get(0), terms.get(1), terms.get(2));
    }

    public Vector<Hashtable<String, Object>> getSql(SQLTerm term) throws IOException, ClassNotFoundException {
        Vector<Hashtable<String, Object>> vector = new Vector<>();
        for (int i = 0; i < pages.size(); i++) {
            Page page = (Page) readObject(pages.get(i));
            for (Hashtable<String, Object> record : page.records) {
                Object x = record.get(term._strColumnName);
                switch (term._strOperator) {
                    case "=":
                        if (x.equals(term._objValue))
                            vector.add(record);
                        break;
                    case "!=":
                        if (!x.equals(term._objValue))
                            vector.add(record);
                        break;
                    case ">=":
                        if (CompareTwoObject(x, term._objValue) >= 0)
                            vector.add(record);
                        break;
                    case "<=":
                        if (CompareTwoObject(x, term._objValue) <= 0)
                            vector.add(record);
                        break;
                    case ">":
                        if (CompareTwoObject(x, term._objValue) > 0)
                            vector.add(record);
                        break;
                    case "<":
                        if (CompareTwoObject(x, term._objValue) < 0)
                            vector.add(record);
                        break;
                }
            }
        }
        return vector;
    }

}


