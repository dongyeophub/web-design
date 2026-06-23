package webs.file;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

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
 * 두 개의 입력 파라메터(email, files)를 받아서, 지정된 email 사용자의 업로드 폴더에서 files로 전달된 파일들을 zip 파일 형태로 다운로드 받는다.
 * 이때, files 입력 파라메터의 값은 "file1:file2:..."와 같이 콜론(:)으로 묶여 있으므로, 적절히 잘라낸 다음, 반복적으로 삭제해야 한다.
 * 처리중 에러가 발생할 경우에는 'wsMessageCode' cookie에 에러 메시지를 설정해 준 후, 400번 에러 코드를 되돌려 준다.
 * 정상적으로 처리가 되는 경우에는 'wsFileDownloadFinished' cookie를 설정해서 다운로드가 성공적임을 알려준다.
 */
@WebServlet("/secure/download.go")
public class FileDownload extends HttpServlet {
   private static final long serialVersionUID = 1L;
   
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
       *    2. loggedInEmail 계정이 email 파라메터와 일치하지 않는 경우.
       */
      if (loggedInEmail == null || !loggedInEmail.equals(email)) {
         String errorCode = ErrorCode.FileDownload_InvalidAccess.getTagCode();
         System.out.println("FileDownload.doPost => errorCode: " + errorCode);

         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", errorCode);
         toClient.setPath("/");
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, asyncAccessMyFiles.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }
      
      // 발생한 에러를 기록하기 위한 변수: TAG = "FileDownload"
      int errorCode = ErrorCode.FileDownload_NoError.getCode();
      
      // 'filesParam' 입력 파라메터로부터 ':'로 연결된 파일들의 목록을 분리해 낸다.
      String[] files = null;
      if (filesParam == null || filesParam.trim().length() == 0)
         errorCode += ErrorCode.FileDownload_InvalidFileNames.getCode();
      else 
         files = filesParam.split(":");

      // check email validity
      if (!WebStorageBaseHelper.isValidEmail(email))
         errorCode += ErrorCode.FileDownload_EmailInvalid.getCode();
      
      // check user existence and login status.
      if (user == null || !user.isLoggedIn())
         errorCode += ErrorCode.FileDownload_AccessViolation.getCode();
      
      // 에러가 발생했다면, 에러 메시지를 wsMessageCode cookie에 설정하고, 에러를 전송해 준다.
      if (errorCode > ErrorCode.FileDownload_NoError.getCode()) { 
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("FileDownload", errorCode);
         System.out.println("FileDownload.doPost => allErrorCodes: " + allErrorCodes);
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setMaxAge(0);
         toClient.setPath("/");         
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, asyncAccessMyFiles.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }
      
      // 여기까지 에러가 없이 왔다면, 선택된 파일 목록을 압축하여 다운로드 해준다.
      File userFolder = new File(AppInitializer.storageRoot, "(" + email + ")");      
      String zipName = "selected_webstorage_files.zip";
      
      //request.setCharacterEncoding("UTF-8");
      response.setContentType("application/zip");
      response.setHeader("Content-Disposition", "attachment; filename=\"" + zipName + "\"");
      
      // 다운로드가 성공적으로 종료하였음을 알리는 쿠키를 내려준다.
      Cookie finishCookie = new Cookie("wsFileDownloadFinished", "true");
      finishCookie.setPath("/");
      finishCookie.setMaxAge(30); // 30초 후 자동 삭제
      response.addCookie(finishCookie);
      
      try ( ZipOutputStream zos = new ZipOutputStream(response.getOutputStream(), Charset.forName("UTF-8")) ) {
         for (String fileName : files) {
            File file = new File(userFolder, fileName);
             
            if (file.exists() && file.isFile()) {
               // ZIP 내부에 파일 엔트리 생성
               ZipEntry zipEntry = new ZipEntry(file.getName());
               zos.putNextEntry(zipEntry);

               // 파일 데이터를 읽어 ZIP 스트림에 기록
               try (FileInputStream fis = new FileInputStream(file)) {
                  byte[] buffer = new byte[4096];
                  int len;
                  while ((len = fis.read(buffer)) > 0) {
                     zos.write(buffer, 0, len);
                  }
               }
                 
               zos.closeEntry();
            }
         }
         
         zos.finish(); // 압축 종료
      } catch (IOException e) {
         System.err.println("FileDownload.doPost => Compression error: " + e.getMessage());
         // 이미 스트림이 열렸으므로 에러 페이지로 리다이렉트가 어려울 수 있음
      }
   }

}
