import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens JDBC connections with DriverManager. Every DAO method opens (and closes) its own. */
final class Database {
    private static String url;
    private static String user;
    private static String password;
    private static int connectionsOpened = 0;

    private Database() { }

    static void configure(String url, String user, String password) {
        Database.url = url;
        Database.user = user;
        Database.password = password;
    }

    static synchronized Connection connect() throws SQLException {
        connectionsOpened++;
        return DriverManager.getConnection(url, user, password);
    }

    static synchronized int getConnectionsOpened() {
        return connectionsOpened;
    }

    /** MySQL error 1062 = duplicate value in a UNIQUE column. */
    static boolean isDuplicateKey(SQLException error) {
        return error.getErrorCode() == 1062;
    }

    /** MySQL error 1451 = row is still referenced by another table. */
    static boolean isStillReferenced(SQLException error) {
        return error.getErrorCode() == 1451;
    }
}
