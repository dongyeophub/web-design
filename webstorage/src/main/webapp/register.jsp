<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.net.URLDecoder" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset='UTF-8'>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title data-i18n="registerTitle">Web Storage 사용자 등록</title>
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
      
      <h2 data-i18n="registerMain">나의 Web Storage 생성하기</h2>

<%
   // cookie 값들을 확인한 후, 있으면 적절히 출력해 준다.
   String wsMessageCode = "";
   String email = "", fullname = "", birthdate = "", password = "", password2 = "";
   Cookie[] cookies = request.getCookies();
   if (cookies != null) {
      for (Cookie c : cookies) {
         if ("wsMessageCode".equals(c.getName())) {
            wsMessageCode = c.getValue();
            
            // 메시지를 한 번 출력한 후에는 바로 삭제(수명 0)하도록 cookie의 MaxAge를 설정.
            c.setMaxAge(0);
            c.setPath("/");
            response.addCookie(c);
         } else if ("wsRegisterParams".equals(c.getName())) {
            String[] params = URLDecoder.decode(c.getValue(), "UTF-8").split(":");
            
            email = params[0].split("=")[1];
            fullname = params[1].split("=")[1];
            birthdate = params[2].split("=")[1];
            password = params[3].split("=")[1];
            password2 = params[4].split("=")[1];
         }
      }
   }
%>
      
      <form action='register.go' name='registerForm' method='post' onsubmit="return checkRegisterInput(this)">
         <fieldset>
            <legend data-i18n="registerLegend">계정 기본 정보</legend>
            
            <label for='email' data-i18n="registerEmailLabel">이메일 ID</label> 
            <input type='email' name='email' id='email' value='<%= email %>' placeholder='Enter Your Email' required>
            
            <label for='fullname' data-i18n="registerFullnameLabel">성명</label>
            <input type='text' name='fullname' id='fullname' value='<%= fullname %>' placeholder='Enter Your Full Name' pattern="[^;]+" title="Semicolon(;) is not allowed." required> 
            
            <label for='birthdate' data-i18n="registerDoBLabel">생년월일</label> 
            <input type='date' name='birthdate' id='birthdate' value='<%= birthdate %>' min='1930-01-01' max='2030-04-12' required> 
            
            <label for='password' data-i18n="registerPWLabel">비밀번호</label> 
            <input type='password' name='password' id='password' value='<%= password %>' placeholder='Enter Password' minlength='8' required>
            
            <label for='password2' data-i18n="registerPW2Label">비밀번호 확인</label> 
            <input type='password' name='password2' id='password2' value='<%= password2 %>' placeholder='Repeat Password' minlength='8' required>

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
            <button type='submit' class='btn btn-primary' data-i18n="registerSubmit">가입하기</button>
            <button type='reset' class='btn btn-secondary' data-i18n="registerReset">입력삭제</button>
         </div>
      </form>
   </div>
</body>
</html>