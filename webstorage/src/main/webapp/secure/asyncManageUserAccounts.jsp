<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.io.*,java.time.format.*,java.util.*,java.util.concurrent.*,java.net.*,webs.base.*" %>
<%
   String email = request.getParameter("email");

   // ServletContext 객체를 통해 web.xml 파일에 설정되어 있는 'webstorage' 초기화 파라메터의 값을 읽어 온다.
   ServletContext context = this.getServletContext();
   String root = context.getInitParameter("StorageRoot");    
   File upFolder = new File(context.getRealPath(root + '(' + email + ')'));
   if (!upFolder.exists())  // 만약 UploadFolder가 없으면 생성해 놓는다.
       upFolder.mkdirs();

   // userMap을 통해 사용자 정보를 읽어 온다.
   ConcurrentHashMap<String, WebStorageUser> userMap = (ConcurrentHashMap<String, WebStorageUser>) context.getAttribute("userMap");
   WebStorageUser wsUser = userMap.get(email);
   UserStatus wsStat = wsUser.getUserStatus();
   
   DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
   String formattedRegDT = wsUser.getRegisteredDateTime().format(formatter);
   String disabled = wsUser.isLoggedIn() ? "class='readonly-input' disabled" : "";
   
   System.out.println("asyncManageUserAccounts.jsp => UploadFolder: " + upFolder);
%>

   <h3 data-i18n="asyncManageAccountSettings">⚙️ 계정 설정</h3> 
   <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;">
      <form id='updateForm' onsubmit='return false;'>
         <label for='email' data-i18n='asyncManageAccountEmail'>이메일 ID (읽기 전용)</label> 
         <input type='email' name='email' id='email' value='<%= email %>' class='readonly-input' readonly>
         
         <label for='fullname' data-i18n='asyncManageAccountFullname'>성명 (읽기 전용)</label>
         <input type='text' name='fullname' id='fullname' value='<%= wsUser.getFullName() %>' class='readonly-input' disabled> 

         <label for='birthdate' data-i18n='asyncManageAccountDoB'>생년월일 (읽기 전용)</label> 
         <input type='date' name='birthdate' id='birthdate' value='<%= wsUser.getBirthDate() %>' class='readonly-input' disabled> 

         <fieldset>
            <legend data-i18n="asyncManageAccountStatus">계정 상태</legend>
            
            <!-- REGISTERED (R) -->
            <label class='radio-label'>
               <input type="radio" id="statusR" name="userStatus" value="R" <%= wsStat == UserStatus.REGISTERED ? "checked" : "" %> <%= disabled %>>
               <span><strong>Registered</strong></span>
            </label>
            
            <!-- NORMAL (N) -->
            <label class='radio-label'>
               <input type="radio" id="statusN" name="userStatus" value="N" <%= wsStat == UserStatus.NORMAL ? "checked" : "" %> <%= disabled %>>
               <span><strong>Normal</strong></span>
            </label>
            
            <!-- BLOCKED (B) -->
            <label class='radio-label'>
               <input type="radio" id="statusB" name="userStatus" value="B" <%= wsStat == UserStatus.BLOCKED ? "checked" : "" %> <%= disabled %>>
               <span><strong>Blocked</strong></span>
            </label>
            
            <!-- DISABLED (D) -->
            <label class='radio-label'>
               <input type="radio" id="statusD" name="userStatus" value="D" <%= wsStat == UserStatus.DISABLED ? "checked" : "" %> <%= disabled %>>
               <span><strong>Disabled</strong></span>
            </label>
         </fieldset>
         
         <label for='password' data-i18n="asyncManageAccountPassword">새 비밀번호 (재설정 시 입력)</label> 
         <input type='password' name='password' id='password' placeholder='Enter For Reset' minlength='8' <%= disabled %>>

         <label for="regDT" data-i18n="asyncManageAccountRegDT">회원 가입 일시 (읽기 전용)</label>
         <input type="datetime-local" id="regDT" name="regDT" value='<%= formattedRegDT %>' class='readonly-input' disabled>
                                                       
         <div class='button-group'>
            <button type='submit' class='btn btn-primary' onclick='handleAccountReset("<%= email %>")' <%= disabled %> data-i18n='asyncManageAccountSubmit'>계정 설정</button>
            <button type='reset' class='btn btn-secondary' data-i18n='asyncManageAccountReset'>입력 취소</button>     
         </div>              
      </form>
   </div>

   <div id="wsMessage" class="msg-box info active" style="margin-top: 15px; margin-bottom: 30px; font-size: 11px;" data-i18n="asyncManageAccountMessage">
      사용자가 로그인한 상태일 경우, 계정을 재설정할 수 없습니다.
   </div>
   
   <h3 data-i18n="asyncManageAccountDeleteFiles">🗑️ 파일 삭제하기</h3>
   <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;">
      <div class='ws-list'>  
         <form id='fileListForm' onsubmit='return false;'> 

<!--  시작: File List Table (편의상 들여쓰기를 무시하였음) -->
<table class='ws-table'>
   <thead>
      <tr>
         <th class='col-check'><input type='checkbox' class='ws-checkbox'></th>
         <th data-i18n='asyncManageAccountFilename'>파일명</th>
         <th class='col-size' data-i18n='asyncManageAccountSize'>크기</th>
      </tr>      
   </thead>      
   <tbody> 
            
<%   
   File[] uploadedFiles = upFolder.listFiles();
   if (uploadedFiles != null & uploadedFiles.length > 0) {  // 사용자의 업로드 폴더에 있는 파일들의 목록을 보여 줌.      
      for (File file : uploadedFiles) {
         if (file.isFile()) {
            String link = URLEncoder.encode(file.getName(), "UTF-8");
            String chkB = String.format("<td class='col-check'><input type='checkbox' class='ws-checkbox' value='%s'></td>", file.getName());            
            String aTag = String.format("<td><a class='ws-link' href='renameFile.go?file=%s'>%s</a></td>", link, file.getName());
            String size = String.format("<td class='col-size'>%d kb</td>", 1);
            
            out.println("<tr>");
            out.println(chkB);
            out.println(aTag);
            out.println(size);
            out.println("</tr>");  

            System.out.println("aTag = " + aTag);
         }
      }    
   }
   else {   // 사용자의 업로드 폴더가 비어 있음.
      out.println("<tr>");
      out.println("   <td colspan='3' data-i18n='asyncManageAccountNoFiles'>등록된 파일이 없습니다.</td>");
      out.println("</tr>");
   }
%>

   </tbody>
</table>
<!--  끝: File List Table (편의상 들여쓰기를 무시하였음) -->

            <div class='button-group'>
               <button type='submit' class='btn btn-danger' onclick='handleFileDelete("<%= email %>", true)' data-i18n='asyncManageAccountDeleteSubmit'>파일 삭제</button>
               <button type='reset' class='btn btn-secondary' data-i18n='asyncManageAccountDeleteReset'>선택 취소</button>     
            </div>   
         </form>  
      </div>
   </div>
