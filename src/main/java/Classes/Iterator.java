package Classes;

import java.util.Vector;

public class Iterator implements java.util.Iterator {
    private int index;
    private Vector<String> records;

    public Iterator(Vector<String> records) {
        this.records = records;
        index = 0;
    }

    @Override
    public boolean hasNext() {
        return index < records.size();
    }

    @Override
    public Object next() {
        if (!hasNext())
            return null;
        return records.get(index++);
    }
}
