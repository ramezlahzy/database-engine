package Classes;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

public class SQLparser extends SQLiteParserBaseListener {
    private DBApp dbApp;
    public SQLparser(String sql ,DBApp dbApp){
        this.dbApp=dbApp;
        SQLiteLexer sqLiteLexer=new SQLiteLexer(CharStreams.fromString(sql));
        CommonTokenStream tokens=new CommonTokenStream(sqLiteLexer);
        SQLiteParser parser=new SQLiteParser(tokens);
        ParseTree tree=parser.sql_stmt();
        ParseTreeWalker walker = new ParseTreeWalker();
        walker.walk(this, tree);
    }
    public SQLparser(String sql){
        SQLiteLexer sqLiteLexer=new SQLiteLexer(CharStreams.fromString(sql));
        CommonTokenStream tokens=new CommonTokenStream(sqLiteLexer);
        SQLiteParser parser=new SQLiteParser(tokens);
        ParseTree tree=parser.sql_stmt();
        ParseTreeWalker walker = new ParseTreeWalker();
        walker.walk(this, tree);
    }
    public  SQLparser(){

    }
}
