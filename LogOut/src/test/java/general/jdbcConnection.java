package general;
 
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
 
public class jdbcConnection {
    public static void main(String[] args) {
        System.out.println("\n\n***** MySQL JDBC Connection Testing *****");
        Connection conn = null;
 
        try {
            // 1. Load driver (optional in JDBC 4+ but safe for compatibility)
            Class.forName("com.mysql.cj.jdbc.Driver");
 
            // 2. Database credentials
            String userName = "root";
            String password = "root";
            String url = "jdbc:mysql://127.0.0.1:3306/sakila";
 
            // 3. Establish connection
            conn = DriverManager.getConnection(url, userName, password);
            System.out.println("\nDatabase Connection Established...");
 
            // 4. Run a query with PreparedStatement
            String sql = "SELECT country_id, country FROM country WHERE country = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
//            Scanner scanner = new Scanner(System.in);
//            scanner.next(); // wait for user input to proceed	
            pstmt.setString(1, "India");   // safe way instead of string concatenation
 
            ResultSet rs = pstmt.executeQuery();
 
            // 5. Process result
            while (rs.next()) {
                System.out.println(rs.getInt("country_id") + " " + rs.getString("country"));
            }
 
        } catch (Exception ex) {
            System.err.println("❌ Cannot connect to database server");
            ex.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    System.out.println("\n***** Let terminate the Connection *****");
                    conn.close();
                    System.out.println("Database connection terminated...");
                } catch (SQLException ex) {
                    System.out.println("❌ Error in connection termination!");
                    ex.printStackTrace();
                }
            }
        }
    }
}
 
 