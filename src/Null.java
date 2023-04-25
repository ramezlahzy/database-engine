import java.io.Serializable;

public class Null implements Serializable{
    private static final long serialVersionUID = -3751200895591863099L;
    @Override
    public String toString() {
        return "null";
    }
    @Override
    public boolean equals(Object o) {
        return o == null || o instanceof Null;
    }

}
