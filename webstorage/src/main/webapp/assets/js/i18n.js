const translations = {
   "ko": {
      // 공통 에러: WebStorageServlet.java, mainUserMode.jsp와 mainAdminMode.jsp의 서버쪽 Scriptlet 생성 에러 메시지.
      "WebStorage0": "Web Storage 서비스가 정상적으로 동작하고 있습니다.",
      "WebStorage1": "Web Storage Service에 알 수 없는 에러가 발생하였습니다.",
      "WebStorage2": "Account File의 갱신에 실패하였습니다.",
      "WebStorage4": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      
      // index.html 페이지
      "indexTitle": "webstorage.com",      
      "indexMain": "Web Storage 서비스",
      "indexRegisterLink": "회원 가입",
      "indexLoginLink": "로그인",
      "indexSendFileLink": "파일 전송",
      "indexReceiveFileLink": "파일 수신",
      
      // register.jsp 페이지
      "registerTitle": "Web Storage 사용자 등록",
      "registerMain": "나의 Web Storage 생성하기",
      "registerLegend": "계정 기본 정보",
      "registerEmailLabel": "이메일 ID",
      "registerFullnameLabel": "성명",
      "registerDoBLabel": "생년월일",
      "registerPWLabel": "비밀번호",
      "registerPW2Label": "비밀번호 확인",
      "registerSubmit": "가입하기",
      "registerReset": "입력삭제",
      
      // Register.java 서블릿
      "UserRegister0": "사용자 등록 작업이 정상적으로 처리되었습니다. 이제 로그인을 진행하세요.",
      "UserRegister1": "이미 사용중인 사용자 계정입니다.",
      "UserRegister2": "유효하지 않은 사용자 이메일입니다.",
      "UserRegister4": "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다.",
      "UserRegister8": "입력된 두 비밀번호가 일치하지 않습니다.",
      "UserRegister16": "유효하지 않은 생년월일 값입니다.",
      "UserRegister32": "유효하지 않은 성명입니다. 세미콜론(;)은 허용되지 않습니다.",
      
      // login.jsp 페이지   
      "loginTitle": "Web Storage 사용자 로그인",
      "loginMain": "Web Storage 서비스 들어가기",
      "loginLegend": "계정 정보",
      "loginEmailLabel": "이메일 ID",
      "loginPWLabel": "비밀번호",
      "loginRememberLabel": "아이디 저장",
      "loginSubmit": "로그인",
      "loginReset": "입력 삭제",
      
      // HandleLogin.java 서블릿
      "UserLogin0": "사용자 로그인 작업이 정상적으로 처리되었습니다.",
      "UserLogin1": "유효하지 않은 사용자 이메일입니다.",
      "UserLogin2": "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다.",
      "UserLogin4": "아이디 또는 비밀번호가 일치하지 않거나, 보안 정책에 의해 로그인이 제한되었습니다.",
      
      // HandleLogout.java 서블릿
      "UserLogout0": "사용자 로그아웃 작업이 정상적으로 처리되었습니다.",
      "UserLogout1": "유효하지 않은 사용자 이메일입니다.",
      "UserLogout2": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      "UserLogout4": "유효한 로그인 세션이 발견되지 않거나 세션에 접근할 수 없습니다.",
      
      // mainUserMode.jsp 페이지
      "mainUserTitle": "Web Storage 서비스 메인",
      "mainUserMode": "사용자 모드: ",
      "mainUserAdminMode": "🛡️ 관리자 모드",
      "mainUserRestart": "🔄 서버 재시작",
      "mainUserShutdown": "⏻ 서버 종료",
      "mainUserMessages": "✉️ 메시지 확인",
      "mainUserSettings": "⚙️ 설정",
      "mainUserLogout": "🚪 로그아웃",
      "mainUserMenus": "📋 서비스 항목",
      "mainUserBrowse": "📂 파일 보기",
      "mainUserManage": "✨ 파일 관리하기",
      "mainUserAccount": "👤 계정 정보",
      "mainUserUnregister": "❌ 회원 탈퇴",
      "mainUserWarning": "주의: 관리자 작업 시 주의하세요.",
      "mainUserDownload": "📥 파일 다운 받기",
      "mainUserContent": "서비스 항목을 클릭하면, 내용이 여기에 표시됩니다.",
      
      // mainAdminMode.jsp 페이지
      "mainAdminTitle": "Web Storage 서비스 메인",
      "mainAdminMode": "관리자 모드: ", 
      "mainAdminUserMode": "👤 사용자 모드",
      "mainAdminRestart": "🔄 서버 재시작",
      "mainAdminShutdown": "⏻ 서버 종료",
      "mainAdminLogout": "🚪 로그아웃",
      "mainAdminUserAccounts": "👤 사용자 계정",
      "mainAdminAccount": "계정",
      "mainAdminLogin": "상태",
      "mainAdminWarning": "주의: 관리자 작업 시 주의하세요.",
      "mainAdminDelete": "계정 삭제",
      "mainAdminSettings": "⚙️ 계정 설정",
      "mainAdminContent": "사용자 계정을 클릭하면, 여기에 계정 설정이 표시됩니다.",
      "mainAdminMessage": "사용자가 로그인한 상태일 경우, 계정을 재설정할 수 없습니다.",
      "mainAdminDeleteFiles": "🗑️ 파일 삭제하기",
      "mainAdminDeleteFilesMessage": "사용자 계정을 클릭하면, 여기에 사용자의 파일 목록이 표시됩니다.",
      
      // asyncAccessMyFiles.jsp 페이지
      "asyncAccessFiles": "📥 파일 다운 받기",
      "asyncAccessFilename": "파일명",
      "asyncAccessSize": "크기",
      "asyncAccessMessage": "파일명을 클릭하면, 개별 파일이 다운로드 됩니다.",
      "asyncAccessNoFiles": "등록된 파일이 없습니다.",
      "asyncAccessDownload": "파일 받기",
      "asyncAccessReset": "선택 취소",
      
      // SimpleDownload.java 서블릿      
      "SimpleDownload0": "파일 다운로드가 정상적으로 처리되었습니다.",
      "SimpleDownload1": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      "SimpleDownload2": "파일 파라메터가 없거나 유효하지 않은 파일입니다.",
      
      // FileDownload.java 서블릿
      "FileDownload0": "파일 다운로드가 정상적으로 처리되었습니다.",
      "FileDownload1": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      "FileDownload2": "파일 목록이 없거나 유효한 값이 전달되지 않았습니다.",
      "FileDownload4": "유효하지 않은 사용자 이메일입니다.",
      "FileDownload8": "서버 계정 정책에 따라 접근이 허용되지 않습니다.",
      
      // FileDelete.java 서블릿
      "FileDelete0": "파일 삭제가 성공적으로 처리되었습니다.",
      "FileDelete1": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      "FileDelete2": "파일 목록이 없거나 유효한 값이 전달되지 않았습니다.",
      "FileDelete4": "유효하지 않은 사용자 이메일입니다.",
      "FileDelete8": "서버 계정 정책에 따라 접근이 허용되지 않습니다.",
      
      // FileUpload.java 서블릿
      "FileUpload0": "파일 업로드가 성공적으로 처리되었습니다.",
      "FileUpload1": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      
      // asyncUpdateAccount.jsp 페이지
      "asyncUpdateAccountMain": "👤 계정 정보 변경하기",
      "asyncUpdateAccountEmail": "이메일 ID (읽기 전용)",
      "asyncUpdateAccountFullname": "성명",
      "asyncUpdateAccountDoB": "생년월일",
      "asyncUpdateAccountPassword": "새 비밀번호 (변경 시 입력)",
      "asyncUpdateAccountPassword2": "새 비밀번호 확인",
      "asyncUpdateAccountRegDT": "회원 가입 일시 (읽기 전용)",
      "asyncUpdateAccountMessage": "계정의 기본 정보를 변경할 수 있습니다.",
      "asyncUpdateAccountSubmit": "정보 변경",
      "asyncUpdateAccountReset": "입력 취소",
      
      // AccountUpdate.java 서블릿
      "UserUpdate0": "사용자 정보가 성공적으로 갱신되었습니다.",
      "UserUpdate1": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      "UserUpdate2": "유효하지 않은 사용자 이메일입니다.",
      "UserUpdate4": "유효하지 않은 성명입니다.",
      "UserUpdate8": "유효하지 않은 생년월일 값입니다.",
      "UserUpdate16": "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다.",
      "UserUpdate32": "입력된 두 비밀번호가 일치하지 않습니다.",
      "UserUpdate64": "서버 계정 정책에 따라 접근이 허용되지 않습니다.",
      
      // AccountReset.java 서블릿
      "UserReset0": "사용자 정보가 성공적으로 재설정되었습니다.",
      "UserReset1": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      "UserReset2": "유효하지 않은 사용자 이메일입니다.",
      "UserReset4": "유효하지 않은 계정 상태입니다. 'R|N|B|D' 값 중의 하나만 허용됩니다.",
      "UserReset8": "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다.",
      "UserReset16": "서버 계정 정책에 따라 접근이 허용되지 않습니다.",
      "UserReset32": "사용자가 로그인 중이라 재설정이 허용되지 않습니다.",
      
      // DeleteUsers.java 서블릿
      "UserDelete0": "사용자 계정의 일괄 삭제가 정상적으로 처리되었습니다.",
      "UserDelete1": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      
      // asyncManageMyFiles.jsp 페이지
      "asyncManageFiles": "📤 파일 업로드하기",
      "asyncManageChoose": "업로드할 파일들을 선택해 주세요.",
      "asyncManageUploadSubmit": "파일 업로드",
      "asyncManageUploadReset": "선택 취소",
      "asyncManageMessage": "업로드 가능한 최대 파일 크기는 서버 설정에 따릅니다.",
      "asyncManageDeleteRename": "🗑️ 파일 삭제하기 | 📝 파일명 변경하기",
      "asyncManageFilename": "파일명",
      "asyncManageSize": "크기",
      "asyncManageNoFiles": "등록된 파일이 없습니다.",
      "asyncManageDeleteSubmit": "파일 삭제",
      "asyncManageDeleteReset": "선택 취소",
      
      // asyncManageUserAccounts.jsp 페이지
      "asyncManageAccountSettings": "⚙️ 계정 설정",
      "asyncManageAccountEmail": "이메일 ID (읽기 전용)",
      "asyncManageAccountFullname": "성명 (읽기 전용)",
      "asyncManageAccountDoB": "생년월일 (읽기 전용)",
      "asyncManageAccountStatus": "계정 상태",
      "asyncManageAccountPassword": "새 비밀번호 (재설정 시 입력)",
      "asyncManageAccountRegDT": "회원 가입 일시 (읽기 전용)",
      "asyncManageAccountSubmit": "계정 설정",
      "asyncManageAccountReset": "입력 취소",
      "asyncManageAccountMessage": "사용자가 로그인한 상태일 경우, 계정을 재설정할 수 없습니다.",
      "asyncManageAccountDeleteFiles": "🗑️ 파일 삭제하기",
      "asyncManageAccountFilename": "파일명",
      "asyncManageAccountSize": "크기",
      "asyncManageAccountNoFiles": "등록된 파일이 없습니다.",
      "asyncManageAccountDeleteSubmit": "파일 삭제",
      "asyncManageAccountDeleteReset": "선택 취소",
      
      // asyncUnregister.jsp 페이지
      "asyncUnregisterMain": "❌ 가입 취소하기",
      "asyncUnregisterFullname": "성명",
      "asyncUnregisterPassword": "비밀번호",
      "asyncUnregisterPassword2": "비밀번호 확인",
      "asyncUnregisterMessage": "계정을 탈퇴하면, 업로드된 모든 파일들이 함께 삭제됩니다.",
      "asyncUnregisterSubmit": "계정 삭제",
      "asyncUnregisterReset": "입력 취소",
      
      // Unregister.java 서블릿
      "UserUnregister0": "사용자 계정 삭제가 정상적으로 처리되었습니다.",
      "UserUnregister1": "로그인 상태가 아니거나 유효한 접근이 아닙니다.",
      "UserUnregister2": "유효하지 않은 사용자 이메일입니다.",
      "UserUnregister4": "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다.",
      "UserUnregister8": "입력된 두 비밀번호가 일치하지 않습니다.",
      "UserUnregister16": "서버 계정 정책에 따라 접근이 허용되지 않습니다.",
     
      // 모든 Javascript 함수 내부의 메시지 localization을 위한 항목
      "JS_handleFileDownload_Alert": "다운받을 파일들을 선택하세요.",
      "JS_handleFileDownload_InProgress": "파일 다운로드 중...",
      "JS_handleFileDownload_Finished": "다운로드 완료",
      "JS_handleFileDownload_OriginalMessage": "파일명을 클릭하면, 개별 파일이 다운로드 됩니다.",
      "JS_handleFileDownload_NetworkError": "시간 초과 또는 네트워크 오류 발생", 
      
      "JS_handleFileDelete_AlertSelect": "삭제할 파일을 선택하세요.",
      "JS_handleFileDelete_Confirm": "선택한 파일을 삭제하시겠습니까?",
      "JS_handleFileDelete_InProgress": "파일 삭제 중...", 
      "JS_handleFileDelete_Failure": "❌ 파일 삭제 실패: ",
      "JS_handleFileDelete_ConnectionFailure": "서버 연결에 실패했습니다.",
      
      "JS_handleFileUpload_InProgress": "업로드 중...",
      "JS_handleFileUpload_Finished": "파일이 성공적으로 업로드되었습니다.",
      "JS_handleFileUpload_Failure": "❌ 업로드 실패: ",
      "JS_handleFileUpload_ConnectionFailure": "서버 연결에 실패했습니다.",
      
      "JS_handleAccountUpdate_InvalidDoB": "생년월일이 유효한 값이 아닙니다.",
      "JS_handleAccountUpdate_InvalidPassword": "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다.",
      "JS_handleAccountUpdate_DifferentPassword": "입력된 두 비밀번호가 일치하지 않습니다.",
      "JS_handleAccountUpdate_InProgress": "업데이트 중...",
      "JS_handleAccountUpdate_Finished": "계정 정보가 성공적으로 수정되었습니다.",
      "JS_handleAccountUpdate_Failure": "❌ 업데이트 실패: ",
      "JS_handleAccountUpdate_ConnectionFailure": "서버 연결에 실패했습니다.",
      
      "JS_handleUnregister_InvalidPassword": "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다.",
      "JS_handleUnregister_DifferentPassword": "입력된 두 비밀번호가 일치하지 않습니다.",
      "JS_handleUnregister_Confirm": "업로드한 모든 파일이 삭제됩니다. 정말로 계정을 탈퇴하시겠습니까?",
      "JS_handleUnregister_InProgress": "계정 삭제 중...",
      "JS_handleUnregister_Finished": "계정이 삭제되었습니다.",
      "JS_handleUnregister_Failure": "❌ 계정 삭제 실패: ",
      "JS_handleUnregister_ConnectionFailure": "서버 연결에 실패했습니다.",
      
      "JS_handleAccountReset_InvalidUserStatus": "사용자 계정 상태가 유효하지 않습니다. 오직 'R', 'N', 'B', 'D' 값만 허용됩니다.",
      "JS_handleAccountReset_InvalidPassword": "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다.",
      "JS_handleAccountReset_InProgress": "재설정 중...",
      "JS_handleAccountReset_Finished": "계정 정보가 성공적으로 재설정되었습니다.",
      "JS_handleAccountReset_Failure": "❌ 재설정 실패: ",
      "JS_handleAccountReset_ConnectionFailure": "서버 연결에 실패했습니다.", 
      
      "JS_deleteUsersAndReload_Alert": "삭제할 (로그인하지 않은) 일반 사용자 계정을 선택하세요.",
      "JS_deleteUsersAndReload_Confirm": "선택한 사용자를 삭제하시겠습니까?",
      "JS_deleteUsersAndReload_InProgress": "계정 삭제 중...",
      "JS_deleteUsersAndReload_Failure": "❌ 계정 삭제 실패: ",
   },
   "en": {
      // 공통 에러: WebStorageServlet.java, mainUserMode.jsp와 mainAdminMode.jsp의 서버쪽 Scriptlet 생성 에러 메시지.
      "WebStorage0": "The Web Storage service is operating normally.",
      "WebStorage1": "An unknown error has occurred in the Web Storage service.",
      "WebStorage2": "Failed to update the account file.",
      "WebStorage4": "You are either not logged in or this is an unauthorized access attempt.",

      // index.html 페이지                      
      "indexTitle": "webstorage.com",        
      "indexMain": "Web Storage Service",
      "indexRegisterLink": "Register",
      "indexLoginLink": "Login",
      "indexSendFileLink": "Send File",
      "indexReceiveFileLink": "Receive File",
      
      // register.jsp 페이지
      "registerTitle": "Web Storage User Registration",
      "registerMain": "Create Your Web Storage",
      "registerLegend": "Account Basic Information",
      "registerEmailLabel": "Email ID",
      "registerFullnameLabel": "Full Name",
      "registerDoBLabel": "Date of Birth",
      "registerPWLabel": "Password",      
      "registerPW2Label": "Confirm Password",
      "registerSubmit": "Register",
      "registerReset": "Clear All",
      
      // Register.java 서블릿
      "UserRegister0": "User registration has been completed successfully. You may now proceed to log in.",
      "UserRegister1": "This user account is already in use.",
      "UserRegister2": "The email address provided is invalid.",
      "UserRegister4": "Passwords must be at least 8 characters long and include uppercase/lowercase letters, numbers, and special characters.",
      "UserRegister8": "The two passwords entered do not match.",
      "UserRegister16": "The date of birth provided is invalid.",
      "UserRegister32": "Invalid name. Semicolons (;) are not allowed.",

      // login.jsp 페이지        
      "loginTitle": "Web Storage User Login",
      "loginMain": "Enter Web Storage Service",
      "loginLegend": "Account Information",
      "loginEmailLabel": "Email ID",
      "loginPWLabel": "Password",
      "loginRememberLabel": "Stay signed in",
      "loginSubmit": "Login",
      "loginReset": "Clear All",
      
      // HandleLogin.java 서블릿
      "UserLogin0": "Login has been processed successfully.",
      "UserLogin1": "Invalid email address format.",
      "UserLogin2": "Passwords must be at least 8 characters long and include uppercase, lowercase, numbers, and symbols.",
      "UserLogin4": "Invalid ID or password, or login has been restricted due to security policy.",
      
      // HandleLogout.java 서블릿
      "UserLogout0": "You have been logged out successfully.",
      "UserLogout1": "The email address provided is invalid.",
      "UserLogout2": "You are either not logged in or this is an unauthorized access attempt.",
      "UserLogout4": "No valid login session was found, or the session is inaccessible.",

      // mainUserMode.jsp 페이지      
      "mainUserTitle": "Web Storage Service Main",
      "mainUserMode": "User Mode: ",
      "mainUserAdminMode": "🛡️ Admin Mode",
      "mainUserRestart": "🔄 Restart Server",
      "mainUserShutdown": "⏻ Shutdown Server",
      "mainUserMessages": "✉️ Messages",
      "mainUserSettings": "⚙️ Settings",
      "mainUserLogout": "🚪 Logout",
      "mainUserMenus": "📋 Service Menu",
      "mainUserBrowse": "📂 Browse Files",
      "mainUserManage": "✨ Manage Files",
      "mainUserAccount": "👤 Account Info",
      "mainUserUnregister": "❌ Close Account",
      "mainUserWarning": "Warning: Please proceed with caution during administrative tasks.",
      "mainUserDownload": "📥 Download Files",
      "mainUserContent": "Select a menu item to display its content here.",
      
      // mainAdminMode.jsp 페이지
      "mainAdminTitle": "Web Storage Admin Main",
      "mainAdminMode": "Admin Mode: ", 
      "mainAdminUserMode": "👤 User Mode",
      "mainAdminRestart": "🔄 Restart Server",
      "mainAdminShutdown": "⏻ Shutdown Server",
      "mainAdminLogout": "🚪 Logout",
      "mainAdminUserAccounts": "👤 User Accounts",
      "mainAdminAccount": "Account",
      "mainAdminLogin": "In",
      "mainAdminWarning": "Warning: Please proceed with caution during administrative tasks.",
      "mainAdminDelete": "Delete Account",
      "mainAdminSettings": "⚙️ Account Settings",
      "mainAdminContent": "Click a user account to display settings here.",
      "mainAdminMessage": "Accounts cannot be reset while the user is logged in.",
      "mainAdminDeleteFiles": "🗑️ Delete Files",
      "mainAdminDeleteFilesMessage": "Click a user account to view their file list here.",
      
      // asyncAccessMyFiles.jsp 페이지      
      "asyncAccessFiles": "📥 Download Files",
      "asyncAccessFilename": "File Name",
      "asyncAccessSize": "Size",
      "asyncAccessMessage": "Click on a file name to download the individual file.",
      "asyncAccessNoFiles": "No files have been registered.",
      "asyncAccessDownload": "File Download",
      "asyncAccessReset": "Cancel Selection",
      
      // SimpleDownload.java 서블릿
      "SimpleDownload0": "The file download has been processed successfully.",
      "SimpleDownload1": "You are either not logged in or this is an unauthorized access attempt.",
      "SimpleDownload2": "The file parameter is missing or the file is invalid.",
      
      // TODO: FileDownload.java 서블릿
      "FileDownload0": "The file download has been processed successfully.",
      "FileDownload1": "You are either not logged in or this is an unauthorized access attempt.",
      "FileDownload2": "The file list is missing or invalid values were provided.",
      "FileDownload4": "The email address provided is invalid.",
      "FileDownload8": "Access is denied according to the server's account policy.",   

      // FileDelete.java 서블릿
      "FileDelete0": "The file deletion has been processed successfully.",
      "FileDelete1": "You are not logged in or do not have valid access permissions.",
      "FileDelete2": "The file list is missing or invalid values were provided.",
      "FileDelete4": "The provided user email is invalid.",
      "FileDelete8": "Access is denied according to the server account policy.",
              
      // FileUpload.java 서블릿
      "FileUpload0": "The file upload has been completed successfully.",
      "FileUpload1": "You are either not logged in or this is an unauthorized access attempt.",
        
      // asyncUpdateAccount.jsp 페이지
      "asyncUpdateAccountMain": "👤 Update Account Information",
      "asyncUpdateAccountEmail": "Email ID (Read-only)",
      "asyncUpdateAccountFullname": "Full Name",
      "asyncUpdateAccountDoB": "Date of Birth",
      "asyncUpdateAccountPassword": "New Password (Leave blank if not changing)",
      "asyncUpdateAccountPassword2": "Confirm New Password",
      "asyncUpdateAccountRegDT": "Registration Date (Read-only)",
      "asyncUpdateAccountMessage": "You can update your basic account information here.",
      "asyncUpdateAccountSubmit": "Save Changes",
      "asyncUpdateAccountReset": "Cancel Changes",
      
      // AccountUpdate.java 서블릿
      "UserUpdate0": "User information has been updated successfully.",
      "UserUpdate1": "You are either not logged in or this is an unauthorized access attempt.",
      "UserUpdate2": "The email address provided is invalid.",
      "UserUpdate4": "The name provided is invalid.",
      "UserUpdate8": "The date of birth provided is invalid.",
      "UserUpdate16": "Passwords must be at least 8 characters long and include uppercase/lowercase letters, numbers, and special characters.",
      "UserUpdate32": "The two passwords entered do not match.",
      "UserUpdate64": "Access is denied according to the server's account policy.",
      
      // AccountReset.java 서블릿
      "UserReset0": "User information has been reset successfully.",
      "UserReset1": "You are either not logged in or this is an unauthorized access attempt.",
      "UserReset2": "The email address provided is invalid.",
      "UserReset4": "Invalid account status. Only one of the following values is allowed: 'R|N|B|D'.",
      "UserReset8": "Passwords must be at least 8 characters long and include uppercase/lowercase letters, numbers, and special characters.",
      "UserReset16": "Access is denied according to the server's account policy.",
      "UserReset32": "Reset is not allowed because the user is currently logged in.",
      
      // DeleteUsers.java 서블릿
      "UserDelete0": "The bulk deletion of user accounts has been processed successfully.",
      "UserDelete1": "You are either not logged in or this is an unauthorized access attempt.",
      
      // asyncManageMyFiles.jsp 페이지
      "asyncManageFiles": "📤 Upload Files",
      "asyncManageChoose": "Please select the files you wish to upload.",
      "asyncManageUploadSubmit": "File Upload",
      "asyncManageUploadReset": "Cancel Selection",
      "asyncManageMessage": "The maximum upload size is determined by server settings.",
      "asyncManageDeleteRename": "🗑️ Delete Files | 📝 Rename Files",
      "asyncManageFilename": "File Name",
      "asyncManageSize": "Size",
      "asyncManageNoFiles": "No files have been registered.",
      "asyncManageDeleteSubmit": "Delete Files",
      "asyncManageDeleteReset": "Cancel Selection",
      
      // asyncManageUserAccounts.jsp 페이지
      "asyncManageAccountSettings": "⚙️ Account Settings",
      "asyncManageAccountEmail": "Email ID (Read-only)",
      "asyncManageAccountFullname": "Full Name (Read-only)",
      "asyncManageAccountDoB": "Date of Birth (Read-only)",
      "asyncManageAccountStatus": "Account Status",
      "asyncManageAccountPassword": "New Password (Required for reset)",
      "asyncManageAccountRegDT": "Registration Date (Read-only)",
      "asyncManageAccountSubmit": "Update Settings",
      "asyncManageAccountReset": "Cancel Changes",
      "asyncManageAccountMessage": "Accounts cannot be reset while the user is logged in.",
      "asyncManageAccountDeleteFiles": "🗑️ Delete Files",
      "asyncManageAccountFilename": "File Name",
      "asyncManageAccountSize": "Size",
      "asyncManageAccountNoFiles": "No files have been registered.",
      "asyncManageAccountDeleteSubmit": "Delete Files",
      "asyncManageAccountDeleteReset": "Cancel Selection",
      
      // asyncUnregister.jsp 페이지
      "asyncUnregisterMain": "❌ Close Account",
      "asyncUnregisterFullname": "Full Name",
      "asyncUnregisterPassword": "Password",
      "asyncUnregisterPassword2": "Confirm Password",
      "asyncUnregisterMessage": "Warning: Closing your account will permanently delete all uploaded files.",
      "asyncUnregisterSubmit": "Delete Account",
      "asyncUnregisterReset": "Reset Input",
      
      // Unregister.java 서블릿
      "UserUnregister0": "User account has been deleted successfully.",
      "UserUnregister1": "You are either not logged in or this is an unauthorized access attempt.",
      "UserUnregister2": "The email address provided is invalid.",
      "UserUnregister4": "Passwords must be at least 8 characters long and include uppercase/lowercase letters, numbers, and special characters.",
      "UserUnregister8": "The two passwords entered do not match.",
      "UserUnregister16": "Access is denied according to the server's account policy.",
      
      // 모든 Javascript 함수 내부의 메시지 localization을 위한 항목
      "JS_handleFileDownload_Alert": "Please select the files you wish to download.",
      "JS_handleFileDownload_InProgress": "Downloading files...",
      "JS_handleFileDownload_Finished": "Download completed.",
      "JS_handleFileDownload_OriginalMessage": "Click a filename to download the individual file.",
      "JS_handleFileDownload_NetworkError": "Timeout or network error occurred.",
 
      "JS_handleFileDelete_AlertSelect": "Please select the files to delete.",
      "JS_handleFileDelete_Confirm": "Are you sure you want to delete the selected files?",
      "JS_handleFileDelete_InProgress": "Deleting files...", 
      "JS_handleFileDelete_Failure": "❌ Failed to delete files: ",
      "JS_handleFileDelete_ConnectionFailure": "Failed to connect to the server.",
            
      "JS_handleFileUpload_InProgress": "Uploading...",
      "JS_handleFileUpload_Finished": "The file has been uploaded successfully.",
      "JS_handleFileUpload_Failure": "❌ Upload failed: ",
      "JS_handleFileUpload_ConnectionFailure": "Failed to connect to the server.",

      "JS_handleAccountUpdate_InvalidDoB": "The date of birth provided is invalid.",
      "JS_handleAccountUpdate_InvalidPassword": "Password must be at least 8 characters long and include uppercase/lowercase letters, numbers, and special characters.",
      "JS_handleAccountUpdate_DifferentPassword": "The two passwords entered do not match.",
      "JS_handleAccountUpdate_InProgress": "Updating...",
      "JS_handleAccountUpdate_Finished": "Account information has been updated successfully.",
      "JS_handleAccountUpdate_Failure": "❌ Update failed: ",
      "JS_handleAccountUpdate_ConnectionFailure": "Failed to connect to the server.",

      "JS_handleUnregister_InvalidPassword": "Password must be at least 8 characters long and include uppercase/lowercase letters, numbers, and special characters.",
      "JS_handleUnregister_DifferentPassword": "The two passwords entered do not match.",
      "JS_handleUnregister_Confirm": "All uploaded files will be deleted. Are you sure you want to delete your account?",
      "JS_handleUnregister_InProgress": "Deleting account...",
      "JS_handleUnregister_Finished": "The account has been deleted.",
      "JS_handleUnregister_Failure": "❌ Account deletion failed: ",
      "JS_handleUnregister_ConnectionFailure": "Failed to connect to the server.",

      "JS_handleAccountReset_InvalidUserStatus": "Invalid user account status. Only 'R', 'N', 'B', and 'D' values are allowed.",
      "JS_handleAccountReset_InvalidPassword": "Password must be at least 8 characters long and include uppercase/lowercase letters, numbers, and special characters.",
      "JS_handleAccountReset_InProgress": "Resetting...",
      "JS_handleAccountReset_Finished": "Account information has been successfully reset.",
      "JS_handleAccountReset_Failure": "❌ Reset failed: ",
      "JS_handleAccountReset_ConnectionFailure": "Failed to connect to the server.", 

      "JS_deleteUsersAndReload_Alert": "Please select the (non-logged-in) standard user accounts to delete.",
      "JS_deleteUsersAndReload_Confirm": "Are you sure you want to delete the selected users?",
      "JS_deleteUsersAndReload_InProgress": "Deleting accounts...",
      "JS_deleteUsersAndReload_Failure": "❌ Account deletion failed: ",
   }
};

function applyTranslations(lang) {
   document.querySelectorAll('[data-i18n]').forEach(element => {
      const key = element.getAttribute('data-i18n');
      if (translations[lang] && translations[lang][key]) {
         if (element.tagName === 'TITLE') {
            document.title = translations[lang][key];
         } else {
            element.textContent = translations[lang][key];
         }
      }
   });

   document.documentElement.setAttribute('lang', lang);
   localStorage.setItem('preferredLang', lang);

   // 버튼 활성화 상태 업데이트
   document.querySelectorAll('.language-switcher button').forEach(button => {
      button.classList.toggle('active', button.getAttribute('data-lang') === lang);
   });
}

function getTranslatedMsg(key) {
    const lang = localStorage.getItem('preferredLang') || 'ko';
    
    // 코드가 번역 파일에 없으면 코드 자체를 반환하기로 하자.
    return (translations[lang] && translations[lang][key]) ? translations[lang][key] : key;
}

document.addEventListener('DOMContentLoaded', () => {
   const storedLang = localStorage.getItem('preferredLang') || 'ko';
   applyTranslations(storedLang);

   document.querySelectorAll('.language-switcher button').forEach(button => {
      button.addEventListener('click', (event) => {
         applyTranslations(event.target.getAttribute('data-lang'));
      });
   });
});