
import javax.xml.crypto.Data;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.Vector;

public class Table {


    public static void main(String args[]) throws DBAppException, IOException, ClassNotFoundException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {

    }

    public Table(String tableName, String clusteringKey, Vector<String> columnNames, Vector<String> columnTypes, Vector<Object> minValues, Vector<Object> maxValues) throws DBAppException, IOException {
        File file = new File("Tables/" + tableName + ".csv");
        file.setWritable(true);
        FileWriter fw = new FileWriter(file.getAbsoluteFile());
        BufferedWriter bw = new BufferedWriter(fw);
        for (int i = 0; i < columnNames.size(); i++) {
            try{
            switch (columnTypes.get(i)) {
                case "java.lang.Integer":
                    new Integer(minValues.get(i).toString());
                    new Integer(maxValues.get(i).toString());
                    break;
                case "java.lang.Double":
                    new Double(minValues.get(i).toString());
                    new Double(maxValues.get(i).toString());
                    break;
                case "java.lang.String":
                    new String(minValues.get(i).toString());
                    new String(maxValues.get(i).toString());

                    break;
                case "java.util.Date":
                    new Date(minValues.get(i).toString());
                    new Date(maxValues.get(i).toString());
                    columnTypes.set(i, "Date");
                    break;
                default:
                    throw new DBAppException("Invalid column type");
            }
            }catch (Exception e){
                throw new DBAppException("Invalid Minimum or Maximum type");
            }

            if (clusteringKey.equals(columnNames.get(i)))
                bw.write(tableName + "," + columnNames.get(i) + "," + columnTypes.get(i) + ",True,null,null," + minValues.get(i) + "," + maxValues.get(i));
            else
                bw.write(tableName + "," + columnNames.get(i) + "," + columnTypes.get(i) + ",False,null,null," + minValues.get(i) + "," + maxValues.get(i));
        }
        bw.close();
        try {
            file.createNewFile();
        } catch (Exception e) {
            throw new DBAppException("Error creating table file" + e.getMessage());
        }

    }


}


