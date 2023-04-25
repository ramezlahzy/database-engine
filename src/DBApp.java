import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Set;


public class DBApp {

    Hashtable<String, Table> tables;

    public void init() throws DBAppException {
        try {
            tables = new Hashtable<>();
            Set<String> names = new HashSet<>();
            FileReader fr = new FileReader("src/TablesMetaData/MetaData.csv");
            BufferedReader br = new BufferedReader(fr);
            String line = br.readLine();
            while (line != null) {
                String[] data = line.split(",");
                names.add(data[0]);
                line = br.readLine();
            }
            br.close();
            fr.close();
            for (String name : names) {
                tables.put(name, (Table) Table.readObject("src/Tables/" + name + ".ser"));
            }
        } catch (Exception e) {
            throw new DBAppException("Error in init because of " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        Class c = Class.forName("java.lang.Integer");
        Constructor constructor = c.getConstructor(String.class);
        Object minObject = constructor.newInstance("3");
        Object maxObject = constructor.newInstance("5");
        Comparable minComparable = (Comparable) minObject;
        Comparable maxComparable = (Comparable) maxObject;

        Object value = constructor.newInstance("4");
        if (minComparable.compareTo(value) > 0 || maxComparable.compareTo(value) < 0)
            System.out.println("out of range");
        else
            System.out.println("in range");
//        //TODO throw just through DBAppException
//        DBApp dbApp = new DBApp();
//        dbApp.init();
//        Hashtable<String, String> htblColNameType = new Hashtable();
//        htblColNameType.put("id", "java.lang.Integer");
//        htblColNameType.put("name", "java.lang.String");
//        htblColNameType.put("gpa", "java.lang.double");
//        Hashtable<String, String> htblColNameMin = new Hashtable();
//        htblColNameMin.put("id", "0");
//        htblColNameMin.put("name", "A");
//        htblColNameMin.put("gpa", "0.0");
//        Hashtable<String, String> htblColNameMax = new Hashtable();
//        htblColNameMax.put("id", "1000000");
//        htblColNameMax.put("name", "ZZZZZZZZZZZZZ");
//        htblColNameMax.put("gpa", "4.0");
//
//        dbApp.createTable("Student", "id", htblColNameType, htblColNameMin, htblColNameMax);
//
//        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//            put("id", 1);
//            put("name", "Ahmed");
//            put("gpa", 3.7);
//        }});
//
//        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//            put("id", 5);
//            put("name", "ramez");
//            put("gpa", 1.02);
//        }});
//
//        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//            put("id", 4);
//            put("name", "shawky");
//            put("gpa", .92);
//        }});
//
//        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//            put("id", 3);
//            put("name", "mohamed");
//            put("gpa", .84);
//        }});
//
//        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//            put("id", 2);
//            put("name", "mark");
//            put("gpa", 1.05);
//        }});
//
//        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//            put("id", 0);
//            put("name", "Mathew");
//            put("gpa", .7);
//        }});
//
//
//        System.out.println("Old");
//        System.out.println(dbApp.tables.get("Student"));
////        dbApp.deleteFromTable("Student",new Hashtable<String, Object>() {{
////            put("id", 5);
////            put("name", "mark");
////            put("gpa", 1.05);
////        }});
//        System.out.println("NEW");
//        System.out.println(dbApp.tables.get("Student"));
    }

    public void createTable(String strTableName,
                            String strClusteringKeyColumn,
                            Hashtable<String, String> htblColNameType,
                            Hashtable<String, String> htblColNameMin,
                            Hashtable<String, String> htblColNameMax)
            throws DBAppException, Exception {

        Table table = new Table(strTableName, strClusteringKeyColumn, htblColNameType, htblColNameMin, htblColNameMax);
        tables.put(strTableName, table);
        Table.writeObject(table, "src/Tables/" + strTableName + ".ser");
    }

    public void insertIntoTable(String strTableName, Hashtable<String, Object> htblColNameValue) throws DBAppException {
        try {
            Table table = tables.get(strTableName);
            table.insert(htblColNameValue);
        } catch (Exception e) {
            throw new DBAppException("Error in insertIntoTable \n Cause " + e.getMessage());
        }
    }

    public void deleteFromTable(String strTableName,
                                Hashtable<String, Object> htblColNameValue)
            throws DBAppException {
        try {
            tables.get(strTableName).delete(htblColNameValue);
        } catch (Exception e) {
            throw new DBAppException("Error in deleteFromTable \n Cause " + e.getMessage());
        }
    }

    public void updateTable(String strTableName,
                            String strClusteringKeyValue,
                            Hashtable<String, Object> htblColNameValue)
            throws DBAppException {
        try {
            tables.get(strTableName).update(strClusteringKeyValue, htblColNameValue);
        } catch (Exception e) {
            throw new DBAppException("Error in updateTable \n Cause " + e.getMessage());
        }
    }


}