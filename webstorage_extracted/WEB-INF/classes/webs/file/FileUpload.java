package webs.file;

import java.io.File;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import webs.base.AppInitializer;
import webs.base.ErrorCode;
import webs.base.WebStorageUser;

/**
 * 크기에 대한 제한 없이 파일을 사용자의 업로드 폴더에 업로드하게 된다.
 * 처리 중 에러가 발생하게 되면, 'wsMessageCode' cookie에 에러 코드를 설정한 후, 400번 에러를 반환한다.
 * 업로드하려는 파일과 같은 이름의 파일이 이미 업로드되어 있다면, '파일명_New' 형태로 파일명을 변경하여 업로드 함으로써, 충돌을 방지한다.
 * 업로드가 성공적으로 완료되는 200번 성공 종료 코드를 반환한다.
 */
@WebServlet("/secure/upload.go")
@MultipartConfig(
   fileSizeThreshold = 1024*1024*1,  // 1MB  (임시파일 디스크 저장)
   maxFileSize = -1L,                // 무제한 (파일 최대 크기)
   maxRequestSize = -1L              // 무제한 (전체 요청 최대 크기)
)
public class FileUpload extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public FileUpload() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
      // 현재 페이지를 접근하고 있는 로그인한 사용자의 email을 먼저 찾는다.
      String email = null;

      // 실제 로그인한 사용자의 이메일 계정을 현재 Session으로부터 'wsLoginUser' attribute를 통해 얻는다.
      WebStorageUser user = (WebStorageUser) request.getSession().getAttribute("wsLoginUser");
      if (user != null)
    	  email = user.getEmailID();  
      
      if (email == null) { // 유효한 로그인 사용자가 없음 => 400번대(Bad Request)의 에러 코드를 보내준다.
         String errorCode = ErrorCode.FileUpload_InvalidAccess.getTagCode();
         System.out.println("FileUpload.doPost => errorCode: " + errorCode);

         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", errorCode);
         toClient.setPath("/");
         response.addCookie(toClient);

         // 400번대 에러(Bad Request)를 보내서, asyncManageUserFiles.jsp 페이지의 wsMessage 요소에 에러코드를 출력한다.
         response.sendError(400);
         return;
      }

      // WebStorageServlet으로부터 상속받은 storageRoot를 사용하여, 업로드 폴더의 위치를 파악한다.
      File userFolder = new File(AppInitializer.storageRoot, "(" + email + ")");
      if (!userFolder.exists()) // 사용자 폴더가 없을리는 없지만, 확인 차원에서...
         userFolder.mkdirs();

      System.out.println("FileUpload.doPost() => UploadFolder: " + userFolder);

      for (Part part : request.getParts()) {
         // "file" 입력 파라메터로 전달된 모든 파일에 대해서 업로드 처리를 진행한다.
         if ("file".equals(part.getName())) {
            // 파일명에서 이름 부분(fileName)과 확장자 부분(fileExt)을 분리한다.
            String wholeName = part.getSubmittedFileName();
            String fileName = wholeName.substring(0, wholeName.lastIndexOf("."));
            String fileExt = wholeName.substring(wholeName.lastIndexOf(".") + 1);

            // test하는 파일의 이름이 업로드 폴더에 없을 때까지 반복한다.
            File test = new File(userFolder, fileName + "." + fileExt);
            boolean nameChanged = false;
            while (test.exists()) {
               fileName += "_New";
               test = new File(userFolder, fileName + "." + fileExt);
               nameChanged = true;
            }

            part.write(test.getAbsolutePath());
            System.out.println(String.format("FileUpload.doPost => [%s saved as %s]", part.getSubmittedFileName(), test.getName()));
         }
      }
      
      // 정상 종료 코드(200 OK)를 client에 보내 줌.
      response.setStatus(HttpServletResponse.SC_OK);
   }

}
