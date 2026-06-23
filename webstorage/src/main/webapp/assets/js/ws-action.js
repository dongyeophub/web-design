/**
 * 지정된 URL로 비동기 요청을 보내고, 결과를 'contentArea' 요소에 표시하는 함수
 * 
 * @param {string} targetUrl - 요청할 JSP 파일명 (예: 'getUserFileList.jsp')
 * @param {string} email - 대상 사용자 이메일
 */
function loadContent(targetUrl, email) {
   const xhr = new XMLHttpRequest();
   xhr.open("POST", targetUrl, true);
   xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
   
   xhr.onreadystatechange = function() {
      if (xhr.readyState === 4) {
         if (xhr.status === 200) {
            // 1. 결과 내용을 지정된 영역에 삽입
            const displayArea = document.getElementById("contentArea");
            if (displayArea) {
               displayArea.innerHTML = xhr.responseText;
               
               /** 
                * 2. 다국어 번역 적용
                * 화면에 새로운 HTML 요소들이 생성된 직후에 호출해야 새로 삽입된 요소들의 data-i18n 속성을 찾아낼 수 있다.
                */
               if (typeof applyTranslations === "function") {
                  // localStorage에 저장된 'preferredLang'을 읽어서 해당 언어로 번역한다.
                  const currentLang = localStorage.getItem('preferredLang') || 'ko'; 
                  applyTranslations(currentLang);
               }
            }
         } else {
            console.error("Content load failed. Status: " + xhr.status);
            alert("화면을 불러오는 중 오류가 발생했습니다.");
         }
      }
   };
   
   xhr.send("email=" + encodeURIComponent(email));
}

/**
 * 클릭된 위치에 가까이 있는 ws-item 스타일의 항목을 찾아서, 선택된 항목만이 active 상태가 되도록 수정함
 */
function selectWsItem(element) {
   // 클릭된 항목이 속한 가장 가까운 리스트(ul) 내에서만 검색
   const parentList = element.closest('.ws-list');
   const items = parentList.querySelectorAll('.ws-item');

   items.forEach(item => item.classList.remove('active'));
   element.classList.add('active');
}

/**
 * 클릭된 위치에 가까이 있는 ws-item-row 스타일의 항목을 찾아서, 선택된 항목만이 active 상태가 되도록 수정함
 */
function selectWsItemRow(element) {
   // 클릭된 항목이 속한 가장 가까운 리스트(ul) 내에서만 검색
   const parentList = element.closest('.ws-list');
   const items = parentList.querySelectorAll('.ws-item-row');

   items.forEach(item => item.classList.remove('active'));
   element.classList.add('active');
}

/**
 * 지정된 이름(name)의 Cookie를 찾아서 값(value)를 반환한다.
 * 
 * @param {string} name - 찾고자 하는 Cookie의 이름
 */
function findCookieValue(name) {
   const cookiePair = document.cookie.split('; ')
      .find(pair => pair.startsWith(name + '='));
  
   // 쿠키를 찾지 못했다면 에러를 내는 대신 null을 반환합니다.
   if (!cookiePair) {
      return null;
   }

   // 값을 가져온 후, 인코딩된 특수문자 등을 원래대로 복원(decode)합니다.
   return decodeURIComponent(cookiePair.split('=')[1]);
}

/**
 * asyncAccessMyFiles.jsp: 선택된 여러 파일을 한꺼번에 'zip' 파일 형태로 묶어서 다운로드 받는다.
 */
function handleFileDownload(email) {
   const checkboxes = document.querySelectorAll('.ws-checkbox:checked');
   if (checkboxes.length == 0) {
      alert(getTranslatedMsg("JS_handleFileDownload_Alert"));
      return;
   }

   let filenames = [];
   checkboxes.forEach(cb => filenames.push(cb.value));

   // 상태 표시 업데이트
   const wsMessageBox = document.getElementById('wsMessage');
   if (wsMessageBox) {
      wsMessageBox.innerText = getTranslatedMsg("JS_handleFileDownload_InProgress");
      wsMessageBox.classList.add('active');
   }
   
   const form = document.createElement('form');
   form.method = 'POST';
   form.action = "download.go"
   form.style.display = 'none';

   const emailInput = document.createElement('input');
   emailInput.type = 'hidden';
   emailInput.name = 'email';
   emailInput.value = email;
   form.appendChild(emailInput);

   const filesInput = document.createElement('input');
   filesInput.type = 'hidden';
   filesInput.name = 'files';
   filesInput.value = filenames.join(":");
   form.appendChild(filesInput);

   document.body.appendChild(form);
   
   // 다운로드 완료 감지를 위한 쿠키 체크 로직
   let attempts = 0;
   const MAX_ATTEMPTS = 120; // 0.5초 * 120 = 60초 동안 감시
   const checkDownloadStatus = setInterval(() => {
      attempts++;
      const cookieValue = findCookieValue('wsFileDownloadFinished');
      
      // 쿠키에서 wsFileDownloadFinished=true 가 있는지 확인
      if (cookieValue === 'true') {               
         // 1. 메시지 업데이트 또는 숨기기
         if (wsMessageBox) {
            wsMessageBox.innerText = getTranslatedMsg("JS_handleFileDownload_Finished");
            //setTimeout(() => wsMessageBox.classList.remove('active'), 2000); // 2초 뒤 숨김
         }

         // 2. 체크박스 선택 해제
         checkboxes.forEach(cb => { cb.checked = false; });
                  
         // 3. 사용한 쿠키 삭제 (만료 시간을 과거로 설정)
         document.cookie = "wsFileDownloadFinished=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT";
         
         // 4. 인터벌 종료
         clearInterval(checkDownloadStatus);
         
         // 5. 다시 메시지 박스 보이기
         if (wsMessageBox) {
            wsMessageBox.innerText = getTranslatedMsg("JS_handleFileDownload_OriginalMessage");
            //setTimeout(() => wsMessageBox.classList.add('active'), 2000); // 2초 뒤 보이기
         }
      } else if (attempts >= MAX_ATTEMPTS) {  // 60초가 지나도 응답이 없으면 종료 (네트워크 오류 등 대비)
         if (wsMessageBox) {
            wsMessageBox.innerText = getTranslatedMsg("JS_handleFileDownload_NetworkError");
            setTimeout(() => wsMessageBox.classList.remove('active'), 3000);
         }
         clearInterval(checkDownloadStatus);
      }
   }, 500); // 0.5초마다 체크
       
   form.submit();
   document.body.removeChild(form);
}   

/**
 * asyncManageMyFiles.jsp, asyncManageUserAccounts.jsp: 선택된 파일들에 대해 삭제 요청을 처리함
 */
function handleFileDelete(email, isAdmin) {
   const checkboxes = document.querySelectorAll('.ws-checkbox:checked');
   
   if (checkboxes.length === 0) {
      alert(getTranslatedMsg("JS_handleFileDelete_AlertSelect"));
      return;
   }

   if (!confirm(getTranslatedMsg("JS_handleFileDelete_Confirm"))) {
      return;
   }

   let filenames = [];
   checkboxes.forEach(cb => filenames.push(cb.value));

   const wsMessageBox = document.getElementById('wsMessage');
   
   // 상태 표시 업데이트
   wsMessageBox.innerText = getTranslatedMsg("JS_handleFileDelete_InProgress");
   wsMessageBox.classList.add('active');
   
   const xhr = new XMLHttpRequest();
   xhr.open("POST", "fileDelete.go", true);
   xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
   xhr.onreadystatechange = function() {
      if (xhr.readyState === 4 && xhr.status === 200) {
         if (isAdmin)
            loadContent("asyncManageUserAccounts.jsp", email);
         else
            loadContent('asyncManageMyFiles.jsp', email); 
      } else {
         // 서버가 보내준 상세 에러 메시지가 있다면 wsMessageCode cookie, responseText, statusText의 순서대로 출력해 줌.
         let errMsg = findCookieValue("wsMessageCode");
         if (errMsg == null) {
            errMsg = xhr.responseText || xhr.statusText;
         }
                  
         wsMessageBox.innerText = getTranslatedMsg("JS_handleFileDelete_Failure") + errMsg;
         wsMessageBox.style.color = "#ff4d4f";
                      
         // 로그에 상세 정보 남기기 (디버깅용)
         console.error("Upload wsMessageCode Cookie:", findCookieValue("wsMessageCode"));
         console.error("Upload Error Status:", xhr.status);
         console.error("Response:", xhr.responseText);
      }
   };
   
   // 네트워크 에러 처리
   xhr.onerror = function() {
      alert(getTranslatedMsg("JS_handleFileDelete_ConnectionFailure"));
      wsMessageBox.innerText = getTranslatedMsg("JS_handleFileDelete_ConnectionFailure");
   };
   
   xhr.send("email=" + encodeURIComponent(email) + "&files=" + encodeURIComponent(filenames.join(":")));
}

/**
 * asyncManageMyFiles.jsp: 여러 개의 파일을 서버로 업로드 한다.
 */
function handleFileUpload(event, email) {   
   event.preventDefault(); // 폼 제출 시 페이지 새로고침 방지

   const form = document.getElementById('uploadForm');
   const formData = new FormData(form);  // 파일 데이터를 포함한 FormData 객체 생성
   const wsMessageBox = document.getElementById('wsMessage');

   // 상태 표시 업데이트
   wsMessageBox.innerText = getTranslatedMsg("JS_handleFileUpload_InProgress");
   wsMessageBox.classList.add('active');

   const xhr = new XMLHttpRequest();
    
   // 서블릿 주소 설정 (POST 방식)
   xhr.open("POST", "upload.go", true);

   // 업로드 완료 시 이벤트 처리
   xhr.onload = function() {
      if (xhr.status === 200) {
         alert(getTranslatedMsg("JS_handleFileUpload_Finished"));
         
         // 성공 시 다시 처음 화면(파일 목록 등)으로 돌아가는 함수 호출
         loadContent('asyncManageMyFiles.jsp', email); 
      } else {
         // 서버가 보내준 상세 에러 메시지가 있다면 wsMessageCode cookie, responseText, statusText의 순서대로 출력해 줌.
         let errMsg = findCookieValue("wsMessageCode");
         if (errMsg == null) {
            errMsg = xhr.responseText || xhr.statusText;
         }
         
         wsMessageBox.innerText = getTranslatedMsg("JS_handleFileUpload_Failure") + errMsg;
         wsMessageBox.style.color = "#ff4d4f";
             
         // 로그에 상세 정보 남기기 (디버깅용)
         console.error("Upload wsMessageCode Cookie:", findCookieValue("wsMessageCode"));
         console.error("Upload Error Status:", xhr.status);
         console.error("Response:", xhr.responseText);
      }
   };

   // 네트워크 에러 처리
   xhr.onerror = function() {
      alert(getTranslatedMsg("JS_handleFileUpload_ConnectionFailure"));
      wsMessageBox.innerText = getTranslatedMsg("JS_handleFileUpload_ConnectionFailure");
   };

   // 전송 시작
   xhr.send(formData);
}

/**
 * asyncUpdateAccount.jsp: 사용자의 계정 정보를 갱신한다.
 */
function handleAccountUpdate(email) {
   const form = document.getElementById('updateForm');
   
   if (!validateBirthDate(form.birthdate.value)) {
      alert(getTranslatedMsg("JS_handleAccountUpdate_InvalidDoB"));
      form.birthdate.select();
      return;
   }
   
   if (form.password.value != "" && !validatePassword(form.password.value)) {
      alert(getTranslatedMsg("JS_handleAccountUpdate_InvalidPassword"));
      form.password.select();
      return;
   }
      
   if(form.password2.value != "" && !validatePassword(form.password2.value)) {
      alert(getTranslatedMsg("JS_handleAccountUpdate_InvalidPassword"));
      form.password2.select();            
      return;
   }
   
   if(form.password.value != form.password2.value) {
      alert(getTranslatedMsg("JS_handleAccountUpdate_DifferentPassword"));
      form.password2.select();
      return;
   }
     
   // 상태 표시 업데이트
   const wsMessageBox = document.getElementById('wsMessage');
   wsMessageBox.innerText = getTranslatedMsg("JS_handleAccountUpdate_InProgress");
   wsMessageBox.classList.add('active');
   
   const xhr = new XMLHttpRequest();
    
   // 서블릿 주소 설정 (POST 방식)
   xhr.open("POST", "accountUpdate.go", true);
   xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
   
   // 업데이트 완료 시 이벤트 처리
   xhr.onload = function() {
      if (xhr.status === 200) {
         alert(getTranslatedMsg("JS_handleAccountUpdate_Finished"));
         
         // 성공 시 다시 처음 화면(계정 정보 조회)으로 돌아가는 함수 호출
         loadContent('asyncUpdateAccount.jsp', email);
      } else {
         // 서버가 보내준 상세 에러 메시지가 있다면 wsMessageCode cookie, responseText, statusText의 순서대로 출력해 줌.
         let errMsg = findCookieValue("wsMessageCode");
         if (errMsg == null) {
            errMsg = xhr.responseText || xhr.statusText;
         }

         wsMessageBox.innerText = getTranslatedMsg("JS_handleAccountUpdate_Failure") + errMsg;
         wsMessageBox.style.color = "#ff4d4f";
             
         // 로그에 상세 정보 남기기 (디버깅용)
         console.error("Upload wsMessageCode Cookie:", findCookieValue("wsMessageCode"));
         console.error("Upload Error Status:", xhr.status);
         console.error("Response:", xhr.responseText);
      }
   };

   // 네트워크 에러 처리
   xhr.onerror = function() {
      alert(getTranslatedMsg("JS_handleAccountUpdate_ConnectionFailure"));
      wsMessageBox.innerText = getTranslatedMsg("JS_handleAccountUpdate_ConnectionFailure");
   };   
   
   // 전송 시작
   const formData = new FormData(form);  // 대상 form의 FormData 객체 생성
   const params = new URLSearchParams(formData).toString();  // 빈 parameter를 ""로 보내게 된다!!!!
       
   xhr.send(params);
}

/**
 * asyncUnregister.jsp: 전달된 email 계정을 삭제한다.
 */
function handleUnregister(email) {
   const form = document.getElementById('unregisterForm');

   if (!validatePassword(form.password.value)) {
      alert(getTranslatedMsg("JS_handleUnregister_InvalidPassword"));
      form.password.select();
      return;
   }
      
   if(!validatePassword(form.password2.value)) {
      alert(getTranslatedMsg("JS_handleUnregister_InvalidPassword"));
      form.password2.select();            
      return;
   }

   if(form.password.value != form.password2.value) {
      alert(getTranslatedMsg("JS_handleUnregister_DifferentPassword"));
      form.password2.select();
      return;
   }

   if (!confirm(getTranslatedMsg("JS_handleUnregister_Confirm"))) {
      return;
   }

   // 상태 표시 업데이트
   const wsMessageBox = document.getElementById('wsMessage');
   wsMessageBox.innerText = getTranslatedMsg("JS_handleUnregister_InProgress");
   wsMessageBox.classList.add('active');
   
   const xhr = new XMLHttpRequest();
   xhr.open("POST", "unregister.go", true);
   xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
   
   xhr.onreadystatechange = function() {
      if (xhr.readyState === 4 && xhr.status === 200) {
         alert(getTranslatedMsg("JS_handleUnregister_Finished"));

         // 성공 시 'index.html' 페이지로 이동시킨다.
         window.location.replace("index.html");
      } else {
         // 서버가 보내준 상세 에러 메시지가 있다면 wsMessageCode cookie, responseText, statusText의 순서대로 출력해 줌.
         let errMsg = findCookieValue("wsMessageCode");
         if (errMsg == null) {
            errMsg = xhr.responseText || xhr.statusText;
         }

         wsMessageBox.innerText = getTranslatedMsg("JS_handleUnregister_Failure") + errMsg;
         wsMessageBox.style.color = "#ff4d4f";
                   
         // 로그에 상세 정보 남기기 (디버깅용)
         console.error("Upload wsMessageCode Cookie:", findCookieValue("wsMessageCode"));
         console.error("Upload Error Status:", xhr.status);
         console.error("Response:", xhr.responseText);
      }
   };

   // 네트워크 에러 처리
   xhr.onerror = function() {
      alert(getTranslatedMsg("JS_handleUnregister_ConnectionFailure"));
      wsMessageBox.innerText = getTranslatedMsg("JS_handleUnregister_ConnectionFailure");      
   };   

   // 전송 시작
   const formData = new FormData(form);  // 대상 form의 FormData 객체 생성
   const params = new URLSearchParams(formData).toString();  // 빈 parameter를 ""로 보내게 된다!!!!
       
   xhr.send(params);
}

/**
 * asyncManageUserAccounts.jsp: 전달된 email 계정의 상태와 비밀번호를 재설정한다.
 */
function handleAccountReset(email) {  
   const form = document.getElementById('updateForm');
   
   if (!validateUserStatus(form.userStatus.value)) {
      alert(getTranslatedMsg("JS_handleAccountReset_InvalidUserStatus"));
      form.userStatus.select();
      return;
   }

   if (form.password.value != "" && !validatePassword(form.password.value)) {
      alert(getTranslatedMsg("JS_handleAccountReset_InvalidPassword"));
      form.password.select();
      return;
   }
     
   // 상태 표시 업데이트
   const wsMessageBox = document.getElementById('wsMessage');
   wsMessageBox.innerText = getTranslatedMsg("JS_handleAccountReset_InProgress");
   wsMessageBox.classList.add('active');

   const xhr = new XMLHttpRequest();
    
   // 서블릿 주소 설정 (POST 방식)
   xhr.open("POST", "accountReset.go", true);
   xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");

   // 업데이트 완료 시 이벤트 처리
   xhr.onload = function() {
      if (xhr.status === 200) {
         alert(getTranslatedMsg("JS_handleAccountReset_Finished"));
         
         // 성공 시 다시 처음 화면으로 돌아가는 함수 호출
         loadContent('asyncManageUserAccounts.jsp', email);
      } else {
         // 서버가 보내준 상세 에러 메시지가 있다면 wsMessageCode cookie, responseText, statusText의 순서대로 출력해 줌.
         let errMsg = findCookieValue("wsMessageCode");
         if (errMsg == null) {
            errMsg = xhr.responseText || xhr.statusText;
         }

         wsMessageBox.innerText = getTranslatedMsg("JS_handleAccountReset_Failure") + errMsg;
         wsMessageBox.style.color = "#ff4d4f";
             
         // 로그에 상세 정보 남기기 (디버깅용)
         console.error("Upload wsMessageCode Cookie:", findCookieValue("wsMessageCode"));
         console.error("Upload Error Status:", xhr.status);
         console.error("Response:", xhr.responseText);
      }
   };

   // 네트워크 에러 처리
   xhr.onerror = function() {
      alert(getTranslatedMsg("JS_handleAccountReset_ConnectionFailure"));
      wsMessageBox.innerText = getTranslatedMsg("JS_handleAccountReset_ConnectionFailure");
   };   

   // 전송 시작
   const formData = new FormData(form);  // 대상 form의 FormData 객체 생성
   const params = new URLSearchParams(formData).toString();  // 빈 parameter를 ""로 보내게 된다!!!!
       
   xhr.send(params);   
}

/**
 * mainAdminMode.jsp: 체크된 사용자 계정들을 삭제한 후 현재 페이지를 reload.
 */
function deleteUsersAndReload() {
   const checkboxes = document.querySelectorAll('.ws-checkbox:checked');
   if (checkboxes.length === 0) {
      alert(getTranslatedMsg("JS_deleteUsersAndReload_Alert"));
      return;
   }

   if (!confirm(getTranslatedMsg("JS_deleteUsersAndReload_Confirm"))) {
      return;
   }

   // 상태 표시 업데이트
   const wsMessageBox = document.getElementById('warningBox');
   wsMessageBox.innerText = getTranslatedMsg("JS_deleteUsersAndReload_InProgress");
   wsMessageBox.classList.add('active');
   
   let emails = [];
   checkboxes.forEach(cb => emails.push(cb.value));

   const xhr = new XMLHttpRequest();
   xhr.open("POST", "deleteUsers.go", true);
   xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
   xhr.onreadystatechange = function() {
      if (xhr.readyState === 4 && xhr.status === 200) {
         location.reload();    // 현재 페이지(mainAdminMode.jsp)를 reload함.
      } else {
         // 서버가 보내준 상세 에러 메시지가 있다면 wsMessageCode cookie, responseText, statusText의 순서대로 출력해 줌.
         let errMsg = findCookieValue("wsMessageCode");
         if (errMsg == null) {
            errMsg = xhr.responseText || xhr.statusText;
         }

         wsMessageBox.innerText = getTranslatedMsg("JS_deleteUsersAndReload_Failure") + errMsg;
         wsMessageBox.style.color = "#ff4d4f";
                   
         // 로그에 상세 정보 남기기 (디버깅용)
         console.error("Upload wsMessageCode Cookie:", findCookieValue("wsMessageCode"));
         console.error("Upload Error Status:", xhr.status);
         console.error("Response:", xhr.responseText);
      }
   };
   
   xhr.send("emails=" + encodeURIComponent(emails.join(":")));
}
