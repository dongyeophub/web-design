package webs.user;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import webs.base.ErrorCode;
import webs.base.WebStorageUser;
import webs.base.util.WebStorageBaseHelper;

/**
 * 사용자의 로그아웃 처리를 Session에서 'wsLoginUser' attribute를 삭제하는 방식으로 처리한다.
 *   1. 에러가 발생할 경우에는 'login.jsp' 페이지로 redirect할 때, 'wsMessageCode=ErrorCode1:ErrorCode2:...' 형태의 Cookie를 설정해서,
 *      에러 메시지가 wsMessage 영역에 보이게 한다. 이때에도 'wsLoginUser' attribute를 Session에서 삭제한다.
 *   2. 로그인 한 유효한 사용자 인지 확인하여, 제대로 된 로그아웃 작업이라면 Session에서 'wsLoginUser' attribute를 삭제하고,
 *      WebStorageUser.setLogout()을 호출하여, 계정 상태를 로그아웃으로 변경한 후, 'login.jsp' 페이지로 redirect 한다.
 */
@WebServlet("/secure/logout.go")
public class HandleLogout extends HttpServlet {
   private static final long serialVersionUID = 1L;

   /**
    * @see HttpServlet#HttpServlet()
    */
   public HandleLogout() {
      super();
      // TODO Auto-generated constructor stub
   }

   /**
    * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
    */
   protected void doPost(HttpServletRequest request, HttpServletResponse response)
         throws ServletException, IOException {
      // 먼저 전달된 입력 파라메터 값을 읽어 놓음
      String email = request.getParameter("email");   // hidden 속성으로 서버로 전달되어야 함!

      // 실제 로그인한 사용자의 이메일 계정을 현재 Session으로부터 'wsLoginUser' attribute를 통해 얻는다.
      String loggedInEmail = null;
      HttpSession session = request.getSession();
      WebStorageUser user = (WebStorageUser) session.getAttribute("wsLoginUser");
      if (user != null)
    	  loggedInEmail = user.getEmailID();    
      
      // 발생한 에러를 기록하기 위한 변수: TAG = "UserLogout"
      int errorCode = ErrorCode.UserUpdate_NoError.getCode();
      
      // check email validity
      if (email == null || !WebStorageBaseHelper.isValidEmail(email))
         errorCode += ErrorCode.UserLogout_EmailInvalid.getCode();
      
      // 전달된 email 파라메터와 loggedInEmail은 동일해야만 한다. 로그인한 WebStorageUser 객체를 userMap에서 찾는다.
      if (loggedInEmail == null || !loggedInEmail.equals(email))
         errorCode += ErrorCode.UserLogout_InvalidAccess.getCode();
      
      // 요청받은 사용자 계정이 발견되지 않는 경우... 이럴 수가...
      if (user == null || !user.isLoggedIn())
         errorCode += ErrorCode.UserLogout_SessionNotFound.getCode();
      
      // 에러가 발생했다면, wmMessageCode cookie를 사용해서 에러 메시지를 설정해 준다.
      if (errorCode > ErrorCode.UserLogout_NoError.getCode()) {
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("UserLogout", errorCode);
         System.out.println("HandleLogout.doPost => allErrorCodes: " + allErrorCodes);
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setMaxAge(0);
         toClient.setPath("/");         
         response.addCookie(toClient);
      }
      else {   // 에러없이 여기까지 왔다면, 정상적으로 로그아웃 처리를 한다.
         user.setLoggedOut();
         session.removeAttribute("wsLoginUser");
         session.invalidate();
      }
      
      // TODO: 재검토 필요. (성공하든 실패하든 login.jsp 페이지로 보낸다.)
      response.sendRedirect(request.getContextPath() + "/login.jsp");
   }

}
