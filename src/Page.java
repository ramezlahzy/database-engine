import java.io.Serializable;
import java.util.Hashtable;
import java.util.Vector;

public class Page implements Serializable {
    Vector<Hashtable<String, Object>> records;

    public Page() {
        this.records = new Vector<Hashtable<String, Object>>();
    }
    public void insert(Hashtable<String,Object> record){
        records.add(record);
    }
}
