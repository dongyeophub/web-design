package webs.user;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import webs.base.AppInitializer;
import webs.base.ErrorCode;
import webs.base.WebStorageUser;

/**
 * 로그인한 관리자가 'mainAdminMode.jsp' 페이지에서 left-panel의 체크 박스를 선택하여 '계정 삭제' 버튼을 클릭할 때,
 * 해당 사용자의 1) 업로드 파일을 삭제하고, 2) 업로드 폴더를 삭제한 후, 3) 사용자 계정을 삭제하는 작업을 수행하여, 회원 탈퇴를 처리하게 된다.
 *   1. 'wsLoginUser' attribute를 Session에서 확인한 후, 로그인한 사용자가 없거나 관리자 계정이 아니라면, 
 *      'wsMessageCode' cookie에 관련 에러 메시지를 설정한 후, 400번 에러 코드를 반환한다.
 *   2. 서블릿에 대한 접근이 정상적이라면, WebStorageServlet.removeUsers() 메소드를 호출하여, 체크 박스가 선택된 모든 계정의 삭제를 처리한다.
 *      이때 removeUsers() 메소드는 삭제 대상 계정이 로그인 상태이거나, 관리자 혹은 손님 계정과 같은 시스템 계정일 경우에는
 *      삭제 시도를 하지 않고, 다음 계정의 삭제로 진행할 것이다.
 */
@WebServlet("/secure/deleteUsers.go")
public class DeleteUsers extends HttpServlet {
   private static final long serialVersionUID = 1L;

   /**
    * @see HttpServlet#HttpServlet()
    */
   public DeleteUsers() {
      super();
      // TODO Auto-generated constructor stub
   }

   /**
    * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
    *      response)
    */
   protected void doPost(HttpServletRequest request, HttpServletResponse response)
         throws ServletException, IOException {
      // 실제 로그인한 사용자의 이메일 계정을 현재 Session으로부터 'wsLoginUser' attribute를 통해 얻는다.
      String loggedInEmail = null;
      WebStorageUser user = (WebStorageUser) request.getSession().getAttribute("wsLoginUser");
      if (user != null)
    	  loggedInEmail = user.getEmailID();
      
      /*
       * 유효한 로그인 사용자가 없음 => 400번대(Bad Request)의 에러 코드를 보내준다.
       *    1. 로그인한 사용자가 없는 경우.
       *    2. loggedInEmail 계정이 관리자 계정이 아닌 경우.
       */
      if ( (loggedInEmail == null) || !"admin@webstorage.com".equals(loggedInEmail) ) {
         String errorCode = ErrorCode.UserDelete_InvalidAccess.getTagCode();
         System.out.println("DeleteUsers.doPost => errorCode: " + errorCode);

         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", errorCode);
         toClient.setPath("/");
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, mainAdminMode.jsp 페이지의 warningBox 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }

      /***
       * 전달된 입력 파라메터 값을 읽어서 삭제한다.
       * 선택된 사용자 계정 중에서 실제로 로그인 상태가 아닌 계정만 삭제되므로, 전체 계정이 삭제된다고 보장할 수 었음.
       */
      String emailsParam = request.getParameter("emails");  
      AppInitializer.removeUsers(emailsParam.split(":"));
   }
   
}
