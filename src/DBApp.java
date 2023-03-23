import java.io.IOException;
import java.util.Hashtable;

public class DBApp {

    public static void main(String[] args) throws DBAppException, IOException {
        String strTableName = "Student";

        DBApp dbApp = new DBApp();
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
        htblColNameMax.put("name", "ZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZ");
        htblColNameMax.put("gpa", "4.0");
        dbApp.createTable(strTableName, "id", htblColNameType, htblColNameMin, htblColNameMax);
    }

    public void createTable(String strTableName,
                            String strClusteringKeyColumn,
                            Hashtable<String, String> htblColNameType,
                            Hashtable<String, String> htblColNameMin,
                            Hashtable<String, String> htblColNameMax)
            throws DBAppException, IOException {
        new Table(strTableName, strClusteringKeyColumn, htblColNameType, htblColNameMin, htblColNameMax);
    }

    public void insertIntoTable(String strTableName,
                                Hashtable<String, Object> htblColNameValue)
            throws DBAppException {



    }

    public void updateTable(String strTableName,
                            String strClusteringKeyValue,
                            Hashtable<String, Object> htblColNameValue)
            throws DBAppException {


    }

    public void deleteFromTable(String strTableName,
                                Hashtable<String, Object> htblColNameValue)
            throws DBAppException {


    }
}