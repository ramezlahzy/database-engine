//https://github.com/ramezlahzy/DataBaseEngine.git
import com.sun.javaws.IconUtil;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

public class Table implements Serializable {


    static Vector<String> pages;
    static String ClusteringKey;
    static long idPage = 0;

    public Table(String tableName, String clusteringKey, Hashtable<String, String> columnTypes, Hashtable<String, String> minValues, Hashtable<String, String> maxValues) throws DBAppException, IOException {
        this.ClusteringKey = clusteringKey;
        pages = new Vector<>();
        File file = new File("src/Tables/" + tableName + ".csv");
        try {
            file.setWritable(true);
            file.createNewFile();
        } catch (Exception e) {
            throw new DBAppException("Error creating table file" + e.getMessage());
        }
        FileWriter fw = new FileWriter(file.getAbsoluteFile());
        BufferedWriter bw = new BufferedWriter(fw);
        Object[] names = columnTypes.keySet().toArray();
        DBAppException exception = checkTypes(tableName, clusteringKey, columnTypes, minValues, maxValues);
        if (exception != null)
            throw exception;
        for (int i = 0; i < names.length; i++) {
            String name = names[i].toString();
            if (clusteringKey.equals(name))
                bw.write(tableName + "," + name + "," + columnTypes.get(name) + ",True,null,null," + minValues.get(name) + "," + maxValues.get(name) + '\n');
            else
                bw.write(tableName + "," + name + "," + columnTypes.get(name) + ",False,null,null," + minValues.get(name) + "," + maxValues.get(name) + '\n');
        }
        bw.close();
    }

    public DBAppException checkTypes(String tableName, String clusteringKey, Hashtable<String, String> columnTypes, Hashtable<String, String> minValues, Hashtable<String, String> maxValues) {
        Object[] names = columnTypes.keySet().toArray();
        try {
            for (int i = 0; i < names.length; i++) {
                String name = names[i].toString();
                switch (columnTypes.get(name)) {
                    case "java.lang.Integer":
                        new Integer(minValues.get(name).toString());
                        new Integer(maxValues.get(name).toString());
                        break;
                    case "java.lang.double":
                        new Double(minValues.get(name).toString());
                        new Double(maxValues.get(name).toString());
                        break;
                    case "java.lang.String":
                        new String(minValues.get(name).toString());
                        new String(maxValues.get(name).toString());

                        break;
                    case "java.util.Date":
                        new Date(minValues.get(name).toString());
                        new Date(maxValues.get(name).toString());
                        break;
                    default:
                        throw new DBAppException("Invalid column type");
                }
            }

        } catch (DBAppException db) {
            return db;
        }
        return null;
    }

    public boolean checkNoPages(Hashtable<String, Object> record) throws IOException {
        if (pages.size() == 0) {
            Page page = new Page(record.get(ClusteringKey), record.get(ClusteringKey), ClusteringKey);
            FileOutputStream fileOut = new FileOutputStream("/Pages/" + idPage + ".ser");
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            out.writeObject(page);
            out.close();
            fileOut.close();
            idPage++;
            return true;
        }
        return false;
    }

    public void insert(Hashtable<String, Object> record) throws IOException, ClassNotFoundException {
        if (checkNoPages(record))
            return;
        int low = 0;
        int high = pages.size() - 1;
        int mid;
        int ans = 0;
        while (low <= high) {
            mid = (low + high) / 2;
            Page prevPage = null;
            Page nextPage = null;
            if (mid != pages.size() - 1)
                nextPage = getPageWithIndex(mid + 1);
            if (mid != 0)
                prevPage = getPageWithIndex(mid - 1);
            if (nextPage == null && prevPage == null) {
                ans = mid;
                break;
            }
            if (nextPage == null) {
                Object o1 = record.get(ClusteringKey);
                Object o2 = prevPage.records.get(record.size() - 1);
                if (CompareTwoObject(o1, o2) > 0) {
                    ans = mid;
                    high = mid - 1;
                } else
                    low = mid + 1;
            } else if (prevPage == null) {
                Object o1 = record.get(ClusteringKey);
                Object o2 = nextPage.records.get(0);
                if (CompareTwoObject(o1, o2) < 0) {
                    ans = mid;
                    high = mid - 1;
                } else
                    low = mid + 1;

            } else {




                Object prev=prevPage.records.get(record.size()-1);
                Object next=nextPage.records.get(0);
                Object wantToInserted=record.get(ClusteringKey);


                if (CompareTwoObject(prev,wantToInserted)>0)
                    high=mid-1;
                else if (CompareTwoObject(wantToInserted,next)>0)
                    low=mid+1;
                else{
                    ans=mid;
                    high=mid-1;
                }








            }
        }
        insert(record,ans);
    }

    public Page getPageWithIndex(int index) throws IOException, ClassNotFoundException {
        Page page = null;
        String address = pages.get(index);
        FileInputStream fileIn = new FileInputStream("/Pages/" + address + ".ser");
        ObjectInputStream in = new ObjectInputStream(fileIn);
        page = (Page) in.readObject();
        in.close();
        fileIn.close();
        return page;
    }

    public void insert(Hashtable<String, Object> record, int indexForPage) {
        String address = pages.get(indexForPage);
        Page page;
        try {
            FileInputStream fileIn = new FileInputStream("/Pages/" + address + ".ser");
            ObjectInputStream in = new ObjectInputStream(fileIn);
            page = (Page) in.readObject();
            in.close();
            fileIn.close();
        } catch (Exception i) {
            i.printStackTrace();
            return;
        }
        page.insert(record);
        try {
            FileOutputStream fileOut = new FileOutputStream("/Pages/" + address + ".ser");
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            out.writeObject(page);
            out.close();
            fileOut.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int CompareTwoObject(Object o1, Object o2) {
        if (o1 instanceof Integer) {
            return ((Integer) o1).compareTo((Integer) o2);
        }
        if (o1 instanceof String) {
            return ((String) o1).compareTo((String) o2);
        }
        if (o1 instanceof Date) {
            return ((Date) o1).compareTo((Date) o2);
        }
        return ((Double) o1).compareTo((Double) o2);

    }

}


