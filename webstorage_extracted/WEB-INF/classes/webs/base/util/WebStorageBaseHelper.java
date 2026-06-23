package webs.base.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 몇가지 utility 형태의 static method를 묶어서 제공한다.
 */
public class WebStorageBaseHelper {
   /**
    * 입력값의 검증을 위해 자주 사용되는 패턴을 미리 정의하여 재사용한다.
    */
   private static final Pattern emailPattern = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
   private static final Pattern fullnamePattern = Pattern.compile("^[^;]+$");
   private static final Pattern userStatusPattern = Pattern.compile("^[RNBD]$");
   private static final Pattern passwdPattern = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
   private static final Pattern birthDatePattern = Pattern.compile("^\\d{4}-(0[1-9]|1[012])-(0[1-9]|[12][0-9]|3[01])$");
   
   /**
    * 전달받은 source 문자열을 SHA-256 알고리즘을 사용하여 1방향 hash 텍스트를 생헝하여 16진수 문자열로 변환한다. 
    * 
    * @param source
    * @return
    */
   public static String generatePasswordHash(String source) {
      String passwordHash = null;
      
      try {
         // SHA-256 알고리즘 인스턴스 생성
         MessageDigest md = MessageDigest.getInstance("SHA-256");
         md.update(source.getBytes());

         // 바이트 배열을 16진수 문자열로 변환
         byte[] byteData = md.digest();
         StringBuilder sb = new StringBuilder();
         for (byte b : byteData)
            sb.append(String.format("%02x", b));

         passwordHash = sb.toString();
      } catch (NoSuchAlgorithmException e) {
         System.err.println("PasswordHelper.generatePasswordHash => SHA-256 알고리즘을 찾을 수 없습니다.");
         passwordHash = "";
      }
      
      return passwordHash;
   }
   
   /**
    * target 문자열이 이메일 형식에 유효한 형태인지를 판단한다.
    * 
    * @param target 이메일 형식인지를 판별하고자 하는 문자열.
    * @return true/false
    */
   public static boolean isValidEmail(String target) {
      if (target == null) 
         return false;
      Matcher matcher = emailPattern.matcher(target);
      return matcher.matches();
   }
   
   /**
    * target 문자열이 full-name 형식에 유효한 형태인지를 판단한다. 콜론(;) 포함되지 않은 일반의 문자열이어야 한다.
    *  
    * @param target full-name 형식에 유효한 형태인지를 판단하려는 문자열.
    * @return true/false
    */
   public static boolean isValidFullname(String target) {
      if (target == null) 
         return false;
      Matcher matcher = fullnamePattern.matcher(target);
      return matcher.matches();
   }
   
   /**
    * target 문자열이 'R', 'N', 'B', 'D' 형식의 유효한 UserStatus 형태인지를 판단한다.
    * 
    * @param target UserStatus의 유효한 statusCode 값(R, N, B, D) 값인지를 판단하려는 문자열.
    * @return statusCode에 대응되는 UserStatus enum 값(REGISTERED, NORMAL, BLOCKED, DISABLED)일 경우 true
    */
   public static boolean isValidUserStatus(String target) {
      if (target == null) 
         return false;
      Matcher matcher = userStatusPattern.matcher(target);
      return matcher.matches();
   }
   
   /**
    * target 문자열이 유효한 비밀번호 형식인지를 판단한다. 8자 이상의 대소문자, 숫자, 특수문자로 구성되어야 함.
    * 
    * @param target 비밀번호 형식에 유효한 형태인지를 판단하려는 문자열.
    * @return true/flase
    */
   public static boolean isValidPassword(String target) {
      if (target == null) 
         return false;
      Matcher matcher = passwdPattern.matcher(target);
      return matcher.matches();
   }
  
   /**
    * target 문자열이 유효한 생년월일 형식인지를 판단한다.
    * 
    * @param target 생년월일 형식인지를 테스트하려는 문자열.
    * @return true/false
    */
   public static boolean isValidBirthDate(String target) {
      // 1. 정규식으로 기본 형식(숫자 및 범위) 체크
      if (target == null || !birthDatePattern.matcher(target).matches())
         return false;

      // 2. 실제 존재하는 날짜인지 체크 (예: 2월 29일 윤달 등)
      try {
         LocalDate.parse(target);
         return true;
      } catch (DateTimeParseException e) {
         return false;
      }
   }
}
