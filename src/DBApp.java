import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Set;


public class DBApp {

    Hashtable<String, Table> tables;

    public DBApp() throws DBAppException {
        try {
            init();
        } catch (Exception e) {
           throw new DBAppException(e.getMessage());
        }
    }
    public void init() throws DBAppException, IOException, ClassNotFoundException {
//        try {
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
//        } catch (Exception e) {
//            throw new DBAppException("Error in init because of " + e.getMessage());
//        }
    }

    public static void main(String[] args) throws Exception {
//        Page page = (Page) Table.readObject("src/Pages/Student 0.ser");
        // read object from address src/Pages/Student 0.ser
        String address = "src/Pages/Student0.ser";
//        Page object = new Page(1,1,"id",);
//        object.records.add(new Hashtable<String, Object>() {{
//            put("id", 1);
//            put("name", "Ahmed");
//            put("gpa", 3.7);
//        }});



//        Table.writeObject(object, address);

//        FileInputStream fileIn = new FileInputStream(address);
//        ObjectInputStream in = new ObjectInputStream(fileIn);
//        in.readObject();

        DBApp dbApp = new DBApp();
        System.out.println(dbApp.tables);
//        {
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
//        htblColNameMax.put("name", "zzzzzzzzzzzzz");
//        htblColNameMax.put("gpa", "4.0");
//
//            dbApp.createTable("Student", "id", htblColNameType, htblColNameMin, htblColNameMax);
//
//            dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//                put("id", 1);
//                put("name", "Ahmed");
//                put("gpa", 3.7);
//            }});
//
//            dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//                put("id", 5);
//                put("name", "ramez");
//                put("gpa", 1.02);
//            }});
//
//            dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//                put("id", 4);
//                put("name", "shawky");
//                put("gpa", .92);
//            }});
//
//            dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//                put("id", 3);
//                put("name", "mohamed");
//                put("gpa", .84);
//            }});
//
//            dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//                put("id", 2);
//                put("name", "mark");
//                put("gpa", 1.05);
//            }});
//
//            dbApp.insertIntoTable("Student", new Hashtable<String, Object>() {{
//                put("id", 0);
//                put("name", "Mathew");
//                put("gpa", .7);
//            }});
//
//
//            System.out.println("Old");
//        System.out.println(dbApp.tables.get("Student"));
//        }
//
//
//        Hashtable<String, String> htblColNameType2 = new Hashtable();
//        htblColNameType2.put("id", "java.lang.Integer");
//        htblColNameType2.put("name", "java.lang.String");
//        htblColNameType2.put("Teacher", "java.lang.String");
//        Hashtable<String, String> htblColNameMin2 = new Hashtable();
//        htblColNameMin2.put("id", "0");
//        htblColNameMin2.put("name", "A");
//        htblColNameMin2.put("Teacher", "A");
//        Hashtable<String, String> htblColNameMax2 = new Hashtable();
//        htblColNameMax2.put("id", "1000000");
//        htblColNameMax2.put("name", "zzzzzzzzzzzzzzzzz");
//        htblColNameMax2.put("Teacher", "zzzzzzzzzzzzzzzzz");
//        dbApp.createTable("Course", "id", htblColNameType2, htblColNameMin2, htblColNameMax2);
//
//        //add values
//        dbApp.insertIntoTable("Course", new Hashtable<String, Object>() {{
//            put("id", 1);
//            put("name", "Math");
//            put("Teacher", "Ahmed");
//        }});
//        dbApp.insertIntoTable("Course", new Hashtable<String, Object>() {{
//            put("id", 2);
//            put("name", "English");
//            put("Teacher", "Mohamed");
//        }});
//        dbApp.insertIntoTable("Course", new Hashtable<String, Object>() {{
//            put("id", 3);
//            put("name", "Physics");
//            put("Teacher", "Mark");
//        }});
//        dbApp.insertIntoTable("Course", new Hashtable<String, Object>() {{
//            put("id", 4);
//            put("name", "Chemistry");
//            put("Teacher", "Ramez");
//        }});
//        dbApp.insertIntoTable("Course", new Hashtable<String, Object>() {{
//            put("id", 5);
//            put("name", "Biology");
//            put("Teacher", "Shawky");
//        }});
//        dbApp.insertIntoTable("Course", new Hashtable<String, Object>() {{
//            put("id", 6);
//            put("name", "History");
//            put("Teacher", "Mathew");
//        }});
//        dbApp.insertIntoTable("Course", new Hashtable<String, Object>() {{
//            put("id", 7);
//            put("name", "Geography");
//            put("Teacher", "Ahmed");
//        }});
//        dbApp.insertIntoTable("Course", new Hashtable<String, Object>() {{
//            put("id", 8);
//            put("name", "Philosophy");
//            put("Teacher", "Mohamed");
//        }});
//        System.out.println("second table");
//        System.out.println(dbApp.tables.get("Course"));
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

    public void insertIntoTable(String strTableName, Hashtable<String, Object> htblColNameValue) throws DBAppException, IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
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