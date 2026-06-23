<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.io.*,java.util.*,java.util.concurrent.*,java.net.*,webs.base.*" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset='UTF-8'>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title data-i18n="mainUserTitle">Web Storage 서비스 메인</title>
<link rel="stylesheet" href="assets/css/main.css">
<link rel="stylesheet" href="assets/css/containers.css">
<style>
body {
   display: flex;
   flex-direction: column;
   justify-content: flex-start;
   align-items: stretch;
   height: 100vh;
   margin: 0;
   overflow: hidden;
}
</style>
<script src="assets/js/i18n.js"></script>
<script src="assets/js/auth-validation.js"></script>
<script src="assets/js/ws-action.js"></script>
</head>
<body>
<%     
   // 현재 페이지를 접근하고 있는 로그인한 사용자의 email을 먼저 찾는다.
   String email = null;

   // 먼저 현재 Session으로부터 'wsLoginUser' attribute를 얻는다.
   WebStorageUser user = (WebStorageUser) session.getAttribute("wsLoginUser");
   if (user != null)
      email = user.getEmailID();
   
   if (email == null) {  // 유효한 로그인 사용자가 없음 =>  'login.jsp' 페이지로 이동시킴.
      String errorCode = ErrorCode.WebStorage_InvalidAccess.getTagCode();
      System.out.println("mainUserMode.jsp => errorCode: " + errorCode);
      
      // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
      Cookie toClient = new Cookie("wsMessageCode", errorCode);
      toClient.setPath("/");         
      response.addCookie(toClient);
      
      response.sendRedirect("login.jsp");
      return;
   }
   
    // ServletContext 객체를 통해 web.xml 파일에 설정되어 있는 'StorageRoot' 초기화 파라메터의 값을 읽어 온다.
    ServletContext context = this.getServletContext();
    String storageRoot = context.getInitParameter("StorageRoot");    
    File userFolder = new File(context.getRealPath(storageRoot + "(" + email + ")"));
    if (!userFolder.exists())  // 사용자 폴더가 없을리는 없지만, 확인 차원에서...
       userFolder.mkdirs();
    
    boolean isAdminUser = false;
    if ("admin@webstorage.com".equals(email))
       isAdminUser = true;
    
    System.out.println("mainUserMode.jsp => UserFolder: " + userFolder);
%>

<!-- ===================================================================================== -->
<!-- ===== 사용자가 로그인한 상태. 화면 구성  =>  [                                 top-bar ] ===== -->
<!-- =====                               [ app-container (left-panel, right-panel) ] ===== -->
<!-- =====                               [                               footer-bar] ===== -->
<!-- ===================================================================================== -->
   <header class="top-bar">
      <div class="top-bar-logo">
         <img src="assets/images/ws-logo.png" alt="Web Storage Logo">
         <strong data-i18n="mainUserMode">사용자 모드: </strong><strong><span style="color: #1890ff;"><%=email%></span></strong>
      </div>

      <div>
<%
      if (isAdminUser) {  // print-out admin-only menus.
%>         
        <form action= '${pageContext.request.contextPath}/secure/mainAdminMode.jsp' method=…>
            <button type='submit' class='top-bar-button' data-i18n="mainUserAdminMode">🛡️ 관리자 모드</button>
         </form>
         <form action='javascript:alert("Not yet implemented!")' method='post' style='display: inline;'>
            <button type='submit' class='top-bar-button' data-i18n="mainUserRestart">🔄 서버 재시작</button>
         </form>
         <form action='javascript:alert("Not yet implemented!")' method='post' style='display: inline;'>
            <button type='submit' class='top-bar-button' data-i18n="mainUserShutdown">⏻ 서버 종료</button>
         </form>  
<%
      } else {  // print-out user-only menus.
%>         
         <form action='javascript:alert("Not yet implemented!")' method='post' style='display: inline;'>
            <button type='submit' class='top-bar-button' data-i18n="mainUserMessages">✉️ 메시지 확인</button>
         </form>      
         <form action='javascript:alert("Not yet implemented!")' method='post' style='display: inline;'>
            <button type='submit' class='top-bar-button' data-i18n="mainUserSettings">⚙️ 설정</button>
         </form>
<%
      }  // end-of-else.
%>      
         <form action= '${pageContext.request.contextPath}/secure/logout.go' method=…>
            <input type='hidden' name='email' value='<%= email %>'>
            <button type='submit' class='top-bar-button' style="color: #ff4d4f;" data-i18n="mainUserLogout">🚪 로그아웃</button>
         </form>
      </div>
   </header>

   <main class="app-container">
   
      <aside class="left-panel">
         <h3 data-i18n="mainUserMenus">📋 서비스 항목</h3>
         <div style="flex: 1; overflow-y: auto;">
            <ul class="ws-list">
               <li class="ws-item active" onclick="selectWsItem(this); loadContent('asyncAccessMyFiles.jsp', '<%= email %>')">
                  <span data-i18n="mainUserBrowse">📂 파일 보기</span>
               </li>
               <li class="ws-item" onclick="selectWsItem(this); loadContent('asyncManageMyFiles.jsp', '<%= email %>')">
                  <span data-i18n="mainUserManage">✨ 파일 관리하기</span>
               </li>               
               <li class="ws-item" onclick="selectWsItem(this); loadContent('asyncUpdateAccount.jsp', '<%= email %>')">
                  <span data-i18n="mainUserAccount">👤 계정 정보</span>
               </li>    
<%
      if (!isAdminUser) {   // 일반 사용자의 경우 '가입취소' 메뉴가 추가로 더 있다.
%>
               <li class="ws-item" onclick="selectWsItem(this); loadContent('asyncUnregister.jsp', '<%= email %>')">
                  <span data-i18n="mainUserUnregister">❌ 회원 탈퇴</span>
               </li> 
<%
      }  // end-of-if.
%>      
            </ul>
         </div>
         
         <div id="warningBox" class="warning-text" style="margin-top: 10px;" data-i18n="mainUserWarning">
            주의: 관리자 작업 시 주의하세요.
         </div>
      </aside>
      
      <section class="right-panel">
         <div id="contentArea">
            <h3 data-i18n="mainUserDownload">📥 파일 다운 받기</h3>
            <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;" data-i18n="mainUserContent">
               서비스 항목을 클릭하면, 내용이 여기에 표시됩니다.
            </div>
         </div>  
      </section>

   </main>

   <footer class="footer-bar">
      <span class="footer-msg">Active Session: <%= email %></span>
      <div class="footer-icons">
         <div class="footer-status-icon">
            <span style="color: #52c41a;">●</span> <small>Server Online</small>
         </div>
      </div>
   </footer>

<script>
// 초기 화면 로드 시 파일 목록 표시
document.addEventListener("DOMContentLoaded", function() {
   loadContent("asyncAccessMyFiles.jsp", "<%= email %>");
});
</script>   
</body>
</html>