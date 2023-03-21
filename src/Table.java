
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Vector;

public class Table {


    public static void main(String args[]) throws DBAppException, IOException {

    }

    public Table(String tableName, String clusteringKey, Vector<String> columnNames, Vector<String> columnTypes, Vector<Object> minValues, Vector<Object> maxValues) throws DBAppException, IOException {
        File file = new File("Tables/" + tableName + ".csv");
        file.setWritable(true);
        FileWriter fw = new FileWriter(file.getAbsoluteFile());
        BufferedWriter bw = new BufferedWriter(fw);
        for (int i = 0; i < columnNames.size(); i++) {
            if (clusteringKey.equals(columnNames.get(i)))
                bw.write(columnNames.get(i) + "," + columnTypes.get(i) + ",True," + minValues.get(i) + "," + maxValues.get(i));
            else
                bw.write(columnNames.get(i) + "," + columnTypes.get(i) + ",False," + minValues.get(i) + "," + maxValues.get(i));
        }
        bw.close();
        try {
            file.createNewFile();
        } catch (Exception e) {
            throw new DBAppException("Error creating table file" + e.getMessage());
        }

    }


}


