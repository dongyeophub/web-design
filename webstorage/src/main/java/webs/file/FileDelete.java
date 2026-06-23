package webs.file;

import java.io.File;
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
import webs.base.util.WebStorageBaseHelper;

/**
 * 사용자의 업로드 폴더에서 파일들을 삭제한다.
 * 두 개의 입력 파라메터 email과 files를 기초로 해당되는 사용자의 업로드 폴더에서 files에 해당하는 파일들을 삭제한다.
 * 이때 files 입력 파라메터의 값은 "file1:file2:..."와 같이 파일명이 콜론(:)으로 이어진 형태이므로, 각각을 잘라서 반복적으로 삭제해야 한다.
 * 
 * 처리중 에러가 발생하는 경우에는, 'wsMessageCode'라는 Cookie에 에러 메시지를 설정한 후, 400번 에러를 돌려준다.
 * 정상적인 경우라면 "WEB-INF/webstorage/(이메일)/" 폴더에서 지정된 파일들을 삭제하게 된다.
 */
@WebServlet("/secure/fileDelete.go")
public class FileDelete extends HttpServlet {
   private static final long serialVersionUID = 1L;

   /**
    * @see HttpServlet#HttpServlet()
    */
   public FileDelete() {
      super();
      // TODO Auto-generated constructor stub
   }

   /**
    * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
    */
   protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
      // 먼저 전달된 입력 파라메터 값을 읽어 놓음
      String email = request.getParameter("email");
      String filesParam = request.getParameter("files");
      
      // 실제 로그인한 사용자의 이메일 계정을 현재 Session으로부터 'wsLoginUser' attribute를 통해 얻는다.
      String loggedInEmail = null;
      WebStorageUser user = (WebStorageUser) request.getSession().getAttribute("wsLoginUser");
      if (user != null)
    	  loggedInEmail = user.getEmailID();      
      
      /*
       * 유효한 로그인 사용자가 없음 => 400번대(Bad Request)의 에러 코드를 보내준다.
       *    1. 로그인한 사용자가 없는 경우.
       *    2. loggedInEmail 계정이 관리자 계정이 아닌 일반 사용자 계정인데, email 파라메터와 일치하지 않는 경우.
       */
      if ( (loggedInEmail == null) ||
            (!"admin@webstorage.com".equals(loggedInEmail) && !loggedInEmail.equals(email)) ) {
         String errorCode = ErrorCode.FileDelete_InvalidAccess.getTagCode();
         System.out.println("FileDelete.doPost => errorCode: " + errorCode);

         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", errorCode);
         toClient.setPath("/");
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }
      
      // 발생한 에러를 기록하기 위한 변수: TAG = "FileDelete"
      int errorCode = ErrorCode.FileDelete_NoError.getCode();
      
      // 'filesParam' 입력 파라메터로부터 ':'로 연결된 파일들의 목록을 분리해 낸다.
      String[] files = null;
      if (filesParam == null || filesParam.trim().length() == 0)
         errorCode += ErrorCode.FileDelete_InvalidFileNames.getCode();
      else 
         files = filesParam.split(":");
      
      // check email validity
      if (!WebStorageBaseHelper.isValidEmail(email))
         errorCode += ErrorCode.FileDelete_EmailInvalid.getCode();
      
      // check user existence and login status
      if (user == null || !user.isLoggedIn())
         errorCode += ErrorCode.FileDelete_AccessViolation.getCode();
      
      // 에러가 발생했다면, 에러 메시지를 wsMessageCode cookie에 설정하고, 에러를 전송해 준다.
      if (errorCode > ErrorCode.FileDelete_NoError.getCode()) { 
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("FileDelete", errorCode);
         System.out.println("FileDelete.doPost => allErrorCodes: " + allErrorCodes);
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setMaxAge(0);
         toClient.setPath("/");         
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }
      
      // 여기까지 에러가 없이 왔다면, 파일 목록 속의 파일을 반복적으로 삭제한다.
      File userFolder = new File(AppInitializer.storageRoot, "(" + email + ")"); 
      if (userFolder.exists() && userFolder.isDirectory()) {
         for (String s : files) {
            File toDelete = new File(userFolder, s);
            if (toDelete.delete())
               System.out.println("deleteUserFiles.jsp => file deleted: " + toDelete.getAbsolutePath());
            else
               System.out.println("deleteUserFiles.jsp => file deletion failed: " + toDelete.getAbsolutePath());
         }
      }
   }

}
