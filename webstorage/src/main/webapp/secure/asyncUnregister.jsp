<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.io.*, java.util.*,java.util.concurrent.*,java.net.*,webs.base.*" %>
<%
   String email = request.getParameter("email");

   // userMap을 통해 사용자 정보를 읽어 온다.
   ConcurrentHashMap<String, WebStorageUser> userMap = (ConcurrentHashMap<String, WebStorageUser>) this.getServletContext().getAttribute("userMap");
   WebStorageUser wsUser = userMap.get(email);
   
   System.out.println("asyncUnregister.jsp => email: " + email);
%>
   <h3 data-i18n="asyncUnregisterMain">❌ 가입 취소하기</h3>
   <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;">
      <form id='unregisterForm' onsubmit='return false;'>
         <input type='hidden' name='email' id='email' value='<%= email %>'>
               
         <label for='fullname' data-i18n="asyncUnregisterFullname">성명</label>
         <input type='text' name='fullname' id='fullname' value='<%= wsUser.getFullName() %>' class='readonly-input' readonly> 

         <label for='password' data-i18n="asyncUnregisterPassword">비밀번호</label> 
         <input type='password' name='password' id='password' placeholder='Enter Password' minlength='8' required>

         <label for='password2' data-i18n="asyncUnregisterPassword2">비밀번호 확인</label> 
         <input type='password' name='password2' id='password2' placeholder='Repeat Password' minlength='8' required>

         <div id='wsMessage' class='msg-box active' style="margin-top: 15px; margin-bottom: 30px; font-size: 11px;" data-i18n="asyncUnregisterMessage">
            계정을 탈퇴하면, 업로드된 모든 파일들이 함께 삭제됩니다. 
         </div>
                                                       
         <div class='button-group'>
            <button type='submit' class='btn btn-primary' onclick='handleUnregister("<%= email %>")' data-i18n='asyncUnregisterSubmit'>계정 삭제</button>
            <button type='reset' class='btn btn-secondary' data-i18n='asyncUnregisterReset'>입력 취소</button>     
         </div>              
      </form>
   </div>
  