<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.io.*,java.util.*,java.util.concurrent.*,java.net.*,webs.base.*" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset='UTF-8'>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title data-i18n="mainAdminTitle">Web Storage 서비스 메인</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/containers.css"><style>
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
<script src="${pageContext.request.contextPath}/assets/js/i18n.js">
<script src="${pageContext.request.contextPath}/assets/js/auth-validation.js"
<script src="${pageContext.request.contextPath}/assets/js/ws-action.js"></script>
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
      System.out.println("mainAdminMode.jsp => errorCode: " + errorCode);
      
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
    
    if (!"admin@webstorage.com".equals(email)) {   // 일반 사용자는 'mainUserMode.jsp' 페이지로 돌려 보낸다.
       response.sendRedirect(request.getContextPath() + "/secure/mainUserMode.jsp");
       return;
    }
    
    System.out.println("mainAdminMode.jsp => UserFolder: " + userFolder);
%>

<!-- ======================================================================================= -->
<!-- ===== 사용자가 로그인한 상태. 화면 구성 =>  [                                   top-bar ] ===== -->
<!-- =====                               [ admin-container (left-panel, right-panel) ] ===== -->
<!-- =====                               [                                 footer-bar] ===== -->
<!-- ======================================================================================= -->
   <header class="top-bar">
      <div class="top-bar-logo">
         <img src="${pageContext.request.contextPath}/assets/images/ws-logo.png" alt="Web Storage Logo">
         <strong data-i18n="mainAdminMode">관리자 모드: </strong><strong><span style="color: #1890ff;"><%=email%></span></strong>
      </div>

      <div>
         <form action='${pageContext.request.contextPath}/secure/mainUserMode.jsp' method='post' style='display: inline;'>
            <button type='submit' class='top-bar-button' data-i18n="mainAdminUserMode">👤 사용자 모드</button>
         </form>
         <form action='javascript:alert("Not yet implemented!")' method='post' style='display: inline;'>
            <button type='submit' class='top-bar-button' data-i18n="mainAdminRestart">🔄 서버 재시작</button>
         </form>
         <form action='javascript:alert("Not yet implemented!")' method='post' style='display: inline;'>
            <button type='submit' class='top-bar-button' data-i18n="mainAdminShutdown">⏻ 서버 종료</button>
         </form>           
         <form action='${pageContext.request.contextPath}/secure/logout.go' method='post' style='display: inline;'>
            <input type='hidden' name='email' value='<%= email %>'>
            <button type='submit' class='top-bar-button' style="color: #ff4d4f;" data-i18n="mainAdminLogout">🚪 로그아웃</button>
         </form>
      </div>
   </header>

   <main class="app-container">
   
      <aside class="left-panel">
         <h3 style="margin-bottom: 10px;" data-i18n="mainAdminUserAccounts">👤 사용자 계정</h3>
         <div style="width: 100%; overflow-x: hidden; overflow-y: auto;"> <!-- 가로 스크롤 강제 방지 -->
<!-- ====================== -->         
<!-- 시작: 사용자 계정 테이블 출력. -->    
<!-- ====================== -->       
<table class="account-table">
   <thead>
      <tr style="border-bottom: 1px solid #ddd;">
         <th style="width: 20px; padding: 4px 2px; text-align: center;"></th> <!-- 체크박스 -->
         <th style="padding: 5px 2px; text-align: left;" data-i18n="mainAdminAccount">계정</th>
         <th style="width: 30px; padding: 5px 2px; text-align: center;" data-i18n="mainAdminLogin">상태</th> <!-- 상태 -->
      </tr>
   </thead>            
   <tbody class="ws-list">               
<%
   ConcurrentHashMap<String, WebStorageUser> userMap = (ConcurrentHashMap<String, WebStorageUser>) context.getAttribute("userMap");
   for (WebStorageUser entry : userMap.values()) {
      String wsID = entry.getEmailID();
      
      String type = ("admin@webstorage.com".equals(wsID) || "guest@webstorage.com".equals(wsID)) ? "🛠" : "👤";
      String typeTitle = ("admin@webstorage.com".equals(wsID) || "guest@webstorage.com".equals(wsID)) ? "System Account" : "User Account";
      String status = entry.isLoggedIn() ? "title='logged-in' style='cursor: help;'" : "title='logged-out' style='cursor: help;'";
      String statusIcon = entry.isLoggedIn() ? "🟢" : "⚪";
      String disabled = (entry.isLoggedIn() || "admin@webstorage.com".equals(wsID) || "guest@webstorage.com".equals(wsID)) ? "disabled" : "";
%>         
      <tr class="ws-item-row" onclick="selectWsItemRow(this);">
         <td style="text-align: center; padding: 4px 0;">
            <input type='checkbox' class='ws-checkbox' name='checked' value='<%= wsID %>' <%= disabled %> style='margin: 0;'>
         </td>   
         <td style="padding: 4px 2px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; cursor: pointer;" 
            onclick='loadContent("asyncManageUserAccounts.jsp", "<%= wsID %>")'>
            <small title="<%= typeTitle %>"><%= type %></small> <%= wsID %>
         </td> 
         <td style="text-align: center; padding: 4px 0;">
            <span <%= status %> style='cursor: help;'><%= statusIcon %></span>
         </td>                     
      </tr>                          
<%     
   }  // end-of-for
%>
   </tbody>
</table>            
<!-- ====================== -->  
<!-- 끝: 사용자 계정 테이블 출력.  -->
<!-- ====================== -->              
         </div> 
         <div id="warningBox" class="warning-text" style="margin-top: auto; padding: 10px 0;" data-i18n="mainAdminWarning">
            주의: 관리자 작업 시 주의하세요.
         </div>
         <div class="button-group">
            <button class="btn btn-danger" onclick="deleteUsersAndReload()" style="width: 100%; margin-top:15px;" data-i18n="mainAdminDelete">계정 삭제</button>
         </div>         
      </aside>
            
      <section class="right-panel">
         <div id="contentArea">
            <h3 data-i18n="mainAdminSettings">⚙️ 계정 설정</h3> 
            <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;" data-i18n="mainAdminContent">
               사용자 계정을 클릭하면, 여기에 계정 설정이 표시됩니다.
            </div>
            
            <div id="wsMessage" class="msg-box info active" style="margin-top: 15px; margin-bottom: 30px; font-size: 11px;" data-i18n="mainAdminMessage">
               사용자가 로그인한 상태일 경우, 계정을 재설정할 수 없습니다.
            </div>
   
            <h3 data-i18n="mainAdminDeleteFiles">🗑️ 파일 삭제하기</h3>
            <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;" data-i18n="mainAdminDeleteFilesMessage">
               사용자 계정을 클릭하면, 여기에 사용자의 파일 목록이 표시됩니다.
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
      
</body>
</html>