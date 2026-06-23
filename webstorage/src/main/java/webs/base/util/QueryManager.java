package webs.base.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class QueryManager {
   private static Properties allQueries = new Properties();
   
   private static String dbDriverClass = null; // JDBC Driver class name
   private static String[] dbAccess = null;    // { dburl, userID, password }   

   public static void Initialize(String dbDriver, String[] connectionInfo) {
      dbDriverClass = dbDriver;
      dbAccess = connectionInfo;
      try (InputStream input = QueryManager.class.getResourceAsStream("ws_queries.properties")) {
         if (input == null)
            System.out.println("QueryManager Error! ws_queries.properties not found.");
         else {
            allQueries.load(input);
            System.out.println("QueryManager Initialized!");
         }
         
         Class.forName(dbDriverClass);
      } catch(Exception e) {
         e.printStackTrace();
      }      
   }
   
   public static String getQuery(String key) {
      return allQueries.getProperty(key);
   }

   public static Connection getConnection() {
      Connection conn = null;
      try {
         conn = DriverManager.getConnection(dbAccess[0], dbAccess[1], dbAccess[2]);
      } catch(Exception e) {
         e.printStackTrace();
      }
      
      return conn;
   }
   
   public static void main(String[] args) {
      String createQuery = QueryManager.getQuery("CREATE_WS_USER_TABLE");
      String insertQuery = QueryManager.getQuery("ADD_ADMIN_ACCOUNT");

      System.out.println("꺼내온 CREATE TABLE 쿼리: " + createQuery);
      System.out.println("꺼내온 INSERT SQL 쿼리: " + insertQuery);
   }
}