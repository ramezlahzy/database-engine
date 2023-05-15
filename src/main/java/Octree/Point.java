package Octree;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Vector;

public class Point<T> implements Serializable {
    Object x,y,z;
    Vector<T> duplicates;
    public Point(Object x, Object y, Object z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.duplicates = new Vector<>();
    }
    public void addData(T data){
        this.duplicates.add(data);
    }
    public Vector<T> getDuplicates(){
        return duplicates;
    }

    @Override
    public String toString() {
        return duplicates.toString();
    }
}