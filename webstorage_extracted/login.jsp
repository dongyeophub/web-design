<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.net.URLDecoder" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset='UTF-8'>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title data-i18n="loginTitle">Web Storage 사용자 로그인</title>
<link rel="stylesheet" href="assets/css/main.css">
<link rel="stylesheet" href="assets/css/containers.css">
<script src="assets/js/i18n.js"></script>
<script src="assets/js/auth-validation.js"></script>
</head>
<body>
   <div class='card-container'>
      <div class='logo-container'>
         <a href='index.html'><img src="assets/images/ws-logo.png" alt="Web Storage Logo"></a>
      </div>
     
      <h2 data-i18n="loginMain">Web Storage 서비스 들어가기</h2>

<%
   // cookie 값들을 확인한 후, 있으면 적절히 출력해 준다.
   String wsMessageCode = "";
   String email = "", password = "";
   Cookie[] cookies = request.getCookies();
   if (cookies != null) {
      for (Cookie c : cookies) {
         if ("wsMessageCode".equals(c.getName())) {
            wsMessageCode = c.getValue();
            
            // 메시지를 한 번 출력한 후에는 바로 삭제(수명 0)하도록 cookie의 MaxAge를 설정.
            c.setMaxAge(0);
            c.setPath("/");
            response.addCookie(c);
         } else if ("wsLoginParams".equals(c.getName())) {  // email, ... 등을 Cookie에 넣거나 빼려면 'URLEncode/URLDecode'를 하는게 안전함.
            String[] params = URLDecoder.decode(c.getValue(), "UTF-8").split(":");
            
            email = params[0].split("=")[1];
            password = params[1].split("=")[1];
            
            // 전달된 파라메터 값을 한 번 출력한 후에는 바로 삭제(수명 0)하도록 cookie의 MaxAge를 설정.
            c.setMaxAge(0);
            c.setPath("/");
            response.addCookie(c);
         }
      }
   }
%>
     
      <form action='login.go' name='loginForm' method='post' onsubmit='return checkLoginInput(this)'>
         <fieldset>
            <legend data-i18n="loginLegend">계정 정보</legend>
            
            <label for='email' data-i18n="loginEmailLabel">이메일 ID</label> 
            <input type='email' name='email' value='<%= email %>' placeholder='Email ID' required>
            
            <label for='password' data-i18n="loginPWLabel">비밀번호</label>
            <input type='password' name='password' value='<%= password %>' placeholder='Password' minlength='8' required>
            
            <label class='checkbox-label'>
               <input type='checkbox' name='remember' value="yes" checked='checked'>
               <span data-i18n="loginRememberLabel">아이디 저장</span>
            </label>

            <div id='wsMessage' class='msg-box <%= !wsMessageCode.isEmpty() ? "active" : "" %>'>
               <script>
                  // 서버에서 받은 wsMessageCode를 ':'로 잘라서, 각각의 TagCode에 맞는 번역 문장을 출력한다.
                  let rawCode = "<%= wsMessageCode %>"; 
     
                  if (rawCode && rawCode.trim() !== "") {
                     let tagcodeList = rawCode.split(":");
                     tagcodeList.forEach(tagcode => {
                        let msg = getTranslatedMsg(tagcode);
                        document.write(msg + "<br>");
                     });
                  }               
               </script>
            </div>               
         </fieldset>
       
         <div class='button-group'> 
            <button type='submit' class='btn btn-primary' data-i18n="loginSubmit">로그인</button>
            <button type='reset' class='btn btn-secondary' data-i18n="loginReset">입력 삭제</button>
         </div>   
      </form>
   </div>
</body>
</html>