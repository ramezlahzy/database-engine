//https://github.com/ramezlahzy/DataBaseEngine.git

import java.io.*;
import java.util.Date;
import java.util.Hashtable;
import java.util.Vector;

public class Table implements Serializable {
    public Vector<String> pages;
    public String ClusteringKey;
    public long idPage = 0;
    public String tableName;

    public Table(String tableName, String clusteringKey, Hashtable<String, String> columnTypes, Hashtable<String, String> minValues, Hashtable<String, String> maxValues) throws DBAppException, Exception {
        this.tableName = tableName;
        this.ClusteringKey = clusteringKey;
        pages = new Vector<>();
        File file = new File("src/TablesMetaData/" + tableName + ".csv");
        file.setWritable(true);
        file.createNewFile();
        FileWriter fw = new FileWriter(file.getAbsoluteFile());
        BufferedWriter bw = new BufferedWriter(fw);
        Object[] names = columnTypes.keySet().toArray();
        DBAppException exception = checkTypes(tableName, clusteringKey, columnTypes, minValues, maxValues);
        if (exception != null)
            throw exception;
        for (int i = 0; i < names.length; i++) {
            String name = names[i].toString();
            if (clusteringKey.equals(name))
                bw.write(tableName + "," + name + "," + columnTypes.get(name) + ",True,null,null," + minValues.get(name) + "," + maxValues.get(name) + '\n');
            else
                bw.write(tableName + "," + name + "," + columnTypes.get(name) + ",False,null,null," + minValues.get(name) + "," + maxValues.get(name) + '\n');
        }
        bw.close();
    }


    public boolean checkNoPages(Hashtable<String, Object> record) throws IOException {
        if (pages.size() == 0) {
            Page page = new Page(record.get(ClusteringKey), record.get(ClusteringKey), ClusteringKey);
            page.insert(record);
            writeObject(page, "src/Pages/" + tableName + " " + idPage + ".ser");
            pages.add("src/Pages/" + tableName + " " + idPage + ".ser");
            idPage++;
            return true;
        }
        return false;
    }

    public void insert(Hashtable<String, Object> record) throws IOException, ClassNotFoundException {
        //TODO check  validity
        if (checkNoPages(record))
            return;
        int ans = getIndexPageForRecord(record);
        insert(record, ans);
        writeObject(this, "src/Tables/" + tableName + ".ser");
    }

    public int getIndexPageForRecord(Hashtable<String, Object> record) throws IOException, ClassNotFoundException {
        int low = 0;
        int high = pages.size() - 1;
        int mid;
        int ans = 0;
        while (low <= high) {
            mid = (low + high) / 2;
            Page prevPage = null;
            Page nextPage = null;
            if (mid != pages.size() - 1)
                nextPage = getPageWithIndex(mid + 1);
            if (mid != 0)
                prevPage = getPageWithIndex(mid - 1);
            if (nextPage == null && prevPage == null) {
                ans = mid;
                break;
            }
            if (nextPage == null) {
                Object o1 = record.get(ClusteringKey);
                Object o2 = prevPage.records.get(record.size() - 1).get(ClusteringKey);
                if (CompareTwoObject(o1, o2) > 0) {
                    ans = mid;
                    high = mid - 1;
                } else
                    low = mid + 1;
            } else if (prevPage == null) {
                Object o1 = record.get(ClusteringKey);
                Object o2 = nextPage.records.get(0).get(ClusteringKey);
                if (CompareTwoObject(o1, o2) < 0) {
                    ans = mid;
                    high = mid - 1;
                } else
                    low = mid + 1;

            } else {
                Object prev = prevPage.records.get(record.size() - 1);
                Object next = nextPage.records.get(0);
                Object wantToInserted = record.get(ClusteringKey);
                if (CompareTwoObject(prev, wantToInserted) > 0)
                    high = mid - 1;
                else if (CompareTwoObject(wantToInserted, next) > 0)
                    low = mid + 1;
                else {
                    ans = mid;
                    high = mid - 1;
                }
            }
        }
        return ans;
    }

    public Page getPageWithIndex(int index) throws IOException, ClassNotFoundException {
        return (Page) readObject( pages.get(index) );
    }

    public void insert(Hashtable<String, Object> record, int indexForPage) throws IOException, ClassNotFoundException {
        if (indexForPage == pages.size()) {
            Page page = new Page(record.get(ClusteringKey), record.get(ClusteringKey), ClusteringKey);
            writeObject(page, "src/Pages/" + tableName + " " + idPage + ".ser");
            pages.add("src/Pages/" + tableName + " " + idPage + ".ser");
            idPage++;
        }
        String address = pages.get(indexForPage);
        Page page = (Page) readObject( address );
        page.insert(record);
        record = (page.records.size() == page.maxSize + 1) ? page.records.remove(page.records.size() - 1) : null;
        writeObject(page, address );
        if (record != null)
            insert(record, indexForPage + 1);
    }

    public static Object readObject(String address) throws IOException, ClassNotFoundException {
        Object object = null;
        FileInputStream fileIn = new FileInputStream(address);
        ObjectInputStream in = new ObjectInputStream(fileIn);
        object = in.readObject();
        in.close();
        fileIn.close();
        return object;
    }

    public static Object writeObject(Object object, String address) throws IOException {
        File file = new File(address);
        file.createNewFile();

        FileOutputStream fileOut = new FileOutputStream(address);
        ObjectOutputStream out = new ObjectOutputStream(fileOut);
        out.writeObject(object);
        out.close();
        fileOut.close();
        return object;
    }

    public static void removeObject(String address) throws IOException {
        File file = new File(address);
        file.delete();
    }

    public static int CompareTwoObject(Object o1, Object o2) {
        if (o1 instanceof Integer) {
            return ((Integer) o1).compareTo((Integer) o2);
        }
        if (o1 instanceof String) {
            return ((String) o1).compareTo((String) o2);
        }
        if (o1 instanceof Date) {
            return ((Date) o1).compareTo((Date) o2);
        }
        return ((Double) o1).compareTo((Double) o2);
    }

    public DBAppException checkTypes(String tableName, String clusteringKey, Hashtable<String, String> columnTypes, Hashtable<String, String> minValues, Hashtable<String, String> maxValues) throws Exception {
        Object[] names = columnTypes.keySet().toArray();
        try {
            for (int i = 0; i < names.length; i++) {
                String name = names[i].toString();
                switch (columnTypes.get(name)) {
                    case "java.lang.Integer":
                        new Integer(minValues.get(name).toString());
                        new Integer(maxValues.get(name).toString());
                        break;
                    case "java.lang.double":
                        new Double(minValues.get(name).toString());
                        new Double(maxValues.get(name).toString());
                        break;
                    case "java.lang.String":
                        new String(minValues.get(name).toString());
                        new String(maxValues.get(name).toString());

                        break;
                    case "java.util.Date":
                        new Date(minValues.get(name).toString());
                        new Date(maxValues.get(name).toString());
                        break;
                    default:
                        throw new DBAppException("Invalid column type");
                }
            }

        } catch (DBAppException db) {
            return db;
        } catch (Exception e) {
            return new DBAppException("Invalid column type for Min or Max values");
        }
        return null;
    }

    @Override
    public String toString() {
        String out = "";
        for (int i = 0; i < pages.size(); i++) {
            try {
                out += getPageWithIndex(i).toString();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }
            out += "\n\n\n";
        }
        return out;
    }


    public void delete(Hashtable<String, Object> record) throws IOException, ClassNotFoundException {
        int index = getIndexPageForRecord(record);
        System.out.println(pages.get(index));
        Page page = (Page) readObject(pages.get(index));
        page.delete(record);
        if (page.records.size() == 0) {
            removeObject(pages.get(index));
            pages.remove(index);
        } else
            writeObject(page, pages.get(index));
        writeObject(this, "src/Tables/" + tableName+".ser");
    }
}


