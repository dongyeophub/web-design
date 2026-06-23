package webs.base;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import webs.base.util.QueryManager;
import webs.base.util.WebStorageBaseHelper;

public class AppInitializer implements ServletContextListener {

   /*
    * web.xml 파일에서 StorageRoot, Database 설정 등을 초기화 파라메터로 읽어서 업로드 폴더와 userMap을 준비한다.
    *   1. StorageRoot는 모든 사용자들의 업로드 폴더가 위치하는 root의 역할을 한다.
    *   2. 사용자 이메일 주소를 계정 ID로 사용하며, 업로드 폴더는 "(이메일)"처럼 이메일 주소를 괄호로 감싸서 사용한다.
    *   3. 사용자 게정 정보는 dbDriverClass, dbAccess 초기화 파라메터로 지정된 데이터베이스의 'ws_user' table에 저장한다.
    *   4. dbDriverClass는 접속하는 대상 데이터베이스의 JDBC Driver 클래스 이름이다.
    *      예) MariaDB의 경우: "org.mariadb.jdbc.Driver"
    *   5. dbAccess는 대상 데이터베이스의 접속 URL, 사용자 계정, 비밀번호를 세미콜론(;)으로 구분한 문자열이다.
    *      예) "jdbc:mariadb://localhost:3306/webstorage;ws_app;ws_app+"
    *   6. 대상 데이터베이스에 'ws_user' table이 없을 경우에는, 해당 table을 생성하고, 관리자와 손님 계정을 추가해 준다.
    *   7. 'ws_user' table에 있는 모든 사용자 계정을 WebStorageUser 객체로 생성하여, userMap에 추가하여 userMap을 초기화한다.
    *   
    * AppInitializer의 다른 모든 메소드는 'public static' 형식으로 변경하여, 
    * 다른 서블릿이나 JSP에서 addUser(), removeUser(), removeUsers() 등의 메소드를 사용할 수 있도록 한다.
    */
   public static File storageRoot = null;  // web.xml 파일의 StorageRoot 초기화 파라메터가 가리키는 폴더
   public static String dbDriverClass = null;
   public static String[] dbAccess = null;
   
   // 모든 사용자의 계정 정보를 저장하기 위한 ConcurrentHashMap 객체
   public static volatile ConcurrentHashMap<String, WebStorageUser> userMap = null;
   
   @Override
   public void contextInitialized(ServletContextEvent sce) {
      // StorageRoot를 준비하고, 사용자 계정 데이터를 데이터베이스로부터 읽어 와서 userMap 객체를 초기화한다.
      ServletContext context = sce.getServletContext();
      
      storageRoot = new File(context.getRealPath(context.getInitParameter("StorageRoot")));      
      if (!storageRoot.exists() ) {  // StorageRoot 폴더가 없는 경우.
         storageRoot.mkdirs();       // StorageRoot 폴더를 새로 생성해 준다.
         
         File upFolder = new File(storageRoot, "(admin@webstorage.com)");  // 관리자 계정의 업로드 폴더 생성
         upFolder.mkdirs();
         upFolder = new File(storageRoot, "(guest@webstorage.com)");  // 손님 계정의 업로드 폴더 생성
         upFolder.mkdirs();
         
         context.log("AppInitializer.contextInitialized => StorageRoot, Admin, and Guest folder created.");
      }
      
      // database 연결을 준비한다.
      dbDriverClass = context.getInitParameter("dbDriverClass");
      String temp = context.getInitParameter("dbAccess");
      if (dbDriverClass != null && temp != null) {
         dbAccess = temp.split(";");
         QueryManager.Initialize(dbDriverClass, dbAccess);
      }
      
      try ( Connection dbConn = QueryManager.getConnection();
            Statement stmt = dbConn.createStatement();
            PreparedStatement pStmt = dbConn.prepareStatement(QueryManager.getQuery("ADD_SYSTEM_ACCOUNT")) ) {
         context.log("AppInitializer.contextInitialized => check ws_user table");
         
         ResultSet rs = stmt.executeQuery(QueryManager.getQuery("CHECK_WS_USER_TABLE"));
         rs.next();
         if (rs.getInt(1) != 1) {  // 'ws_user' table이 없으면 생성해 주고, admin과 guest 계정을 추가해 주어야 한다.
            context.log("AppInitializer.contextInitialized => create ws_user table");
            stmt.executeUpdate(QueryManager.getQuery("CREATE_WS_USER_TABLE"));
            
            // 관리자 계정(admin@webstorage.com)을 추가한다.
            pStmt.setString(1, "admin@webstorage.com");
            pStmt.setString(2, "System Administrator");
            pStmt.setDate(3, java.sql.Date.valueOf("1995-05-12"));
            pStmt.setObject(4, 'N', java.sql.Types.CHAR);
            pStmt.setString(5,  WebStorageBaseHelper.generatePasswordHash("Security1st!" + "admin@webstorage.com"));
            pStmt.execute();
            
            // 손님 계정(guest@webstorage.com)을 추가한다.
            pStmt.setString(1, "guest@webstorage.com");
            pStmt.setString(2, "Guest User");
            // pStmt.setDate(3, java.sql.Date.valueOf("1995-05-12"));  // 변경되지 않았으므로 생략이 가능함.
            pStmt.setObject(4, 'D', java.sql.Types.CHAR);
            pStmt.setString(5,  WebStorageBaseHelper.generatePasswordHash("Security2nd!" + "guest@webstorage.com"));
            pStmt.execute();         
            
            context.log("AppInitializer.contextInitialized => 'ws_table' initialized.");
         }
         
         // userMap 객체를 'ws_user' table에서 읽어들인 사용자 정보로 초기화해 둔다.
         rs = stmt.executeQuery(QueryManager.getQuery("LOAD_ALL_USER"));
         userMap = new ConcurrentHashMap<String, WebStorageUser>();
         while(rs.next()) {
            // SELECT id, email, password, fullname, birthdate, status, registerdatetime, lastloggedin FROM ws_user;
            int id = rs.getInt(1);
            String email = rs.getString(2);
            String hash = rs.getString(3);
            String name = rs.getString(4);
            LocalDate dob = rs.getObject(5, LocalDate.class);
            UserStatus stat = UserStatus.fromStatusCode(rs.getString(6));
            OffsetDateTime regDT = rs.getObject(7, OffsetDateTime.class);
            OffsetDateTime loginDT = rs.getObject(8, OffsetDateTime.class);
            
            userMap.put(email, new WebStorageUser(id, email, name, dob, stat, regDT, hash, loginDT));
            context.log("AppInitializer.contextInitialized => user(" + email + ") loaded.");
         }
      } catch (SQLException sqle) {
         sqle.printStackTrace();
      }

      // userMap을 ServletContext에 Attribute로 추가해서, JSP 페이지에서 쉽게 사용할 수 있도록 준비해 줌.
      context.setAttribute("userMap", userMap); 
   }

   @Override
   public void contextDestroyed(ServletContextEvent sce) {     
      storageRoot = null;
      sce.getServletContext().log("AppInitializer.contextDestroyed => Server Shutdown.");
   }

   /**
    * 인자로 전달된 WebStorageUser 객체를 'ws_user' table에 저장한다.
    * 사용자의 상태가 Blocked이더라도 Normal 상태로 저장해서, 다음번 서버의 재시작시에 Normal 상태로 로그인이 허용되도록 한다.
    * 
    * @return   저장하는 과정에서 에러 발생시 0보다 큰 값을, 에러가 발생하지 않았으면 0을 반환함
    */
   
   /**
    * 전달된 정보로 새로은 WebStorageUser 객체를 생성하여 userMap에 추가한 후, 'ws_user' table에 저장한다.
    * 
    * @param email      새로운 사용자의 이메일
    * @param name       새로운 사용자의 성염
    * @param dob        새로운 사용자의 생년월일
    * @param password   새로운 사용자의 비밀번호
    * @return           계정 파일에 기록하는 중에 에러가 발생하면 0보다 큰 값을, 에러가 발생하지 않으면 0을 반환함
    */
   public static int addUser(String email, String name, LocalDate dob, String password) {
      String passwordHash = WebStorageBaseHelper.generatePasswordHash(password + email);
      OffsetDateTime regDT = OffsetDateTime.now();
      WebStorageUser newUser = new WebStorageUser(email, name, dob, UserStatus.REGISTERED, regDT, passwordHash);
      WebStorageUser oldUser = userMap.putIfAbsent(email, newUser);
      if (oldUser != null) {  // 같은 email을 key 값으로 가지는 사용자가 이미 시스템에 있는 경우임 
         return 1;
      } else {  // 전달된 email을 key 값으로 가지는 새로운 사용자를 성공적으로 생성하였음
         try ( Connection dbConn = QueryManager.getConnection();
               PreparedStatement pStmt = dbConn.prepareStatement(QueryManager.getQuery("ADD_USER_ACCOUNT"), Statement.RETURN_GENERATED_KEYS)) {         
            pStmt.setString(1, email);
            pStmt.setString(2, name);
            pStmt.setObject(3, dob);
            pStmt.setObject(4, regDT);
            pStmt.setString(5, passwordHash);
            int rows = pStmt.executeUpdate();
            if (rows > 0) {  // 제대로 사용자가 'ws_user' table에 삽입된 경우임.
               try (ResultSet genKey = pStmt.getGeneratedKeys()) {
                  if (genKey.next()) {
                     newUser.setId(genKey.getInt(1));  
                     System.out.println("AppInitializer.addUser => " + email + ", generated id = " + newUser.getId());
                  }
               } catch (Exception e) {
                  e.printStackTrace();
               }
            }            
         } catch (SQLException sqle) {
            sqle.printStackTrace();
         }
         
         return 0;
      }
   }

   /**
    * 전달된 email의 사용자 계정을 userMap에서 제거하고, 'ws_user' table에서 삭제한다.
    * 
    * @param email  삭제하고자 하는 email
    * @return       에러가 발생하면 0보다 큰 값을, 에러가 발생하지 않으면 0을 반환함
    */
   public static int removeUser(String email) {
      WebStorageUser oldUser = userMap.remove(email);
      if (oldUser != null) {
         try ( Connection dbConn = QueryManager.getConnection();
               PreparedStatement pStmt = dbConn.prepareStatement(QueryManager.getQuery("REMOVE_USER_ACCOUNT"))) {         
            pStmt.setString(1, email);
            pStmt.executeUpdate();         
         } catch (SQLException sqle) {
            sqle.printStackTrace();
         }
         System.out.println("AppInitializer.removeUser => " + email + " removed.");
         return 0;
      } else {
         return 1;
      }
   }
   
   /**
    * 전달된 문자열 배열 속의 이메일 계정에 대해, 만약 로그인 상태가 아니고, 관리자 계정이나 손님 계정과 같은 시스템 계정이 아니라면,
    *          1) 해당 사용자의 업로드 폴더 내부에 있는 모든 업로드 파일을 삭제한다.
    *          2) 해당 사용자의 업로드 폴더를 삭제한다.
    *          3) 해당 사용자를 userMap에서 제거하여 계정을 삭제한다.
    *          4) 변경된 계정 정보를 사용자 계정 파일에 저장한다.
    *          
    * @param emails 삭제하고자 하는 계정의 이메일들이 들어있는 문자열 배열
    */
   public static void removeUsers(String[] emails) {
      synchronized (userMap) {
         for (String email: emails) {  // 체크되어 전달된 모든 사용자 계정을 하나하나 삭제한다.          
            WebStorageUser toDelete = userMap.get(email);
            
            if (toDelete != null && !toDelete.isLoggedIn() && 
                  !"admin@webstorage.com".equals(email) && !"guest@webstorage.com".equals(email)) {  // 여전히 유효한 로그인하지 않은 사용자인 경우 삭제를 진행함.               
               synchronized (toDelete) {   // 삭제할 사용자 객체에 lock을 잡고 진행함.
                  if (!toDelete.isLoggedIn()) {  // Double-Checked Locking.
                     File accountFolder = new File(storageRoot, "(" + email + ")");
                     File[] userFiles = accountFolder.listFiles();  
                     
                     if (userFiles != null)
                        for (File f: userFiles)  // 사용자의 업로드 폴더 속의 모든 파일을 하나하나 삭제한다.
                           f.delete();
                     
                     userFiles = accountFolder.listFiles();  // 다시 사용자의 업로드 폴더 밑에 있는 파일의 목록을 확인한다.
                     if (userFiles != null && userFiles.length == 0)  // 사용자의 업로드 폴더가 비워졌다면 진행한다.
                        accountFolder.delete();   // 사용자의 업로드 폴더를 삭제한다.
                     
                     // 계정을 삭제한다.
                     AppInitializer.removeUser(email);
                  }
               }
            }  
         }
      }
   }
}
