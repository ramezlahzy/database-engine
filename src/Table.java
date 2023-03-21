
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Vector;

public class Table {


    public Table(String tableName, String clusteringKey, Vector<String> columnNames, Vector<String> columnTypes, Vector<Object> minValues, Vector<Object> maxValues) throws DBAppException, IOException {
        File file = new File("Tables/" + tableName + ".csv");
        file.setWritable(true);
        for (int i = 0; i < columnNames.size(); i++) {

        }
        try {
            file.createNewFile();
        } catch (Exception e) {
            throw new DBAppException("Error creating table file" + e.getMessage());
        }

    }


}


