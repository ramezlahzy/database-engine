import java.io.Serializable;

public class Null implements Serializable{
    @Override
    public String toString() {
        return "null";
    }
    @Override
    public boolean equals(Object o) {
        return o == null || o instanceof Null;
    }

}
