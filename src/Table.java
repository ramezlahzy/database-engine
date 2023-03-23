
import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

public class Table {


    static Vector<String> pages;
    static String ClusteringKey;
    static long idPage = 0;

    public static void main(String[] args) throws IOException, ClassNotFoundException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException, InterruptedException, DBAppException {


    }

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
        for (int i = 0; i < names.length; i++) {
            String name = names[i].toString();
            try {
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
            } catch (Exception e) {
                throw new DBAppException("Invalid Minimum or Maximum type " + name + " " + minValues.get(name) + " " + maxValues.get(name));
            }
            if (clusteringKey.equals(name))
                bw.write(tableName + "," + name + "," + columnTypes.get(name) + ",True,null,null," + minValues.get(name) + "," + maxValues.get(name) + '\n');
            else
                bw.write(tableName + "," + name + "," + columnTypes.get(name) + ",False,null,null," + minValues.get(name) + "," + maxValues.get(name) + '\n');
        }
        bw.close();


    }

    public void insert(Hashtable<String, Object> record) {

        // addresses 1 , 2 , 3 , 4 , 5
        int low = 0;
        int high = pages.size() - 1;
        int mid = 0;
        if (pages.size() == 0) {
            Page page = new Page(record.get(ClusteringKey), record.get(ClusteringKey));
            try {
                FileOutputStream fileOut = new FileOutputStream("/Pages/" + idPage + ".ser");
                ObjectOutputStream out = new ObjectOutputStream(fileOut);
                out.writeObject(page);
                out.close();
                fileOut.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            idPage++;
        }
        while (low <= high) {
            mid = (low + high) / 2;
            String address = pages.get(mid);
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
            if (record.get(ClusteringKey).toString().compareTo(page.minRange.toString()) < 0)
                high = mid - 1;
            else if (record.get(ClusteringKey).toString().compareTo(page.maxRange.toString()) > 0)
                low = mid + 1;
            else {
                insert(record, mid);
                break;
            }
        }
    }

    public void insert(Hashtable<String, Object> record, int indexForPage) {


    }

/*
1 2 5 6 (-infinity -> 6 )
7 10 20 30  (7 -> 39)
40 (40 -> finite)

1 4 6
9 18 19
20 30



 */
}


