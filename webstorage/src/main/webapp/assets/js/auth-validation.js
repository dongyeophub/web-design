/**
 * 이메일 유효성 검사 함수
 *   - input: email 문자열
 *   - return: boolean true/false
 */
function validateEmail(email) {
    const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    return emailPattern.test(email);
}

/**
 * 사용자의 full name 유효성 검사 함수: 세미콜론(;)이 허용되지 않는다.
 *   - input: 사용자의 full name
 *   - return: boolean true/false
 */
function validateFullname(fullname) {
   // 정규식 설명:
   // [^;]+ : 세미콜론(;)이 나타나지 않아야 함.
   // ^[^;]+$ : 첫글자(^)부터 마지막 글자($)까지 세미콜론이 아닌 글자로만 구성되어야 함.
   const fullnamePattern = /^[^;]+$/;
   return fullnamePattern.test(fullname);
}

function validateUserStatus(status) {
   // 정규식 설명:
   // ^ : 문자열의 시작
   // [RNBD] : 'R', 'N', 'B', 'D' 문자 중 하나에 해당함
   // $ : 문자열의 끝
   const statusPattern = /^[RNBD]$/;   
   return statusPattern.test(status);
}

/**
 * 비밀번호 유효성 검사 (8자 이상, 대소문자, 숫자, 특수문자 포함)
 *   - input: password 문자열
 *   - return: boolean true/false
 */
function validatePassword(password) {
   // 정규식 설명:
   // (?=.*[a-z]) : 최소 하나 이상의 소문자 포함
   // (?=.*[A-Z]) : 최소 하나 이상의 대문자 포함
   // (?=.*\d)     : 최소 하나 이상의 숫자 포함
   // (?=.*[@$!%*?&]) : 최소 하나 이상의 특수문자 포함
   // {8,}         : 최소 8자 이상
   const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
   return passwordPattern.test(password);
}

/**
 * 생년월일 유효성 검사 (YYYY-MM-DD)
 *   - input: dob_String 생년월일 문자열
 *   - return: boolean true/false
 */
function validateBirthDate(dob_String) {
    // 정규식 설명:
    // ^\d{4}          : 시작은 숫자 4자리 (연도)
    // -(0[1-9]|1[012]) : 하이픈 뒤 01~09 또는 10~12 (월)
    // -(0[1-9]|[12][0-9]|3[01])$ : 하이픈 뒤 01~09, 10~29, 30~31 (일)
    const datePattern = /^\d{4}-(0[1-9]|1[012])-(0[1-9]|[12][0-9]|3[01])$/;    
    if (!datePattern.test(dob_String)) 
      return false;

    // 추가 검사: 실제 존재하는 날짜인지 (예: 2월 30일 등 방지)
    const d = new Date(dob_String);
    return d instanceof Date && !isNaN(d) && d.toISOString().slice(0, 10) === dob_String;
}

/**
 * register.jsp: 회원가입 폼 체크
 *   - input: form 객체
 *   - return: boolean true/false
 */
function checkRegisterInput(form) {
   if (!validateEmail(form.email.value)) {
      alert('Invalid email address format.');
      form.email.select();
      return false;
   }
   
   if (!validateFullname(form.fullname.value)) {
      alert('Invalid fullname format. Semicolon(;) is not allowed.');
      form.fullname.select();
      return false;
   }
   
   if (!validatePassword(form.password.value)) {
      alert('Passwords must be at least 8 characters with a mix of uppercase, lowercase, number, and special character.');
      form.password.select();
      return false;
   }
   
   if (!validatePassword(form.password2.value)) {
      alert('Passwords must be at least 8 characters with a mix of uppercase, lowercase, number, and special character.');
      form.password2.select();
      return false;
   }
   
   if (form.password.value !== form.password2.value) {
      alert('The two passwords entered do not match.');
      form.password2.select();
      return false;
   }
   
   if (!validateBirthDate(form.birthdate.value)) {
      alert('Invalid date of birth provided.');
      form.birthdate.select();
      return false;
   }
   
   return true;
}

/**
 * login.jsp: 로그인/탈퇴 폼 체크
 *   - input: form 객체
 *   - return: boolean true/false
 */
function checkLoginInput(form) {
   if (!validateEmail(form.email.value)) {
      alert('Invalid email address format.');
      form.email.select();
      return false;
   }
   
   if (!validatePassword(form.password.value)) {
      alert('Passwords must be at least 8 characters with a mix of uppercase, lowercase, number, and special character.');
      form.password.select();
      return false;
   }
   
   return true;
}
