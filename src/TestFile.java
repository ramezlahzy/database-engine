import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Hashtable;

public class TestFile {
    public static void main(String[] args) throws DBAppException, IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        DBApp dbApp = new DBApp();
        Table table = dbApp.tables.get("Student");
        System.out.println(Table.readObject(table.pages.get(table.pages.size() - 1)));
    }

    public static void insert(DBApp dbApp) throws DBAppException, IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        insert(10100, "Ahmed", 20, dbApp);
        insert(102, "Mohamed", 21, dbApp);
        insert(130, "Ali", 22, dbApp);
        insert(104, "Mahmoud", 23, dbApp);
        insert(105, "Khaled", 24, dbApp);
        insert(106, "Hassan", 25, dbApp);
        insert(107, "Omar", 26, dbApp);
        insert(108, "Amr", 27, dbApp);
        insert(109, "Youssef", 28, dbApp);
        insert(1010, "ee", 29, dbApp);
        insert(1011, "sfd", 30, dbApp);
        insert(1012, "Ali", 31, dbApp);
        insert(1013, "sdf", 32, dbApp);
        insert(1014, "Yehia", 33, dbApp);
        insert(1015, "sdf", 34, dbApp);
        insert(1016, "sdf", 35, dbApp);
        insert(1017, "Ramez", 36, dbApp);
        insert(1018, "Nashaat", 37, dbApp);
        insert(1019, "Nashaat", 38, dbApp);
        insert(1020, "Ramez", 39, dbApp);
        insert(1021, "Shawqy", 40, dbApp);
        insert(1022, "Shawqy", 41, dbApp);
        insert(1023, "Shawqy", 42, dbApp);
    }

    public static void insert(int id, String name, double age, DBApp db) throws DBAppException, IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        db.insertIntoTable("Student", new Hashtable<String, Object>() {{
            put("id", id);
            put("name", name);
            put("gpa", age);
        }});
    }
}
