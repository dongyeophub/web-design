package webs.user;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import webs.base.ErrorCode;
import webs.base.WebStorageUser;
import webs.base.util.QueryManager;
import webs.base.util.WebStorageBaseHelper;

/**
 * 로그인한 사용자가 자신의 계정 정보를 갱신하거나, 관리자가 다른 사용자의 계정 정보를 변경하기 위한 기능을 제공한다.
 */
@WebServlet("/secure/accountUpdate.go")
public class AccountUpdate extends HttpServlet {
    private static final long serialVersionUID = 1L;
       
    public AccountUpdate() {
        super();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
      String email = request.getParameter("email");
      String fullname = request.getParameter("fullname");
      String birthdate = request.getParameter("birthdate");
      String password = request.getParameter("password");
      String password2 = request.getParameter("password2");
     
      if ("".equals(password))
         password = null;
     
      if ("".equals(password2))
         password2 = null;
     
      String loggedInEmail = null;
      WebStorageUser user = (WebStorageUser) request.getSession().getAttribute("wsLoginUser");
      if (user != null)
          loggedInEmail = user.getEmailID();
     
      if ( (loggedInEmail == null) ||
           (!"admin@webstorage.com".equals(loggedInEmail) && !loggedInEmail.equals(email)) ) {
         String errorCode = ErrorCode.UserUpdate_InvalidAccess.getTagCode();
         System.out.println("AccountUpdate.doPost => errorCode: " + errorCode);

         Cookie toClient = new Cookie("wsMessageCode", errorCode);
         toClient.setPath("/");
         response.addCookie(toClient);

         response.sendError(400);
         return;
      }

      int errorCode = ErrorCode.UserUpdate_NoError.getCode();
     
      if (!WebStorageBaseHelper.isValidEmail(email))
         errorCode += ErrorCode.UserUpdate_EmailInvalid.getCode();

      if (fullname == null || fullname.trim().length() == 0)
         errorCode += ErrorCode.UserUpdate_FullNameInvalid.getCode();
     
      if (!WebStorageBaseHelper.isValidBirthDate(birthdate))
         errorCode += ErrorCode.UserUpdate_BirthDateInvalid.getCode();
     
      if ( (password != null && !WebStorageBaseHelper.isValidPassword(password)) ||
           (password2 != null && !WebStorageBaseHelper.isValidPassword(password2)) )
         errorCode += ErrorCode.UserUpdate_PasswordInvalid.getCode();
     
      if (password != null && !password.equals(password2))
         errorCode += ErrorCode.UserUpdate_PasswordNotMatch.getCode();
     
      if (user == null || !user.isLoggedIn())
         errorCode += ErrorCode.UserUpdate_AccessViolation.getCode();
     
      if (errorCode == ErrorCode.UserUpdate_NoError.getCode()) {
         if (fullname != null)
            user.setFullName(fullname);
         
         if (birthdate != null)
            user.setBirthDate(LocalDate.parse(birthdate));
         
         if (password != null)
            user.updatePassword(password, loggedInEmail);
                 
         // 기존 AppInitializer.syncAccountData(); 삭제 후 DB 업데이트 로직 추가
         try (Connection dbConn = QueryManager.getConnection();
              PreparedStatement selectStmt = dbConn.prepareStatement("SELECT status, password FROM ws_user WHERE id = ?");
              PreparedStatement pStmt = dbConn.prepareStatement(QueryManager.getQuery("UPDATE_USER_ACCOUNT"))) {
             
             // 1. 기존의 status와 password 해시값을 알아내기 위해 DB 먼저 조회
             selectStmt.setInt(1, user.getId());
             String currentStatus = "R";
             String currentPasswordHash = "";
             try (ResultSet rs = selectStmt.executeQuery()) {
                 if (rs.next()) {
                     currentStatus = rs.getString("status");
                     currentPasswordHash = rs.getString("password");
                 }
             }
             
             // 2. 사용자가 비밀번호를 입력(변경)했다면 새로운 해시값으로 덮어씌움
             if (password != null) {
                 currentPasswordHash = WebStorageBaseHelper.generatePasswordHash(password + user.getEmailID());
             }
             
             // 3. ws_queries.properties에 정의된 UPDATE_USER_ACCOUNT 쿼리 파라미터 세팅 및 실행
             // 순서: fullname(1), birthdate(2), status(3), password(4), id(5)
             pStmt.setString(1, user.getFullName());
             pStmt.setObject(2, user.getBirthDate());
             pStmt.setString(3, currentStatus);
             pStmt.setString(4, currentPasswordHash);
             pStmt.setInt(5, user.getId());
             
             pStmt.executeUpdate();
             
         } catch (SQLException sqle) {
             sqle.printStackTrace();
             // DB 오류 시 500 에러 처리
             response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
             return;
         }
         
         // 정상 종료 코드(200 OK)를 client에 보내 줌.
         response.setStatus(HttpServletResponse.SC_OK);
      }
      else {
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("UserUpdate", errorCode);
         System.out.println("AccountUpdate.doPost => allErrorCodes: " + allErrorCodes);
         
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setMaxAge(0);
         toClient.setPath("/");        
         response.addCookie(toClient);

         response.sendError(400);
      }
    }
}