package Classes;
import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Set;
public class DBApp {

    Hashtable<String, Table> tables;

    public static void main(String[] args) {

    }

    public void createIndex(String strTableName, String[] strarrColName) throws DBAppException, IOException, ClassNotFoundException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        Table table = tables.get(strTableName);
        if (table == null)
            throw new DBAppException("Table does not exist");
        table.createIndex(strarrColName);
    }

    public Iterator selectFromTable(SQLTerm[] arrSQLTerms, String[] strarrOperators) throws DBAppException, IOException, ClassNotFoundException {
        return tables.get(arrSQLTerms[0]._strTableName).select(arrSQLTerms, strarrOperators);
    }


    public DBApp() throws DBAppException {
        try {
            init();
        } catch (Exception e) {
            throw new DBAppException(e.getMessage());
        }
    }

    public void init() throws DBAppException, IOException, ClassNotFoundException {
        tables = new Hashtable<>();
        Set<String> names = new HashSet<>();
        FileReader fr = new FileReader("src/main/java/resources/TablesMetaData/MetaData.csv");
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
            tables.put(name, (Table) Table.readObject("src/main/java/resources/Tables/" + name + ".ser"));
        }

    }


    public void createTable(String strTableName,
                            String strClusteringKeyColumn,
                            Hashtable<String, String> htblColNameType,
                            Hashtable<String, String> htblColNameMin,
                            Hashtable<String, String> htblColNameMax)
            throws DBAppException {
        try {
            Table table = new Table(strTableName, strClusteringKeyColumn, htblColNameType, htblColNameMin, htblColNameMax);
            tables.put(strTableName, table);
            Table.writeObject(table, "src/main/java/resources/Tables/" + strTableName + ".ser");
        } catch (Exception e) {
            throw new DBAppException("Error in createTable \n Cause " + e.getMessage());
        }
    }

    public void insertIntoTable(String strTableName, Hashtable<String, Object> htblColNameValue) throws
            DBAppException {
        try {
            Table table = tables.get(strTableName);
            table.insert(htblColNameValue);
        } catch (Exception e) {
            e.printStackTrace();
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

    public Iterator parseSQL(StringBuffer sql) {
        return null;
    }


}
