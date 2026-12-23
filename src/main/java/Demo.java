import Classes.DBApp;
import Classes.SQLTerm;

import java.util.Hashtable;
import java.util.Iterator;

public class Demo {

    public static void main(String[] args) throws Exception {
        DBApp db = new DBApp();

        Hashtable<String, String> types = new Hashtable<>();
        Hashtable<String, String> min = new Hashtable<>();
        Hashtable<String, String> max = new Hashtable<>();
        column("id", "java.lang.Integer", "0", "1000", types, min, max);
        column("name", "java.lang.String", "a", "zzzzzzzzzz", types, min, max);
        column("age", "java.lang.Integer", "0", "120", types, min, max);
        String table = "Student" + System.currentTimeMillis();
        db.createTable(table, "id", types, min, max);

        String[] names = {"adam", "bella", "carl", "dina", "emil", "farah", "george"};
        for (int i = 0; i < names.length; i++)
            db.insertIntoTable(table, row(i + 1, names[i], 18 + i));

        db.createIndex(table, new String[]{"id", "name", "age"});

        System.out.println("id > 2 AND name >= c AND age < 23 (uses the index)");
        SQLTerm[] terms = {
                new SQLTerm(table, "id", ">", 2),
                new SQLTerm(table, "name", ">=", "c"),
                new SQLTerm(table, "age", "<", 23)};
        print(db.selectFromTable(terms, new String[]{"AND", "AND"}));

        System.out.println("update id 4 to age 30, delete id 5, then the same query");
        Hashtable<String, Object> change = new Hashtable<>();
        change.put("age", 30);
        db.updateTable(table, "4", change);
        Hashtable<String, Object> key = new Hashtable<>();
        key.put("id", 5);
        db.deleteFromTable(table, key);
        print(db.selectFromTable(terms, new String[]{"AND", "AND"}));
    }

    private static void column(String name, String type, String low, String high, Hashtable<String, String> types,
                               Hashtable<String, String> min, Hashtable<String, String> max) {
        types.put(name, type);
        min.put(name, low);
        max.put(name, high);
    }

    private static Hashtable<String, Object> row(int id, String name, int age) {
        Hashtable<String, Object> row = new Hashtable<>();
        row.put("id", id);
        row.put("name", name);
        row.put("age", age);
        return row;
    }

    private static void print(Iterator rows) {
        while (rows.hasNext())
            System.out.println("  " + rows.next());
    }
}
