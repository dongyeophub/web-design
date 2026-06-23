package webs.user;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import webs.base.AppInitializer;
import webs.base.ErrorCode;
import webs.base.util.WebStorageBaseHelper;

/**
 * 회원 가입을 처리한다. 
 *   1. 사용자로부터 입력받은 값들을 검증한 후, 같은 이메일의 가입자가 없을 경우 'Registered' 상태의 계정을 생성하고,
 *      사용자의 업로드 폴더도 함께 생성해 준다.
 *      'wsLoginParams=email=이메일:password=비밀번호' 형태의 cookie를 설장한 후, 'login.jsp' 페이지로 redirect 시킨다.
 *      이때 'wsMessageCode' cookie 값으로 가입이 성공적으로 처리되었다는 메시지도 함께 설정해 준다.
 *      아직은 계정 상태가 'R'이므로 바로 로그인 할 수는 없고, 관리자가 계정 상태를 'Normal'로 수정해 주어야만 로그인이 가능한다.
 *      
 *   2. 만약 처리 중 에러가 발생한다면, 가입을 위해 입력한 파라메터 값을 'wsLoginParams=email=이메일:fullname=성명:...'와 같은
 *      형태의 cookie에 담고, 에러 메시지는 'wsMessagecode' cookie에 담아서 'register.jsp' 페이지로 redirect 시킨다.
 */
@WebServlet("/register.go")
public class Register extends HttpServlet {
   private static final long serialVersionUID = 1L;

   /**
    * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
    */
   protected void doPost(HttpServletRequest request, HttpServletResponse response)
         throws ServletException, IOException {
      // 발생한 에러를 기록하기 위한 변수: TAG = "UserRegister"
      int errorCode = ErrorCode.UserRegister_NoError.getCode();

      // 먼저 전달된 입력 파라메터 값을 읽어 놓음
      String email = request.getParameter("email");
      String fullname = request.getParameter("fullname");
      String birthdate = request.getParameter("birthdate");
      String password = request.getParameter("password");
      String password2 = request.getParameter("password2");

      // check email validity
      if (!WebStorageBaseHelper.isValidEmail(email))
         errorCode += ErrorCode.UserRegister_EmailInvalid.getCode();

      // check fullname validity: semicolon(;) is not allowed.
      if (!WebStorageBaseHelper.isValidFullname(fullname))
         errorCode += ErrorCode.UserRegister_FullNameInvalid.getCode();
      
      // check 'date of birth' validity
      LocalDate userDoB = null;
      if (!WebStorageBaseHelper.isValidBirthDate(birthdate))
         errorCode += ErrorCode.UserRegister_BirthDateInvalid.getCode();
      else
         userDoB = LocalDate.parse(birthdate);
      
      // check (password, password2) validity
      if (!WebStorageBaseHelper.isValidPassword(password) || !WebStorageBaseHelper.isValidPassword(password2))
         errorCode += ErrorCode.UserRegister_PasswordInvalid.getCode();

      // check password & password2 are equal.
      if (password != null && !password.equals(password2))
         errorCode += ErrorCode.UserRegister_PasswordNotMatch.getCode();
         
      // Input Form으로 받은 값에 문제가 없다면, 같은 이메일로 기존 사용자가 있는지 체크.
      if (errorCode == ErrorCode.UserRegister_NoError.getCode() && AppInitializer.userMap.containsValue(email))
         errorCode += ErrorCode.UserRegister_Duplicated.getCode();

      // 여기까지 에러가 없이 왔다면, 사용자 계정과 업로드 폴더를 생성하고, userMap과 계정파일을 업데이트함
      if (errorCode == ErrorCode.UserRegister_NoError.getCode()) {
         AppInitializer.addUser(email, fullname, userDoB, password);  // userMap에 사용자 객체 추가하고, 계정파일 업데이트함.
         
         File upFolder = new File(AppInitializer.storageRoot, "(" + email + ")"); // 사용자의 업로드 폴더 생성.
         upFolder.mkdirs();
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기. 이 경우에는 계정이 잘 만들어 졌다는 안내 메시지임.
         Cookie toClient = new Cookie("wsMessageCode", ErrorCode.UserRegister_NoError.getTagCode());
         toClient.setPath("/");         
         response.addCookie(toClient);

         // email, password 입력 파라메터의 값도 wsLoginParams cookie에 담아서 login.jsp로 보내준다.
         String encodedValue = URLEncoder.encode("email=" + email + ":password=" + password, "UTF-8");
         toClient = new Cookie("wsLoginParams", encodedValue);
         toClient.setHttpOnly(true);
         toClient.setPath("/");     
         response.addCookie(toClient);
         
         // login.jsp 페이지로 sendRedirect 시키면, 브라우저를 reload 하더라도 현 서블릿이 반복실행되지는 않는다.
         response.sendRedirect(request.getContextPath() + "/login.jsp");
      } 
      else {  // 다시 register.jsp로 sendRedirect 시키면서, 에러 메시지와 기존의 입력 파라메터를 Cookie에 설정해 준다.
         String allErrorCodes = ErrorCode.getTagCodeByBitSum("UserRegister", errorCode);
         System.out.println("Register.doPost => allErrorCodes: " + allErrorCodes);
         
         // 에러 코드(wsMessageCode) 클라이언트에게 내려주기.
         Cookie toClient = new Cookie("wsMessageCode", allErrorCodes);
         toClient.setPath("/");         
         response.addCookie(toClient);
         
         // 기존 입력 파라메터의 값들을 'name1=value1;name2=value2; ...'의 형식으로 이어붙여서,
         // wsRegisterParams cookie에 담아서 register.jsp로 보내준다.
         List<String> registerParams = new ArrayList<String>();
         registerParams.add((email != null) ? "email=" + email : "email=");
         registerParams.add((fullname != null) ? "fullname=" + fullname : "fullname=");
         registerParams.add((birthdate != null) ? "birthdate=" + birthdate : "birthdate=");
         registerParams.add((password != null) ? "password=" + password : "password=");
         registerParams.add((password2 != null) ? "password2=" + password2 : "password2=");
         
         String encodedValue = URLEncoder.encode(String.join(":", registerParams), "UTF-8");
         toClient = new Cookie("wsRegisterParams", encodedValue);  // 전체 입력 파라메터 클라이언트에게 돌려주기.
         toClient.setHttpOnly(true);
         toClient.setPath("/");
         response.addCookie(toClient);         
         
         response.sendRedirect(request.getContextPath() + "/register.jsp");
      }
   }

}
