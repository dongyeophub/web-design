package webs.user;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import webs.base.WebStorageUser;

public class ServerControl extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/plain; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        // 2. 관리자 권한 확인 로직
        WebStorageUser user = (WebStorageUser) request.getSession().getAttribute("wsLoginUser");
        if (user == null || !"admin@webstorage.com".equals(user.getEmailID())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "권한이 없습니다.");
            return; // 권한이 없으면 여기서 메서드 종료
        }

        // 권한 확인 통과 후, path 선언 (if 블록 밖으로 이동)
        String path = request.getRequestURI();

        // 3. 요청 처리
        if (path.endsWith("restartServer.go")) {
            System.out.println("서버 재시작 명령이 전송되었습니다.");
            response.sendRedirect(request.getContextPath() + "/secure/mainAdminMode.jsp");
            
        } else if (path.endsWith("shutdownServer.go")) {
            System.out.println("서버가 종료됩니다.");
            response.getWriter().println("서버가 종료됩니다.");
            System.exit(0);
        }
    }
}