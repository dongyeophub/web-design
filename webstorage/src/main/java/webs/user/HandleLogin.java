      package webs.user;

import java.io.IOException;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import webs.base.AppInitializer;
import webs.base.ErrorCode;
import webs.base.UserStatus;
import webs.base.WebStorageUser;
import webs.base.util.QueryManager;
import webs.base.util.WebStorageBaseHelper;

/**
 * 사용자의 로그인 처리를 Session에 로그인한 WebStorageUser를 'wsLoginUser' attribute로 설정하는 방식으로 처리한다.
 *   1. 에러가 발생할 경우에는 'wsMessageCode=ErrorCode1:ErrorCode2:...' 형태의 Cookie를 설정해서,
 *      다시 로그인 시도를 하도록 'login.jsp' 페이지로 redirect하게 된다.
 *      이때, redirect된 사용자가 이메일과 비밀번호 입력했던 내용을 'wsLoginParams=email=이메일:password:비밀번호' 형태의 Cookie를 설정해서
 *      사용자가 이전 입력값을 전부 다시 넣지 않고, 수정해서 입력하도록 해준다.
 *   2. 모든 입력 파라메터의 검증을 통과하고, 정상적인 로그인이 허용된 사용자일 경우, WebStorageUser 객체를 'wsLoginUser' attribute로 설정하고,
 *      로그인이 성공하였음을 알리는 'wsMessageCode' cookie를 설정한 후, 'mainUserMode.jsp' 페이지로 redirect 한다.
 *      
 *   // TODO: 자동 로그인 기능을 담담하기 위한 remember 입력 파라메터의 처리는 당분간 보류하고, 무시하도록 한다.
 */
@WebServlet("/login.go")
public class HandleLogin extends HttpServlet {
   private static final long serialVersionUID = 1L;

   /**
    * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
    */
   protected void doPost(HttpServletRequest request, HttpServletResponse response) 
         throws ServletException, IOException {
      // 발생한 에러를 기록하기 위한 변수: TAG = "UserLogin"
      int errorCode = ErrorCode.UserLogin_NoError.getCode();
      
      // 먼저 전달된 입력 파라메터 값을 읽어 놓음
      String email = request.getParameter("email");
      String password = request.getParameter("password");
      String remember = request.getParameter("remember");   // "yes" 혹은 null 값이 됨

      // check email validity
      if (!WebStorageBaseHelper.isValidEmail(email))
         errorCode += ErrorCode.UserLogin_EmailInvalid.getCode();
      
      // check password validity
      if (!WebStorageBaseHelper.isValidPassword(password))
         errorCode += ErrorCode.UserLogin_PasswordInvalid.getCode();
      
      /**
       * 여기까지 에러가 없이 왔다면, 사용자 계정이 존재하는지 userMap을 통해 확인한다.
       * 
       * 다음과 같은 로그인 정책을 유효한 사용자 이메일에 대해서 적용한다.
       *   1. REGISTERED 및 DISABLED 상태의 계정은 로그인을 처리하지 않는다.
       *   2. NORMAL 계정에 대해서 5번 이상의 실패한 로그인 시도가 있다면, BLOCKED된다.
       *   3. BLOCKED 계정에 대해서는 5분이 경과헤야만 로그인 시도를 처리한다.
       *   4. BLOCKED 계정에 대해 5분이 경과한 뒤에 유효한 로그인이 발생하면, 계정을 NORMAL로 재설정한다.
       */
      WebStorageUser user = null;
      if (errorCode == ErrorCode.UserLogin_NoError.getCode()) {  // 전달된 입력 파라메터가 모두 형식은 유효한 상태임.
         user = AppInitializer.userMap.get(email);
         
         if (user == null)  // 그런 계정이 없음. 하지만 에러 메시지는 모호하게 출력한다.
            errorCode += ErrorCode.UserLogin_LoginFailure.getCode();
         else {  // 해당되는 이메일 계정이 존재함.
            if (user.getUserStatus() == UserStatus.REGISTERED || user.getUserStatus() == UserStatus.DISABLED)
               errorCode += ErrorCode.UserLogin_LoginFailure.getCode();           
            else if (user.getUserStatus() == UserStatus.BLOCKED) {
               if (!user.isBlockedLoginLifted())
                  errorCode += ErrorCode.UserLogin_LoginFailure.getCode();  // 아직 5분이 경과하지 않은 상태면 차단한다.
               else {  // 5분이 경과한 경우면, 비밀번호가 일치하는지 체크해야 함.
                  if (!user.isValidUser(password)) {
                     errorCode += ErrorCode.UserLogin_LoginFailure.getCode();  // 아직 5분이 경과하지 않은 상태면 차단한다.
                     user.increaseFailedLoginTrial();
                  } else {  // 비밀 번호를 맞춘경우임.
                     user.setUserStatus(UserStatus.NORMAL);
                     user.setLoggedIn();
                  }                  
               }
            } else {  // NORMAL 사용자인 경우임.
               if (!user.isValidUser(password)) {  // 비번이 틀렸음. 에러 메시지는 여전히 모호하게 출력한다.
                  errorCode += ErrorCode.UserLogin_LoginFailure.getCode();
                  user.increaseFailedLoginTrial();
                  
                  if (user.getFailedLoginTrialCounter() >= 5)  // 초과 한도를 넘는 경우. NORMAL -> BLOCKED 변경!                     
                     user.setUserStatus(UserStatus.BLOCKED);                 
               }
               else  /// NORMAL 계정 상태에서 비번을 맞춘 경우임.
                  user.setLoggedIn();
            }
         }
      }
      
      // 에러가 발생한 경우라면, 에러메시지와 함께 login.jsp로 되돌려 보낸댜.
      if (errorCode != ErrorCode.UserLogin_NoError.getCode()) {
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("UserLogin", errorCode);
         System.out.println("HandleLogin.doPost => allErrorCodes: " + allErrorCodes);
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setPath("/");         
         response.addCookie(toClient);
         
         // email, password 입력 파라메터의 값도 wsLoginParams cookie에 담아서 login.jsp로 다시 보내준다.
         String encodedValue = URLEncoder.encode("email=" + email + ":password=" + password, "UTF-8");
         toClient = new Cookie("wsLoginParams", encodedValue);
         toClient.setMaxAge(0);   // 웹 브라우저에서 한 번만 사용하도록 cookie의 MaxAge를 설정.
         toClient.setHttpOnly(true);
         toClient.setPath("/");     
         response.addCookie(toClient);
         
         // login.jsp 페이지로 sendRedirect 시키면, 브라우저를 reload 하더라도 현 서블릿이 반복실행되지는 않는다.
         response.sendRedirect(request.getContextPath() + "/login.jsp");
      }
      else {  // 정상 로그인이 된 경우임.
         // 정상적인 사용자 임이 확인됨. 'wsLoginUser' attribute를 Session에 설정한다.
    	  Connection con = null;
    	  PreparedStatement pst = null;
    	  
    	  try {
    		  con = QueryManager.getConnection();
    		  
    		  String sql = QueryManager.getQuery("USER_LOGIN");
    		  pst = con.prepareStatement(sql);
    		  pst.setInt(1, user.getId());
    		  
    		  int rows = pst.executeUpdate();
    		  System.out.println("업데이트 완료 (rows: "+ rows + ")");
    		  
    	  } catch (SQLException e) {
    		  System.err.println("업데이트 오류 발생");
    		  e.printStackTrace();
    	  } finally {
    		  if (pst != null) {try {pst.close(); 
    		  }
    		  catch (SQLException e) {} }
    		  
    		  if (con != null) {try {con.close(); 
    		  }
    		  catch (SQLException e) {} }
    		  }
    	  }
    
    	  HttpSession session = request.getSession();
         session.setAttribute("wsLoginUser", user);
         
         System.out.println("HandleLogin.doPost => Session(" + user.getFullName() + ") added for " + email);
         
         // ToDo: remember 파라메터가 "yes"라면, 자동로그인 관련한 작업을 해줘야      
         // 모든 로그인한 사용자를 'mainUserMode.jsp' 페이지로 sendRedirect() 시켜준다.
         response.sendRedirect(request.getContextPath() + "/secure/mainUserMode.jsp");
      }
   }
   

