package Octree;

import Classes.DBAppException;

import java.io.Serializable;
import java.util.Date;

public class Range  implements Serializable {
    Object min, max;

    public Range(Object min, Object max) {
        this.min = min;
        this.max = max;

    }

    public Range[] split() throws DBAppException {
        Object mid = null;
        if (min instanceof String)
            mid = getMiddleString((String) min, (String) max, Math.min(((String) max).length(), ((String) min).length()));
        else if (min instanceof Integer)
            mid = (Integer) min + ((Integer) max - (Integer) min) / 2;
        else if (min instanceof Double)
            mid = ((Double) min + (Double) max) / 2;
        else if (min instanceof Date)
            mid = new Date((((Date) min).getTime() + ((Date) max).getTime()) / 2);
        else
            throw new DBAppException("Unsupported data type");
        Range[] ranges = new Range[2];
        ranges[0] = new Range(min, mid);
        ranges[1] = new Range(mid, max);
        return ranges;
    }

    // False when the middle falls on one of the ends, so halving would not make the range smaller.
    @SuppressWarnings("unchecked")
    public boolean canSplit() throws DBAppException {
        Comparable<Object> mid = (Comparable<Object>) split()[0].max;
        return mid.compareTo(min) > 0 && mid.compareTo(max) < 0;
    }

    public boolean contains(Object x) {
        if (x instanceof String)
            return ((String) x).compareTo((String) min) >= 0 && ((String) x).compareTo((String) max) <= 0;
        else if (x instanceof Integer)
            return (Integer) x >= (Integer) min && (Integer) x <= (Integer) max;
        else if (x instanceof Double)
            return (Double) x >= (Double) min && (Double) x <= (Double) max;
        else if (x instanceof Date)
            return ((Date) x).compareTo((Date) min) >= 0 && ((Date) x).compareTo((Date) max) <= 0;
        else
            return false;
    }

    static String getMiddleString(String S, String T, int N) {
        int[] a1 = new int[N + 1];
        for (int i = 0; i < N; i++)
            a1[i + 1] = (int) S.charAt(i) - 97 + (int) T.charAt(i) - 97;
        for (int i = N; i >= 1; i--) {
            a1[i - 1] += a1[i] / 26;
            a1[i] %= 26;
        }
        for (int i = 0; i <= N; i++) {
            if ((a1[i] & 1) != 0)
                if (i + 1 <= N)
                    a1[i + 1] += 26;
            a1[i] = a1[i] / 2;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= N; i++)
            sb.append((char) (a1[i] + 97));
        return sb.toString();
    }


    @Override
    public String toString() {
        return  min +
                "-> " + max ;
    }
}
