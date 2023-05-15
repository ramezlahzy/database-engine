package Classes;

import Octree.OctreeNode;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class Index<T> implements Serializable {
    public String[] columnNames;
    public String tableName;
    public String indexName;
    public OctreeNode<String> root;

    public Index(String[] columnNames, Table table, String indexName) throws IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException, DBAppException {
        this.columnNames = columnNames;
        this.tableName = table.tableName;
        this.indexName = indexName;
        Arrays.sort(columnNames);
        Object[] mMX = getMinMax(tableName, columnNames[0]);
        Object[] mMY = getMinMax(tableName, columnNames[1]);
        Object[] mMZ = getMinMax(tableName, columnNames[2]);
        root = new OctreeNode(mMX[0], mMX[1], mMY[0], mMY[1], mMZ[0], mMZ[1]);
        addTableToOctree(table, root);
        for (String columnName : columnNames)
            updateCSV(tableName, columnName, indexName, "Octree");
    }

    public void addTableToOctree(Table table, OctreeNode root) throws IOException, ClassNotFoundException, DBAppException {
        Vector<String> pages = table.pages;
        for (String page : pages) {
            Page p = (Page) Table.readObject(page);
            Vector<Hashtable<String, Object>> tuples = p.records;
            for (Hashtable<String, Object> tuple : tuples)
                root.insert(tuple.get(columnNames[0]), tuple.get(columnNames[1]), tuple.get(columnNames[2]), page);
        }
    }

    public static Object[] getMinMax(String tableName, String columnName) throws IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException, DBAppException {
        FileReader fr = new FileReader("src/main/java/resources/TablesMetaData/MetaData.csv");
        BufferedReader br = new BufferedReader(fr);
        String line;
        Object[] minMax = new Object[2];
        while ((line = br.readLine()) != null) {
            String[] values = line.split(",");
            if (values[0].equals(tableName) && values[1].equals(columnName)) {
                minMax[0] = Table.parseString(values[6], values[2]);
                minMax[1] = Table.parseString(values[7], values[2]);
                return minMax;
            }
        }

        throw new DBAppException("Column not found");
    }

    public static void updateCSV(String tableName, String columnName, String indexName, String indexType) throws IOException {
        FileReader fr = new FileReader("src/main/java/resources/TablesMetaData/MetaData.csv");
        BufferedReader br = new BufferedReader(fr);
        String line;
        List<String> lines = new ArrayList<String>();
        while ((line = br.readLine()) != null) {
            String[] values = line.split(",");
            if (values[0].equals(tableName) && values[1].equals(columnName)) {
                values[4] = indexName;
                values[5] = indexType;
                line = String.join(",", values);
            }
            lines.add(line);
        }
        br.close();
        fr.close();

        FileWriter fw = new FileWriter("src/main/java/resources/TablesMetaData/MetaData.csv");
        BufferedWriter bw = new BufferedWriter(fw);
        for (String s : lines) {
            bw.write(s + '\n');
        }
        bw.close();


    }

    public Vector<Hashtable<String, Object>> find(SQLTerm sqlTerm, SQLTerm sqlTerm1, SQLTerm sqlTerm2) throws IOException, ClassNotFoundException {
        Set<String> pages = root.find(sqlTerm, sqlTerm1, sqlTerm2);
        Vector<Hashtable<String, Object>> vector = new Vector<>();
        for (String page : pages) {
            Page p = (Page) Table.readObject(page);
            Vector<Hashtable<String, Object>> tuples = p.records;
            for (Hashtable<String, Object> tuple : tuples)
                if (statisfy(tuple.get(columnNames[0]), sqlTerm) && statisfy(tuple.get(columnNames[1]), sqlTerm1) && statisfy(tuple.get(columnNames[2]), sqlTerm2)) {
                    vector.add(tuple);
                }
        }
        return vector;
    }

    public static boolean statisfy(Object object, SQLTerm term) {
        Object x = term.get_objValue();
        switch (term.get_strOperator()) {
            case ">":
                return Table.CompareTwoObject(object, x) > 0;
            case ">=":
                return Table.CompareTwoObject(object, x) >= 0;
            case "<":
                return Table.CompareTwoObject(object, x) < 0;
            case "<=":
                return Table.CompareTwoObject(object, x) <= 0;
            case "!=":
                return !(Table.CompareTwoObject(object, x) == 0);
            case "=":
                return Table.CompareTwoObject(object, x) == 0;
        }
        return false;
    }

    public void add(Hashtable<String, Object> record, String pageAddress) throws DBAppException, IOException {
        root.insert(record.get(columnNames[0]), record.get(columnNames[1]), record.get(columnNames[2]), pageAddress);
    }

    public void remove(Hashtable<String, Object> record, String pageAddress) throws IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        root.remove(record.get(columnNames[0]), record.get(columnNames[1]), record.get(columnNames[2]), pageAddress, record);
    }
}
