package webs.user;

import java.io.File;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import webs.base.AppInitializer;
import webs.base.ErrorCode;
import webs.base.WebStorageUser;
import webs.base.util.WebStorageBaseHelper;

/**
 * 관리자 계정(admin@webstorage.com)과 손님 계정(guest@webstorage.com)을 제외한, 로그인 상태의 일반 사용자 계정의 회원탈퇴를 처리한다.
 * 별도의 HTML 출력을 만들지 않고, 성공과 실패를 response.setStatus(HttpServletResponse.SC_OK) 혹은 response.sendError(400) 메소드로 처리한다.
 * 로그인 상태를 나타내는 'wsLoginUser' attribute를 Session으로부터 삭제하고, 
 * 사용자의 업로드 파일 모두를 삭제하고, 업로드 폴더까지 삭제 한 후, WebStorageServlet.removeUser() 메소드를 호출해서, userMap과 계정 파일에서도 삭제처리 한다.
 * 'wsMessageCode' cookie를 설정해서, 성공 여부 혹은 실패한 에러 메시지를 함께 설정해 준다.
 */
@WebServlet("/secure/unregister.go")
public class Unregister extends HttpServlet {
   private static final long serialVersionUID = 1L;

   /**
    * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
    */
   protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {      
      // 먼저 전달된 입력 파라메터 값을 읽어 놓음
      String email = request.getParameter("email");
      String fullname = request.getParameter("fullname");   // 전달은 받았지만 사용하지는 않기로 한다.
      String password = request.getParameter("password");
      String password2 = request.getParameter("password2");

      // 실제 로그인한 사용자의 이메일 계정을 현재 Session으로부터 'wsLoginUser' attribute를 통해 얻는다.
      String loggedInEmail = null;
      HttpSession session = request.getSession();
      WebStorageUser user = (WebStorageUser) session.getAttribute("wsLoginUser");
      if (user != null)
    	  loggedInEmail = user.getEmailID();   
      
      /*
       * 유효한 로그인 사용자가 없음 => 400번대(Bad Request)의 에러 코드를 보내준다.
       *    1. 로그인한 사용자가 없는 경우.
       *    2. 관리자 계정 혹은 손님 계정인 경우.
       *    3. loggedInEmail 계정이 email 파라메터와 일치하지 않는 경우.
       */
      if ( loggedInEmail == null || "admin@webstorage.com".equals(loggedInEmail) || 
            "guest@webstorage.com".equals(loggedInEmail) || !loggedInEmail.equals(email) ) {
         String errorCode = ErrorCode.UserUnregister_InvalidAccess.getTagCode();
         System.out.println("Unregister.doPost => errorCode: " + errorCode);

         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", errorCode);
         toClient.setPath("/");
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, asyncUnregister.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }
      
      // 발생한 에러를 기록하기 위한 변수: TAG = "UserUnregister"
      int errorCode = ErrorCode.UserUnregister_NoError.getCode();
      
      // check email validity
      if (!WebStorageBaseHelper.isValidEmail(email))
         errorCode += ErrorCode.UserUnregister_EmailInvalid.getCode();

      // check (password, password2) validity
      if (!WebStorageBaseHelper.isValidPassword(password) || !WebStorageBaseHelper.isValidPassword(password2))
         errorCode += ErrorCode.UserUnregister_PasswordInvalid.getCode();

      // check password & password2 are equal.
      if (password != null && !password.equals(password2))
         errorCode += ErrorCode.UserUnregister_PasswordNotMatch.getCode();
      
      // check user existence.
      if (user == null || !user.isValidUser(password))
         errorCode += ErrorCode.UserUnregister_AccessViolation.getCode();
      
      // 여기까지 에러가 없이 왔다면, 유효한 사용자 계정이므로 삭제를 진행한다.
      if (errorCode == ErrorCode.UserUnregister_NoError.getCode()) {
         // 1. 사용자의 업로드 폴더에 있는 파일을 모두 삭제한다.
         File upFolder = new File(AppInitializer.storageRoot, "(" + email + ")");
         File[] userFiles = upFolder.listFiles();
         for (File f: userFiles)
            f.delete();
         
         // 2. 사용자의 업로드 폴더마저 삭제한다.
         upFolder.delete();

         // 3. 계속해서, 'wsLoginUser' attribute를 Session에서 제거하도록 요청함.
         session.removeAttribute("wsUserLogin");
         session.invalidate();
         
         // 4. 마지막으로 계정을 삭제한다. (계정 파일도 함께 업데이트 된다.)
         AppInitializer.removeUser(email);
         System.out.println("Unregister.doPost => User(" + fullname + ") unregistered.");
         
         // 정상 종료 코드(200 OK)를 client에 보내 줌.
         response.setStatus(HttpServletResponse.SC_OK);
      }
      else {  // 에러 메시지와 기존의 입력 파라메터를 Cookie에 설정해 준다.
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("UserUnregister", errorCode);
         System.out.println("Unregister.doPost => allErrorCodes: " + allErrorCodes);
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setPath("/");         
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, asyncUnregister.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
      }
   }

}
