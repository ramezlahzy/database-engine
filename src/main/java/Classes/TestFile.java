package Classes;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.Hashtable;

public class TestFile {
    public static void main(String[] args) throws Exception {
        DBApp dbApp = new DBApp();
//        dbApp.createIndex("Student", new String[]{"ikd", "name", "age"});
    }

    public static void insert(DBApp dbApp) throws DBAppException, IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
//        insert(dbApp);
//        dbApp.deleteFromTable("Student",new Hashtable<String,Object>(){
//            {
//                put("id",1011);
//                put("age",9);
//            }
//        });

//        Hashtable<String, Object> o = new Hashtable<>();
//        o.put("id", 33);
//        o.put("name", "mo");
//        o.put("age",33);
//        dbApp.updateTable("Student","molk", o);
//        System.out.println(dbApp.tables);
        Hashtable<String, String> min = new Hashtable<>();
        min.put("id", "0");
        min.put("name", "A");
        min.put("age", "0");
        Hashtable<String, String> max = new Hashtable<>();
        max.put("id", "1000000");
        max.put("name", "zzzzzzzzzzz");
        max.put("age", "100000");
        Hashtable<String, String> types = new Hashtable<>();
        types.put("id", "java.lang.Integer");
        types.put("name", "java.lang.String");
        types.put("age", "java.lang.Integer");
//        dbApp.createTable("Student", "name", types, min, max);


//        Hashtable<String, String> min = new Hashtable<>();
//        min.put("CourseName", "A");
//        min.put("CourseCode", "0");
//        min.put("CreditHours", "0");
//        min.put("Semester", "0");
//        min.put("Date", "1/1/2002");
//        Hashtable<String, String> max = new Hashtable<>();
//        max.put("CourseName", "zzzzzzzzz");
//        max.put("CourseCode", "10000");
//        max.put("CreditHours", "10000");
//        max.put("Semester", "10000");
//        max.put("Date", "1/1/2020");
//        Hashtable<String, String> types = new Hashtable<>();
//        types.put("CourseName", "java.lang.String");
//        types.put("CourseCode", "java.lang.Integer");
//        types.put("CreditHours", "java.lang.Integer");
//        types.put("Semester", "java.lang.Integer");
//        types.put("Date", "java.util.Date");
//        dbApp.createTable("Lecture", "Date", types, min, max);
//        Hashtable<String, Object> o = new Hashtable<>();
//        o.put("CourseName", "A");
//        o.put("CourseCode", 0);
//        o.put("CreditHours", 0);
//        o.put("Semester", 0);
//        o.put("Date", new Date("1/1/2002"));
//        dbApp.insertIntoTable("Lecture", o);
//        o.put("Date", new Date("1/1/2004"));
//        dbApp.insertIntoTable("Lecture", o);
//        o.put("Date", new Date("3/1/2019"));
//        dbApp.insertIntoTable("Lecture", o);
//        dbApp.createTable("Course", "CourseCode", types, min, max);
//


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
//        insert(1012, "Ali", 31, dbApp);
//        insert(1013, "sdf", 32, dbApp);
//        insert(1014, "Yehia", 33, dbApp);
//        insert(1015, "sdf", 34, dbApp);
//        insert(1016, "sdf", 35, dbApp);
//        insert(1017, "Ramez", 36, dbApp);
//        insert(1018, "Nashaat", 37, dbApp);
//        insert(1019, "Nashaat", 38, dbApp);
//        insert(1020, "Ramez", 39, dbApp);
//        insert(1021, "Shawqy", 40, dbApp);
//        insert(1022, "Shawqy", 41, dbApp);
//        insert(1023, "Shawqy", 42, dbApp);


    }


    public static void insert(int id, String name, int age, DBApp db) throws DBAppException, IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        Hashtable<String, Object> o = new Hashtable<>();
        o.put("id", id);
        o.put("name", name);
        o.put("age", age);
        db.insertIntoTable("Student", o);
    }
}
