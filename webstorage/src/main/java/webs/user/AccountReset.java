package webs.user;

import java.io.IOException;
import java.net.URLDecoder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import webs.base.ErrorCode;
import webs.base.UserStatus;
import webs.base.AppInitializer;
import webs.base.WebStorageUser;
import webs.base.util.WebStorageBaseHelper;

/**
 * 로그인한 관리자가 'mainAdminMode.jsp' 페이지에서 다른 사용자의 계정을 선택하여, 계정 상태와 비밀번호를 재설정할 수 있는 기능을 제공한다.
 * 
 *   1. 만약 현재 로그인한 사용자가 관리자 계정이 아닌 경우, 'wsMessageCode' cookie에 관련 에러 메시지를 설정하고 400번 에러를 반환한다.
 *   2. 전달된 입력 파라메터의 유효성 검증에 실패하거나, 대상인 사용자가 이미 로그인 중이라면 상태 변경을 진행하지 않고 
 *      'wsMessageCode' cookie에 관련 에러 메시지를 설정한 후, 400번 에러를 반환한다.
 *   3. 입력 파라메터의 유효성 검증을 통과하고, 대상 사용자가 로그인 중이 아니라면, 해당 계정 상태의 변경과 비밀 번호 재설정을 처리하고,
 *      성공(200번) 코드를 반환한다.
 */
@WebServlet("/secure/accountReset.go")
public class AccountReset extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AccountReset() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
      // 먼저 전달된 입력 파라메터 값을 읽어 놓음
      String email = request.getParameter("email");   // readonly 속성도 서버로 parameter 전송이 됨!!!
      String userStatus = request.getParameter("userStatus");  // 'R', 'N', 'B', 'D' 중의 하나여야 함.
      String password = request.getParameter("password");
      System.out.println("AccountReset.doPost => userStatus: " + userStatus);
      
      if ("".equals(password))  // javascript의 URLSearchParams를 통해 전달된 경우, 빈 파라메터가 null 대신 ""로 들어옴!!
         password = null;
      
      // 실제 로그인한 사용자의 이메일 계정을 wsLoginOK cookie에서 찾는다.
      HttpSession session = request.getSession();
      WebStorageUser loggedInUser = (WebStorageUser) session.getAttribute("wsLoginUser");
     
      String loggedInEmail = null;
      if (loggedInUser != null) {
    	  loggedInEmail = loggedInUser.getEmailID();
      }
      
      /*
       * 유효한 로그인 사용자가 없음 => 400번대(Bad Request)의 에러 코드를 보내준다.
       *    1. 로그인한 사용자가 없는 경우.
       *    2. loggedInEmail 계정이 관리자 계정이 아닌 일반 사용자 계정인 경우.
       */
      if ( (loggedInEmail == null) || !"admin@webstorage.com".equals(loggedInEmail) ) {
         String errorCode = ErrorCode.UserReset_InvalidAccess.getTagCode();
         System.out.println("AccountReset.doPost => errorCode: " + errorCode);

         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", errorCode);
         toClient.setPath("/");
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, asyncManageUserAccounts.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }

      // 발생한 에러를 기록하기 위한 변수: TAG = "UserReset"
      int errorCode = ErrorCode.UserReset_NoError.getCode();

      // check email validity
      if (!WebStorageBaseHelper.isValidEmail(email))
         errorCode += ErrorCode.UserReset_EmailInvalid.getCode();      

      // check UserStatus validity: Disabled인 경우에는 null이 전달될 수도 있다!!
      if (userStatus != null && !WebStorageBaseHelper.isValidUserStatus(userStatus))
         errorCode += ErrorCode.UserReset_UserStatusInvalid.getCode();    

      // password가 null이 아닌 경우에만 유효성을 체크해야 한다.
      if (password != null && !WebStorageBaseHelper.isValidPassword(password))
         errorCode += ErrorCode.UserReset_PasswordInvalid.getCode();
      
      // check target user's existence and account status.
      WebStorageUser user = AppInitializer.userMap.get(email);
      if (user == null)
         errorCode += ErrorCode.UserReset_AccessViolation.getCode();
      else if (user.isLoggedIn())
         errorCode += ErrorCode.UserReset_UserLoggedIn.getCode();
      
      // 여기까지 에러가 없이 왔다면, 사용자 계정을 재설정함
      if (errorCode == ErrorCode.UserReset_NoError.getCode()) {
         if (userStatus != null) {
            UserStatus newStat = UserStatus.fromStatusCode(userStatus);            
            user.setUserStatus(newStat);  // 'R:N:B:D' 중의 한 값으로 설정.
            if (newStat == UserStatus.BLOCKED)  // 5분후 로그인 시도를 허용하려면, lastFailedLoginTrial 값이 설정되어야 함.
               user.increaseFailedLoginTrial();
            else
               user.resetFailedLoginTrial();
         }
         
         if (password != null)
            user.updatePassword(password, email);
                  
         // 변경된 WebStorageUser 정보를 account file에 저장한다. 이때 계정 파일에는 Blocked -> Normal 상태로 저장된다.
         //AppInitializer.syncAccountData();
         java.sql.Connection conn = null;
         java.sql.PreparedStatement pstmt = null;
         
         try {
         String dbUrl = getServletContext().getInitParameter("dbAccess");
         conn = java.sql.DriverManager.getConnection(dbUrl, "ws_app", "ws_app+");
         String sql = webs.base.util.QueryManager.getQuery("UPDATE_USER_ACCOUNT");
         pstmt = conn.prepareStatement(sql);
         pstmt.setString(1,  user.getUserStatus().getStatusCode());
         pstmt.setString(2, user.getPasswordHash());
         pstmt.setString(3, email);
         
         pstmt.executeUpdate();
         
      } catch (Exception e) {
    	  e.printStackTrace();
      } finally {
    	  if (pstmt !=null) try {pstmt.close();} catch (Exception ignore) {}
    	  if (conn !=null) try {conn.close();} catch (Exception ignore) {}
    	  
         
         // 정상 종료 코드(200 OK)를 client에 보내 줌.
         response.setStatus(HttpServletResponse.SC_OK);
      }}
      else {  // 에러 메시지와 기존의 입력 파라메터를 Cookie에 설정해 준다.
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("UserReset", errorCode);
         System.out.println("AccountReset.doPost => allErrorCodes: " + allErrorCodes);
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setMaxAge(0);
         toClient.setPath("/");         
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, asyncManageUserAccounts.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
      }
	}}
