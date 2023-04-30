import java.io.*;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Set;


public class DBApp {

    Hashtable<String, Table> tables;

    public DBApp() throws DBAppException {
        try {
            init();
        } catch (Exception e) {
//            e.printStackTrace();
            throw new DBAppException(e.getMessage());
        }
    }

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
//            e.printStackTrace();
            throw new DBAppException("Error in init because of " + e.getMessage());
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
            Table.writeObject(table, "src/Tables/" + strTableName + ".ser");
        } catch (Exception e) {
//            e.printStackTrace();
            throw new DBAppException("Error in createTable \n Cause " + e.getMessage());
        }
    }

    public void insertIntoTable(String strTableName, Hashtable<String, Object> htblColNameValue) throws
            DBAppException {
        try {
            Table table = tables.get(strTableName);
            table.insert(htblColNameValue);
        } catch (Exception e) {
//            e.printStackTrace();
            throw new DBAppException("Error in insertIntoTable \n Cause " + e.getMessage());
        }
    }

    public void deleteFromTable(String strTableName,
                                Hashtable<String, Object> htblColNameValue)
            throws DBAppException {
        try {
            tables.get(strTableName).delete(htblColNameValue);
        } catch (Exception e) {

//            e.printStackTrace();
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

//            e.printStackTrace();
            throw new DBAppException("Error in updateTable \n Cause " + e.getMessage());
        }
    }


}