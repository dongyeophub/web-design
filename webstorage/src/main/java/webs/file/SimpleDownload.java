package webs.file;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import webs.base.AppInitializer;
import webs.base.ErrorCode;
import webs.base.WebStorageUser;

/**
 * 업로드된 파일의 목록을 조회할 때, 파일명에 걸려있는 링크를 통해 개별 파일을 다운로드 받을 수 있도록 해준다.
 * 만약 사용자 계정에 문제가 있다면, 'wsMessageCode' cookie에 에러 메시지를 설정한 후, 400번 에러를 되돌려 준다.
 * 다운로드 받고자 하는 파일이 없거나 file 입력 파라메터의 값에 문제가 있다면, 500번 에러를 되돌려 준다.
 */
@WebServlet("/secure/simpleDownload.go")
public class SimpleDownload extends HttpServlet {
   private static final long serialVersionUID = 1L;

   /**
    * @see HttpServlet#HttpServlet()
    */
   public SimpleDownload() {
      super();
      // TODO Auto-generated constructor stub
   }

   /**
    * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
    *      response)
    */
   protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
      // 현재 페이지를 접근하고 있는 로그인한 사용자의 email을 먼저 찾는다.
      String email = null;

      // 실제 로그인한 사용자의 이메일 계정을 현재 Session으로부터 'wsLoginUser' attribute를 통해 얻는다.
      WebStorageUser user = (WebStorageUser) request.getSession().getAttribute("wsLoginUser");
      if (user != null)
    	  email = user.getEmailID();  
      
      if (email == null) { // 유효한 로그인 사용자가 없음 => 400번대(Bad Request)의 에러 코드를 보내준다.
         String errorCode = ErrorCode.SimpleDownload_InvalidAccess.getTagCode();
         System.out.println("SimpleDownload.doGet => errorCode: " + errorCode);

         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", errorCode);
         toClient.setPath("/");
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, asyncAccessUserFiles.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }

      // WebStorageServlet으로부터 상속받은 storageRoot를 사용하여, 업로드 폴더의 위치를 파악한다.
      File userFolder = new File(AppInitializer.storageRoot, "(" + email + ")");
      if (!userFolder.exists()) // 사용자 폴더가 없을리는 없지만, 확인 차원에서...
         userFolder.mkdirs();

      System.out.println("SimpleDownload.doGet => UserFolder: " + userFolder);

      // 발생한 에러를 기록하기 위한 변수: TAG = "SimpleDownload"
      int errorCode = ErrorCode.SimpleDownload_NoError.getCode();
      
      // 먼저 전달된 입력 파라메터 값을 읽어 놓음
      String fileName = request.getParameter("file");
      
      // check file validity
      File downFile = null;
      if (fileName != null && fileName.trim().length() != 0)
         downFile = new File(userFolder, fileName);
      
      if (fileName == null || downFile == null || !downFile.exists())
         errorCode += ErrorCode.SimpleDownload_FileNotValid.getCode();
      
      // 에러인 경우라면, 500번대 에러(Internal Server Error)를 보낸다.
      if (errorCode != ErrorCode.SimpleDownload_NoError.getCode()) {
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("SimpleDownload", errorCode);
         System.out.println("SimpleDownload.doGet => allErrorCodes: " + allErrorCodes);
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setPath("/");         
         response.addCookie(toClient);
         
         // Internal Server Error를 보내서, asyncAccessUserFiles.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(500);
         return;
      } 
      
      // 이제 해당 파일을 다운로드 해준다.
      String mimeType = getServletContext().getMimeType(downFile.getPath());
      System.out.println("SimpleDownload.doGet => mimeType: " + mimeType);

      response.setContentType((mimeType != null) ? mimeType : "application/octet-stream");
      response.setContentLength((int) downFile.length());

      // 파일 이름이 한글이면, URL 인토딩을 해줘야 파일명이 안 깨진다.
      String encFileName = URLEncoder.encode(downFile.getName(), "UTF-8");
      response.setHeader("Content-Disposition", "attachment; filename=\"" + encFileName + "\"");

      try (FileInputStream fin = new FileInputStream(downFile); 
           ServletOutputStream fout = response.getOutputStream()) {
         byte[] buffer = new byte[1024];
         int read = 0;
         while ((read = fin.read(buffer)) != -1)
            fout.write(buffer, 0, read);
      }

      System.out.println("SimpleDownload.doGet => file download completed.");
   }

   /**
    * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
    *      response)
    */
   protected void doPost(HttpServletRequest request, HttpServletResponse response)
         throws ServletException, IOException {
      // TODO Auto-generated method stub
      doGet(request, response);
   }

}
