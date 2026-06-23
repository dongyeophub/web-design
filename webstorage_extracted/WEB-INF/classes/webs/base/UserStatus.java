package webs.base;

public enum UserStatus {
   /**
    * 계정의 상태 정보는 REGISTERED, NORMAL, BLOCKED, DISABLED의 네 가지 중 하나로 정의된다.
    */
   REGISTERED("R", "Registered, not yet approved."),    // 가입 신청 상태, 로그인 불능
   NORMAL("N", "Normal, allowed to login."),            // 가입 승인 상태, 로그인 가능
   BLOCKED("B", "Blocked for next 3 minutes."),         // 일시적 제한 상태, 5분 후 로그인 시도 가능
   DISABLED("D", "Disabled, not allowed to login.");    // 계정 차단 상태, 로그인 불능

   private final String statusCode;   // 계정 상태를 나타내는 약어: "R", "N", "B", "D".
   private final String description;

   /**
    * REGISTERED, NORMAL, BLOCKED, DISABLED 상태의 UserStatus enum 객체를 생성한다.
    * 
    * @param dbCode  "R", "N", "B", "D"
    * @param description
    */
   UserStatus(String dbCode, String description) {
       this.statusCode = dbCode;
       this.description = description;
   }

   /**
    * 현재 계정의 상태 정보를 R, N, B, D의 값 중에서 하나로 반환한다.
    * 
    * @return "R", "N", "B", "D"
    */
   public String getStatusCode() { 
      return statusCode; 
   }
   
   public String getDescription() { 
      return description; 
   }
   
   /**
    * "R|N|B|D"의 값을 받아서 REGISTERED, NORMAL, BLOCKED, DISABLED의 값을 반환한다.
    * 
    * @param sCode "R", "N", "B", "D"의 값 중 하나.
    * @return 유효한 UserStatus 값(REGISTERED, NORMAL, BLOCKED, DISABLED).
    */
   public static UserStatus fromStatusCode(String sCode) {
      for (UserStatus status : UserStatus.values()) {
         if (status.getStatusCode().equals(sCode))
            return status;
      }
      
      // 일치하는 코드가 없을 경우 'REGISTERED'를 반환하기로 함
      System.err.println("Unknown user status code: " + sCode);
      return UserStatus.REGISTERED;
   }
}