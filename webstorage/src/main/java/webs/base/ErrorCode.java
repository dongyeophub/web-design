package webs.base;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Web Storage Service 구현에 사용되는 모든 에러 코드를 묶어서 관리하는 enum 클래스.
 */
public enum ErrorCode {
   
   // 공통 에러: WebStorageServlet.java, mainUserMode.jsp와 mainAdminMode.jsp의 서버쪽 Scriptlet 생성 에러 메시지.
   WebStorage_NoError("WebStorage", 0b0, "Web Storage 서비스가 정상적으로 동작하고 있습니다."),
   WebStorage_Unknown("WebStorage", 0b1, "Web Storage Service에 알 수 없는 에러가 발생하였습니다."),
   WebStorage_AccountUpdateFailure("WebStorage", 0b10, "Account File의 갱신에 실패하였습니다."),
   WebStorage_InvalidAccess("WebStorage", 0b100, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
   
   // register.jsp, Register.java
   UserRegister_NoError("UserRegister", 0b0, "사용자 등록 작업이 정상적으로 처리되었습니다."), 
   UserRegister_Duplicated("UserRegister", 0b1, "이미 사용중인 사용자 계정입니다."),
   UserRegister_EmailInvalid("UserRegister", 0b10, "유효하지 않은 사용자 이메일입니다."), 
   UserRegister_PasswordInvalid("UserRegister", 0b100, "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다."),
   UserRegister_PasswordNotMatch("UserRegister", 0b1000, "입력된 두 비밀번호가 일치하지 않습니다."),
   UserRegister_BirthDateInvalid("UserRegister", 0b10000, "유효하지 않은 생년월일 값입니다."),
   UserRegister_FullNameInvalid("UserRegister", 0b100000, "유효하지 않은 성명입니다. 세미콜론(;)은 허용되지 않습니다."),
   
   // login.jsp, HandleLogin.java
   UserLogin_NoError("UserLogin", 0b0, "사용자 로그인 작업이 정상적으로 처리되었습니다."),
   UserLogin_EmailInvalid("UserLogin", 0b1, "유효하지 않은 사용자 이메일입니다."),
   UserLogin_PasswordInvalid("UserLogin", 0b10, "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다."),
   UserLogin_LoginFailure("UserLogin", 0b100, "아이디 또는 비밀번호가 일치하지 않거나, 보안 정책에 의해 로그인이 제한되었습니다."),
   
   // HandleLogout.java
   UserLogout_NoError("UserLogout", 0b0, "사용자 로그아웃 작업이 정상적으로 처리되었습니다."),
   UserLogout_EmailInvalid("UserLogout", 0b1, "유효하지 않은 사용자 이메일입니다."),
   UserLogout_InvalidAccess("UserLogout", 0b10, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
   UserLogout_SessionNotFound("UserLogout", 0b100, "유효한 로그인 세션이 발견되지 않거나 세션에 접근할 수 없습니다."),
   
   // Unregister.java
   UserUnregister_NoError("UserUnregister", 0b0, "사용자 계정 삭제가 정상적으로 처리되었습니다."),
   UserUnregister_InvalidAccess("UserUnregister", 0b1, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
   UserUnregister_EmailInvalid("UserUnregister", 0b10, "유효하지 않은 사용자 이메일입니다."),
   UserUnregister_PasswordInvalid("UserUnregister", 0b100, "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다."),
   UserUnregister_PasswordNotMatch("UserUnregister", 0b1000, "입력된 두 비밀번호가 일치하지 않습니다."),
   UserUnregister_AccessViolation("UserUnregister", 0b10000, "서버 계정 정책에 따라 접근이 허용되지 않습니다."),

   // DeleteUsers.java
   UserDelete_NoError("UserDelete", 0b0, "사용자 계정의 일괄 삭제가 정상적으로 처리되었습니다."),
   UserDelete_InvalidAccess("UserDelete", 0b1, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
      
   // AccountUpdate.java
   UserUpdate_NoError("UserUpdate", 0b0, "사용자 정보가 성공적으로 갱신되었습니다."),
   UserUpdate_InvalidAccess("UserUpdate", 0b1, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
   UserUpdate_EmailInvalid("UserUpdate", 0b10, "유효하지 않은 사용자 이메일입니다."),
   UserUpdate_FullNameInvalid("UserUpdate", 0b100, "유효하지 않은 성명입니다."),
   UserUpdate_BirthDateInvalid("UserUpdate", 0b1000, "유효하지 않은 생년월일 값입니다."),
   UserUpdate_PasswordInvalid("UserUpdate", 0b10000, "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다."),
   UserUpdate_PasswordNotMatch("UserUpdate", 0b100000, "입력된 두 비밀번호가 일치하지 않습니다."),
   UserUpdate_AccessViolation("UserUpdate", 0b1000000, "서버 계정 정책에 따라 접근이 허용되지 않습니다."),
   
   // AccountReset.java
   UserReset_NoError("UserReset", 0b0, "사용자 정보가 성공적으로 재설정되었습니다."),
   UserReset_InvalidAccess("UserReset", 0b1, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
   UserReset_EmailInvalid("UserReset", 0b10, "유효하지 않은 사용자 이메일입니다."),
   UserReset_UserStatusInvalid("UserReset", 0b100, "유효하지 않은 계정 상태입니다. 'R|N|B|D' 값 중의 하나만 허용됩니다."),
   UserReset_PasswordInvalid("UserReset", 0b1000, "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함하고 8글자 이상이어야 합니다."),
   UserReset_AccessViolation("UserReset", 0b10000, "서버 계정 정책에 따라 접근이 허용되지 않습니다."),
   UserReset_UserLoggedIn("UserReset", 0b100000, "사용자가 로그인 중이라 재설정이 허용되지 않습니다."),
   
   // SimpleDownload.java
   SimpleDownload_NoError("SimpleDownload", 0b0, "파일 다운로드가 정상적으로 처리되었습니다."),
   SimpleDownload_InvalidAccess("SimpleDownload", 0b1, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
   SimpleDownload_FileNotValid("SimpleDownload", 0b10, "파일 파라메터가 없거나 유효하지 않은 파일입니다."),
   
   // FileDownload.java
   FileDownload_NoError("FileDownload", 0b0, "파일 다운로드가 정상적으로 처리되었습니다."),
   FileDownload_InvalidAccess("FileDownload", 0b1, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
   FileDownload_InvalidFileNames("FileDownload", 0b10, "파일 목록이 없거나 유효한 값이 전달되지 않았습니다."),
   FileDownload_EmailInvalid("FileDownload", 0b100, "유효하지 않은 사용자 이메일입니다."),
   FileDownload_AccessViolation("FileDownload", 0b1000, "서버 계정 정책에 따라 접근이 허용되지 않습니다."),
   
   // FileDelete.java
   FileDelete_NoError("FileDelete", 0b0, "파일 삭제가 성공적으로 처리되었습니다."),
   FileDelete_InvalidAccess("FileDelete", 0b1, "로그인 상태가 아니거나 유효한 접근이 아닙니다."),
   FileDelete_InvalidFileNames("FileDelete", 0b10, "파일 목록이 없거나 유효한 값이 전달되지 않았습니다."),
   FileDelete_EmailInvalid("FileDelete", 0b100, "유효하지 않은 사용자 이메일입니다."),
   FileDelete_AccessViolation("FileDelete", 0b1000, "서버 계정 정책에 따라 접근이 허용되지 않습니다."),
   
   // FileUpload.java
   FileUpload_NoError("FileUpload", 0b0, "파일 업로드가 성공적으로 처리되었습니다."),
   FileUpload_InvalidAccess("FileUpload", 0b1, "로그인 상태가 아니거나 유효한 접근이 아닙니다.");
   
   
   private final String tag;     // 에러가 발생되는 페이지 또는 위치를 나타내는 String
   private final int code;       // tag 내에서 발생하는 여러 에러들의 구분 코드: 0, 1, 2, 4, 8, 16, ...
   private final String message; // (tag, code)의 조합에 따라 결정되는 에러 메시지

   ErrorCode(String tag, int code, String message) {
      this.tag = tag;
      this.code = code;
      this.message = message;
   }

   public String getTag() {
      return this.tag;
   }
   
   public int getCode() {
      return this.code;
   }

   public String getMessage() { 
      return this.message; 
   }
   
   /**
    * 현재 ErrorCode 형 객체의 tag(문자열) 값과 code(정수) 값을 이어붙여서 만든 TagCode를 반환한다.
    *    예) FileDelete0, FileDelete1, FileDelete2, FileDelete4, FileDelete8, ...
    * @return  tag + code 문자열
    */
   public String getTagCode() {
      return this.tag + this.code;
   }
   
   /**
    * 전달된 ErrorCode 속의 code 값을 현재 ErrorCode의 code 값에 누적시킨다.
    *  
    * @param that  누적하고자 하는 ErrorCode 
    * @return      현재까지의 누적된 code 값
    */
   public int addUpErrors(ErrorCode that) {
      if (this.tag.equals(that.tag))   // 같은 tag의 ErrorCode만이 code 값을 누적한다. 
         return this.code + that.code;
      
      return this.code;
   }
   
   /**
    * bitSum에 에러 플래그가 설정된 ErrorCode 형들의 message 값들을 ":"으로 묶은 하나의 문자열을 반환한다.
    * 이때, NoError 즉, code = 0인 에러의 메시지는 제외시킨다.
    *    예) "FileDelete" targetTag에 대해서, 'bitSum = 10101'인 경우, 
    *       FileDelete1, FileDelete4, FileDelete16에 해당하는 메시지를 ':'로 묶은 문자열을 반환함.
    *        
    * @param targetTag  추출하고자 하는 ErrorCode의 tag 문자열
    * @param bitSum     에러 플래그가 설정되어 만들어진 수
    * @return           플래그가 설정된 에러들의 에러 메시지를 ':'로 이어붙인 하나의 문자열
    */
   public static String getMessagesByBitSum(String targetTag, int bitSum) {
      return Arrays.stream(ErrorCode.values())
            .filter(e -> e.getTag().equals(targetTag))
            .filter(e -> e.code != 0) // NoError 제외            
            .filter(e -> (e.code & bitSum) == e.code)  // 비트 AND 연산으로 bitSum에 포함된 에러만 추출
            .map(ErrorCode::getMessage)                // 해당되는 에러들의 message를 추출
            .collect(Collectors.joining(":"));         // message들을 ':'으로 묶어서 반환
   }
   
   /**
    * bitSum에 에러 플래그가 설정된 ErrorCode 형들의 TagCode 값들을 ":"으로 묶은 하나의 문자열을 반환한다.
    * 이때, NoError 즉, code = 0인 에러의 TagCode는 제외시킨다.
    *    예) "FileDelete" targetTag에 대해서, 'bitSum = 10101'인 경우, 
    *       "FileDelete1:FileDelete4:FileDelete16"을 반환함.
    *       
    * @param targetTag  추출하고자 하는 ErrorCode의 tag 문자열
    * @param bitSum     에러 플래그가 설정되어 만들어진 수
    * @return           플래그가 설정된 에러들의 TagCode를 ':'로 이어붙인 하나의 문자열
    */
   public static String getTagCodeByBitSum(String targetTag, int bitSum) {
      return Arrays.stream(ErrorCode.values())
            .filter(e -> e.getTag().equals(targetTag))
            .filter(e -> e.code != 0) // NoError 제외            
            .filter(e -> (e.code & bitSum) == e.code)  // 비트 AND 연산으로 bitSum에 포함된 에러만 추출
            .map(ErrorCode::getTagCode)                // 해당되는 에러들의 TagCode를 추출
            .collect(Collectors.joining(":"));         // TagCode들을 ':'으로 묶어서 반환
   }
}
