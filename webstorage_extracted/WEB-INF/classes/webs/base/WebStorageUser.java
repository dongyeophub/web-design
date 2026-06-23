package webs.base;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionBindingListener;
import webs.base.util.WebStorageBaseHelper;

/**
 * Web Storage Service에 가입된 사용자를 나타내는 객체
 * 
 *    1. 관리자는 ID "admin@webstorage.com", PW "Security1st!"를 값으로 하여 기본 등록되어 있다.
 *    2. passwordHash는 password + email 값을 SHA-256 알고리즘으로 해싱하여 사용한다.
 *       예를 들면) 관리자의 passwordHash는 "Security1st!admin@webstorage.com"을 해싱한 값이다.
 *    3. File Send/Receive 서비스를 위한 익명 계정으로 손님 계정(guest@webstorage.com)을 가정한다.
 *    4. 모든 사용자 계정은 서버가 시작할 때, 'ws_user' table로부터 정보를 읽어와서 초기화된다.
 *    5. 신규 가입한 사용자의 계정은 기본적으로 계정 상태가 'Registered'가 되어서, 시스템에 바로 로그인할 수 없다.
 *    6. 관리자(admin@webstorage.com)의 승인을 통해, 계정 상태가 'Registered -> Normal'로 변경될 경우, 사용자의 로그인이 허용된다. 
 *    7. 오직 Normal 상태의 사용자만이 시스템에 정상적인 로그인을 할 수 있다. 
 *    8. 연속된 5번의 로그인 시도가 실패한 경우 계정은 Blocked 상태가 되며, 이때에는 5분이 경과한 후에야 로그인 시도가 가능하다.
 *       Blocked 상태의 계정은 메모리 상에서만 유지되는 상태이며 계정 파일에는 Normal로 기록된다. 따라서, 서버가 재시작할 때 정상 로그인이 가능해 진다.
 *    9. Disabled 상태의 계정은 관리자의 승인없이는 시스탬 내에 정상적으로 로그인할 수 없다.
 */
public class WebStorageUser implements Serializable, HttpSessionBindingListener {
   private static final long serialVersionUID = 1L;
   
   /**
    * 'ws_user' table에 저장되는 필드.
    */
   private int id;
   private String emailID = null;                      // Email ID
   private String fullName = null;                     // 성명
   private LocalDate dateOfBirth = null;               // 생년월일
   private UserStatus userStatus = null;               // 계정상태: R, N, (B), D
   private OffsetDateTime registeredDateTime = null;   // 가입 일시
   private String passwordHash = null;                 // 비밀번호 해시값
   private OffsetDateTime lastLoggedIn = null;         // 마지막 로그인한 일시
   
   /**
    * 서버가 실행 중일때, 메모리 상에서만 관리되는 필드. 
    */
   private boolean isLoggedIn = false;                   // 로그인 여부: true/false
   private OffsetDateTime lastFailedLoginTrial = null;   // 실패한 로그인 시도의 마지막 일시
   private int failedLoginTrialCount = 0;                // 실패한 로그인 시도의 누적 횟수
   
   protected WebStorageUser(String email, String name, LocalDate dob, UserStatus stat, OffsetDateTime regDT, String hash) {
      this.emailID = email;
      this.fullName = name;
      this.dateOfBirth = dob;
      this.userStatus = stat;
      this.registeredDateTime = regDT;
      this.passwordHash = hash;
   }

   /**
    * DB의 'ws_user' table로부터 정보를 읽어와서 초기활 될 경우에 사용되는 생성자
    * 
    * @param id
    * @param email
    * @param name
    * @param dob
    * @param stat
    * @param regDT
    * @param hash
    * @param loginDT
    */
   protected WebStorageUser(int id, String email, String name, LocalDate dob, UserStatus stat, OffsetDateTime regDT, String hash, OffsetDateTime loginDT) {
      this(email, name, dob, stat, regDT, hash);      
      this.id = id;
      this.lastLoggedIn = loginDT;
   }
   
   public int getId() {
      return this.id;
   }
   
   public void setId(int id) {
      this.id = id;
   }
   
   public String getEmailID() {
      return this.emailID;
   }
   
   public String getFullName() {
      return this.fullName;
   }
   
   public synchronized void setFullName(String fullname) {
      this.fullName = fullname;
   }
   
   public LocalDate getBirthDate() {
      return this.dateOfBirth;
   }
   
   public synchronized void setBirthDate(LocalDate localDate) {
      this.dateOfBirth = localDate;
   }
   
   public UserStatus getUserStatus() {
      return this.userStatus;
   }
   
   public synchronized void setUserStatus(UserStatus stat) {
      this.userStatus = stat;
   }
   
   public OffsetDateTime getRegisteredDateTime() {
      return this.registeredDateTime;
   }
   
   public synchronized void setRegisteredDateTime(OffsetDateTime localDT) {
      this.registeredDateTime = localDT;
   }
   
  public String getPasswordHash() {
      return this.passwordHash;
   }
   
   /**
    * 비밀번호를 변경한다. 비밀번호의 변경은 자기 자신이 하거나, 관리자가 할 수 있다.
    * 
    * @param newPassword  새로 설정하고자 하는 비밀번호
    * @param authority    변경을 시도하는 주체: 자신이거나 관리자여야만 허용됨
    */
   public synchronized void updatePassword(String newPassword, String authority) {
      if (this.emailID.equals(authority) || "admin@webstorage.com".equals(authority))
         this.passwordHash = WebStorageBaseHelper.generatePasswordHash(newPassword + this.emailID);
   }
   
   public String getLastLoggedIn() {
      return lastLoggedIn.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss (x)"));
   }
   
   public boolean isLoggedIn() {
      return isLoggedIn;   
   }
   
   /**
    * 로그인에 성공함.
    * 기존의 실패했던 로그인 시도를 리셋한 후, isLoggedIn과 lastLoggedIn 값을 설정해 준다.
    */
   public synchronized void setLoggedIn() {
      resetFailedLoginTrial();
      
      this.isLoggedIn = true;
      this.lastLoggedIn = OffsetDateTime.now();
   }
   
   /**
    * 계정 상태를 로그 아웃 상태로 변경한다.
    */
   public synchronized void setLoggedOut() {
      this.isLoggedIn = false;
   }
   
   /**
    * 실패한 로그인 시도 횟수를 반환한다.
    * 
    * @return  this.failedLoginTrialCount
    */
   public int getFailedLoginTrialCounter() {
      return this.failedLoginTrialCount;
   }
   
   /**
    * 로그인 시도가 실패한 경우임.
    * failedLoginTrialCount 값을 1만큼 증가시키고, lastFailedLoginTrial 값을 설정한다.
    */
   public synchronized void increaseFailedLoginTrial() {
      this.failedLoginTrialCount++;
      this.lastFailedLoginTrial = OffsetDateTime.now();
   }
   
   /**
    * 로그인 시도가 실패한 마지막 시간을 반환한다.
    * BLOCKED 상태의 사용자일 경우, 이 시간과 현재 시간과의 차이가 5분을 넘어야 로그인 시도가 가능해 진다.
    * 
    * @return  this.lastFailedLoginTrial
    */
   public OffsetDateTime getLastFailedLoginTrial() {
      return this.lastFailedLoginTrial;
   }
   
   /**
    * BLOCKED 상태의 계정일 경우, 현재 시각에 로그인 시도가 가능한지를 판별하여 true/false를 반환해 줌.
    * 
    * 만약 lastFailedLoginTrial 값이 설정되어 있을 경우, 현재 시간이 5분을 경과한 시간이라면 true를 반환한다.
    * lastFailedLoginTrial 값이 null인 경우라면, 바로 true를 반환한다.
    * 
    * @return lastFailedLoginTrial이 null이거나, 현재 시간이 lastFailedLoginTrial로부터 5분이 경과했다면 true를 반환한다. 
    */
   public boolean isBlockedLoginLifted() {
      if (this.lastFailedLoginTrial == null)
         return true;
      
      Duration duration = Duration.between(this.lastFailedLoginTrial, OffsetDateTime.now());
      return Math.abs(duration.toMinutes()) >= 5;
   }
   
   /**
    * 이전의 실패했던 로그인 시도를 리셋해 준다.
    * failedLoginTrialCount 값을 0으로 되돌리고, lastFailedLoginTrial 값을 null로 설정해 준다.
    */
   public synchronized void resetFailedLoginTrial() {
      this.failedLoginTrialCount = 0;
      this.lastFailedLoginTrial = null;
   }
   
   /**
    * 현재 사용자에 대해서 비밀번호가 일치하는지를 체크한다.
    * 
    * @param pw  비밀번호와의 일치여부를 확인하고자 하는 문자열
    * @return    true/false
    */
   public boolean isValidUser(String pw) {
      String target = WebStorageBaseHelper.generatePasswordHash(pw + this.emailID);
      return this.passwordHash.equals(target);
   }

   @Override
   public void valueBound(HttpSessionBindingEvent event) {
      if (!isLoggedIn()) {
         this.setLoggedIn();
         System.out.println("WebStorageUser.valueBound => User(" + this.getEmailID() + ") logged in.");
      }
      
      if ("admin@webstorage.com".equals(this.emailID)) {
         event.getSession().setMaxInactiveInterval(5*60);
         System.out.println("WebStorageUser.valueBound => admin's session-timeout is set to 5 min.");
      }         
   }

   @Override
   public void valueUnbound(HttpSessionBindingEvent event) {
     if (isLoggedIn()) {
        this.setLoggedOut();
        System.out.println("WebStorageUser.valueUnbound => User(" + this.getEmailID() + ") logged out.");
     }
   }
}
