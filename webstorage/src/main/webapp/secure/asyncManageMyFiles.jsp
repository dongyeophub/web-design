<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.io.*, java.util.*,java.net.*" %>
<%
   String email = request.getParameter("email");

   // ServletContext 객체를 통해 web.xml 파일에 설정되어 있는 'webstorage' 초기화 파라메터의 값을 읽어 온다.
   String root = this.getServletContext().getInitParameter("StorageRoot");    
   File upFolder = new File(this.getServletContext().getRealPath(root + '(' + email + ')'));
   if (!upFolder.exists())  // 만약 UploadFolder가 없으면 생성해 놓는다.
       upFolder.mkdirs();
   
   System.out.println("asyncManageMyFiles.jsp => UploadFolder: " + upFolder);
%>

   <h3 data-i18n="asyncManageFiles">📤 파일 업로드하기</h3>
   <div style="background: #f9f9f9; padding: 20px; border: 1px dashed #1890ff; border-radius: 8px;">
      <form id='uploadForm' onsubmit='handleFileUpload(event, "<%= email %>")' method='post' enctype='multipart/form-data'>   
         
         <label for='file' style="margin-bottom: 10px; display: block;" data-i18n="asyncManageChoose">업로드할 파일들을 선택해 주세요.</label>         
         <input type='file' name='file' id='file' multiple required 
                style="width: 90%; padding: 10px; margin-bottom: 20px; border: 1px solid #ddd; border-radius: 4px; background: white;">
         
         <div class='button-group'>
            <button type='submit' class='btn btn-primary' data-i18n='asyncManageUploadSubmit'>파일 업로드</button>
            <button type='reset' class='btn btn-secondary' data-i18n='asyncManageUploadReset'>선택 취소</button>     
         </div>              
      </form>
   </div>

   <div id="wsMessage" class="msg-box info active" style="margin-top: 15px; margin-bottom: 30px; font-size: 11px;" data-i18n="asyncManageMessage">
      업로드 가능한 최대 파일 크기는 서버 설정에 따릅니다.
   </div>
   
   <h3 data-i18n="asyncManageDeleteRename">🗑️ 파일 삭제하기 | 📝 파일명 변경하기</h3>
   <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;">
      <div class='ws-list'>  
         <form id='fileListForm' onsubmit='return false;'> 

<!--  시작: File List Table (편의상 들여쓰기를 무시하였음) -->
<table class='ws-table'>
   <thead>
      <tr>
         <th class='col-check'><input type='checkbox' class='ws-checkbox'></th>
         <th data-i18n='asyncManageFilename'>파일명</th>
         <th class='col-size' data-i18n='asyncManageSize'>크기</th>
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
   else {
      out.println("<tr>");
      out.println("   <td colspan='3' data-i18n='asyncManageNoFiles'>등록된 파일이 없습니다.</td>");
      out.println("</tr>");
   }
%>

   </tbody>
</table>
<!--  끝: File List Table (편의상 들여쓰기를 무시하였음) -->

            <div class='button-group'>
               <button type='submit' class='btn btn-danger' onclick='handleFileDelete("<%= email %>", false)' data-i18n='asyncManageDeleteSubmit'>파일 삭제</button>
               <button type='reset' class='btn btn-secondary' data-i18n='asyncManageDeleteReset'>선택 취소</button>     
            </div>   
         </form>  
      </div>
   </div>
