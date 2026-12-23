# Database Engine

A small relational database engine written from scratch in Java, with no database library. Tables are stored in pages on disk, and an Octree can index any three columns of a table.

Built with one teammate for the Databases II course at the German University in Cairo (2023).

## What it does

| Feature | How it works |
|---|---|
| Storage | Each table is split into pages of 5 rows. A page is one serialized file, read only when it is needed. |
| Ordering | Rows are kept sorted by the clustering key. An insert into a full page moves its last row to the next page. |
| Lookup by key | Binary search over the pages, then binary search inside the page. |
| Data checks | Column types and minimum/maximum values are kept in a CSV file and checked on every insert, update and delete. |
| Index | A three-dimensional Octree. A node splits into 8 children when it is full, and merges them again when they empty. |
| Queries | Conditions with `=`, `!=`, `>`, `>=`, `<`, `<=`, joined by `AND`, `OR` and `XOR`. |

When three conditions joined by `AND` match an indexed set of columns, the engine reads only the pages that the index returns. Other queries scan the table.

Supported column types: `Integer`, `Double`, `String` and `Date`.

## Run the demo

You need Java 8 or later.

```bash
git clone https://github.com/ramezlahzy/DataBaseEnginMaven.git
cd DataBaseEnginMaven
mkdir out
javac -d out $(find src -name "*.java")
java -cp out Demo
```

The demo creates a table, adds 7 rows, builds an index and runs one query before and after an update and a delete:

```
id > 2 AND name >= c AND age < 23 (uses the index)
  {id=3, age=20, name=carl}
  {id=4, age=21, name=dina}
  {id=5, age=22, name=emil}
update id 4 to age 30, delete id 5, then the same query
  {id=3, age=20, name=carl}
```

## Use it from code

```java
DBApp db = new DBApp();
db.createIndex("Student", new String[]{"id", "name", "age"});

SQLTerm[] terms = {
    new SQLTerm("Student", "id", ">", 2),
    new SQLTerm("Student", "name", ">=", "c"),
    new SQLTerm("Student", "age", "<", 23)
};
Iterator rows = db.selectFromTable(terms, new String[]{"AND", "AND"});
```

## Code map

| File | Role |
|---|---|
| `Classes/DBApp.java` | Public API: create, insert, update, delete, select |
| `Classes/Table.java` | Page lookup, row shifting, query evaluation |
| `Classes/Page.java` | Rows of one page and the search inside it |
| `Classes/Index.java` | Links a table to its Octree |
| `Octree/OctreeNode.java` | Insert, split, merge, exact search and range search |
| `resources/TablesMetaData/DBApp.config` | Rows per page and points per Octree node |

## Limits

- Queries are built from `SQLTerm` objects. SQL text is not parsed.
- Conditions are evaluated from left to right, with no operator precedence.
- Rows in an indexed table need a value in all three indexed columns.
- No transactions and no concurrent access.
