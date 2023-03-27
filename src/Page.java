import java.io.Serializable;
import java.util.Hashtable;
import java.util.Vector;

public class Page implements Serializable {
    public Vector<Hashtable<String, Object>> records;
    public Object minRange;
    public Object maxRange;
    public String ClusterKey;
    public Page(Object minRange, Object maxRange,String ClusterKey) {
        this.records = new Vector<>();
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.ClusterKey=ClusterKey;
    }
    public void insert(Hashtable<String,Object> record){
        records.add(record);
    }
}
