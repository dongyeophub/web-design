<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.io.*, java.util.*,java.net.*" %>
<%
   String email = request.getParameter("email");

   // ServletContext 객체를 통해 web.xml 파일에 설정되어 있는 'webstorage' 초기화 파라메터의 값을 읽어 온다.
   String root = this.getServletContext().getInitParameter("StorageRoot");    
   File upFolder = new File(this.getServletContext().getRealPath(root + '(' + email + ')'));
   if (!upFolder.exists())  // 만약 UploadFolder가 없으면 생성해 놓는다.
       upFolder.mkdirs();
   
   System.out.println("asyncAccessMyFiles.jsp => UploadFolder: " + upFolder);
%>

   <h3 data-i18n="asyncAccessFiles">📥 파일 다운 받기</h3>
   <div style="width:100%; background:white; min-height: 200px; padding: 15px; border: 1px dashed #ccc; box-sizing: border-box;">
      <div class='ws-list'>  
         <form id='fileListForm' onsubmit='return false;'> 

<!--  시작: File List Table (편의상 들여쓰기를 무시하였음) -->
<table class='ws-table'>
   <thead>
      <tr>
         <th class='col-check'><input type='checkbox' class='ws-checkbox'></th>
         <th data-i18n='asyncAccessFilename'>파일명</th>
         <th class='col-size' data-i18n='asyncAccessSize'>크기</th>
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
            String aTag = String.format("<td><a class='ws-link' href='%s/secure/simpleDownload.go?file=%s'>%s</a></td>", request.getContextPath(),link, file.getName());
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
      out.println("   <td colspan='3' data-i18n='asyncAccessNoFiles'>등록된 파일이 없습니다.</td>");
      out.println("</tr>");
   }
%>

   </tbody>
</table>
<!--  끝: File List Table (편의상 들여쓰기를 무시하였음) -->
      
            <div id="wsMessage" class="msg-box info active" style="margin-top: 15px; margin-bottom: 30px; font-size: 11px;" data-i18n="asyncAccessMessage">
               파일명을 클릭하면, 개별 파일이 다운로드 됩니다.
            </div>

            <div class='button-group'>
               <button type='submit' class='btn btn-primary' onclick='handleFileDownload("<%= email %>")' data-i18n='asyncAccessDownload'>파일 받기</button>
               <button type='reset' class='btn btn-secondary' data-i18n='asyncAccessReset'>선택 취소</button>     
            </div>   
         </form>  
      </div>
   </div>
