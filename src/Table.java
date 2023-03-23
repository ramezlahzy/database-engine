
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

public class Table {


    static Vector<String> pages;

    public static void main(String[] args) throws IOException, ClassNotFoundException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException, InterruptedException, DBAppException {


    }

    public Table(String tableName, String clusteringKey, Hashtable<String, String> columnTypes, Hashtable<String, String> minValues, Hashtable<String, String> maxValues) throws DBAppException, IOException {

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



}


