import java.io.IOException;
import java.util.Hashtable;
import java.util.Vector;

public class DBApp {

    Hashtable<String, Table> tables;

    public void init() {
        tables = new Hashtable<>();
        //TODO load all table from hard disk
    }

    public static void main(String[] args) throws Exception {
        DBApp dbApp = new DBApp();
        dbApp.init();
        Hashtable<String, String> htblColNameType = new Hashtable();
        htblColNameType.put("id", "java.lang.Integer");
        htblColNameType.put("name", "java.lang.String");
        htblColNameType.put("gpa", "java.lang.double");
        Hashtable<String, String> htblColNameMin = new Hashtable();
        htblColNameMin.put("id", "0");
        htblColNameMin.put("name", "A");
        htblColNameMin.put("gpa", "0.0");
        Hashtable<String, String> htblColNameMax = new Hashtable();
        htblColNameMax.put("id", "1000000");
        htblColNameMax.put("name", "ZZZZZZZZZZZZZ");
        htblColNameMax.put("gpa", "4.0");

        dbApp.createTable("Student", "gpa", htblColNameType, htblColNameMin, htblColNameMax);
        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
            put("id", 1);
            put("name", "Ahmed");
            put("gpa", 3.7);
        }});

        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
            put("id", 5);
            put("name", "ramez");
            put("gpa", 1.02);
        }});

        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
            put("id", 4);
            put("name", "shawky");
            put("gpa", .92);
        }});

        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
            put("id", 3);
            put("name", "mohamed");
            put("gpa", .84);
        }});

        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
            put("id", 2);
            put("name", "mark");
            put("gpa", 1.05);
        }});

        dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
            put("id", 0);
            put("name", "Mathew");
            put("gpa", .7);
        }});

//        for (int i = 10; i >= 0; i--) {
//            final int j = i;
//            dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//                put("id", j);
//                put("name", "Mathew");
//                put("gpa", .7);
//            }});
//        }


        System.out.println(dbApp.tables.get("Student"));
    }

    public void createTable(String strTableName,
                            String strClusteringKeyColumn,
                            Hashtable<String, String> htblColNameType,
                            Hashtable<String, String> htblColNameMin,
                            Hashtable<String, String> htblColNameMax)
            throws DBAppException, Exception {
        tables.put(strTableName, new Table(strTableName, strClusteringKeyColumn, htblColNameType, htblColNameMin, htblColNameMax));
        //TODO add to hard disk
    }

    public void insertIntoTable(String strTableName, Hashtable<String, Object> htblColNameValue) throws DBAppException, IOException, ClassNotFoundException {
        Table table = tables.get(strTableName);
        table.insert(htblColNameValue);
    }

}