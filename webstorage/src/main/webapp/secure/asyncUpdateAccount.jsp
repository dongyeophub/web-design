<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.io.*,java.time.format.*,java.util.*,java.util.concurrent.*,java.net.*,webs.base.*" %>
<%
   String email = request.getParameter("email");

   // userMap을 통해 사용자 정보를 읽어 온다.
   ConcurrentHashMap<String, WebStorageUser> userMap = (ConcurrentHashMap<String, WebStorageUser>) this.getServletContext().getAttribute("userMap");
   WebStorageUser wsUser = userMap.get(email);
   
   System.out.println("asyncUpdateAccount.jsp => email: " + email);
   
   DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
   String formattedRegDT = wsUser.getRegisteredDateTime().format(formatter);
%>
   <h3 data-i18n="asyncUpdateAccountMain">👤 계정 정보 변경하기</h3>
   <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;">
      <form id='updateForm' onsubmit='return false;'>
         <label for='email' data-i18n="asyncUpdateAccountEmail">이메일 ID (읽기 전용)</label> 
         <input type='email' name='email' id='email' value='<%= email %>' class='readonly-input' readonly>
         
         <label for='fullname' data-i18n="asyncUpdateAccountFullname">성명</label>
         <input type='text' name='fullname' id='fullname' value='<%= wsUser.getFullName() %>' placeholder='Enter Your Full Name' required> 

         <label for='birthdate' data-i18n="asyncUpdateAccountDoB">생년월일</label> 
         <input type='date' name='birthdate' id='birthdate' value='<%= wsUser.getBirthDate() %>' min='1930-01-01' max='2030-04-12' required> 

         <label for='password' data-i18n="asyncUpdateAccountPassword">새 비밀번호 (변경 시 입력)</label> 
         <input type='password' name='password' id='password' placeholder='Enter New Password' minlength='8'>

         <label for='password2' data-i18n="asyncUpdateAccountPassword2">새 비밀번호 확인</label> 
         <input type='password' name='password2' id='password2' placeholder='Repeat New Password' minlength='8'>

         <label for="regDT" data-i18n="asyncUpdateAccountRegDT">회원 가입 일시 (읽기 전용)</label>
         <input type="datetime-local" id="regDT" name="regDT" value='<%= formattedRegDT %>' class='readonly-input' disabled>
          
         <div id='wsMessage' class='msg-box info active' style="margin-top: 15px; margin-bottom: 30px; font-size: 11px;" data-i18n="asyncUpdateAccountMessage">         
            계정의 기본 정보를 변경할 수 있습니다.
         </div>
                                                       
         <div class='button-group'>
            <button type='submit' class='btn btn-primary' onclick='handleAccountUpdate("<%= email %>")' data-i18n="asyncUpdateAccountSubmit">정보 변경</button>
            <button type='reset' class='btn btn-secondary' data-i18n="asyncUpdateAccountReset">입력 취소</button>     
         </div>              
      </form>
   </div>
   