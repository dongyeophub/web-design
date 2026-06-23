# 🤝 Claude Code 인수인계 문서 (다른 컴퓨터에서 이어서 작업하기)

> **다음 Claude에게**: 이 파일을 먼저 끝까지 읽고 맥락을 파악한 뒤 작업을 이어가세요.
> 사용자(dong7)와는 **항상 한국어로** 대화합니다.
> 마지막 갱신: 2026-06-14

---

## 0. 이 문서의 용도
같은 작업을 **다른 컴퓨터의 Claude Code**에서 이어서 하기 위한 인수인계 문서다.
`claude -r`(resume)은 대화 기록이 로컬(`~/.claude/projects/.../*.jsonl`)에만 저장되고 계정 동기화가 안 되므로, 다른 컴퓨터에서는 이 문서 + 소스코드로 맥락을 복원한다.

### 다른 컴퓨터에서 시작하는 순서
1. **소스 프로젝트**(`webstorage`)와 **이 문서들**을 그 컴퓨터로 옮긴다 (git 권장, 또는 USB).
2. 그 컴퓨터에서 Claude Code를 열고 이 `CLAUDE_HANDOFF.md`를 읽게 한다.
3. 아래 "실행 방법"대로 Docker MariaDB + Eclipse(Tomcat)를 띄운다.

---

## 1. 프로젝트 개요
- **무엇**: 대학 웹프로그래밍 텀프로젝트 — Java 기반 "Web Storage" 웹앱.
- **스택**: Jakarta EE Servlet 6.0(`jakarta.servlet.*`), Apache Tomcat 11(JDK 21+), JSP, MariaDB(Docker), 정적 HTML + 바닐라 JS.
- **소스 위치**: `C:\Users\dong7\IDE\webstorage` (Eclipse 프로젝트, **소스의 source of truth**)
  - 구조: `src/main/java/webs/{base, base/util, file, user}`, `src/main/webapp/{., assets/css, assets/js, secure, WEB-INF}`
- **배포본 위치(Eclipse가 자동 생성)**: `C:\Users\dong7\IDE\.metadata\.plugins\org.eclipse.wst.server.core\tmp0\wtpwebapps\webstorage\`
- **생성한 문서들 위치**: `C:\Users\dong7\claudecodestudy\web\` (이 문서가 있는 곳)

---

## 2. 지금까지 한 작업 (요약)
1. **Mac→Windows 이전** 후 Servlet/Tomcat 버전 문제 해결 (Tomcat 11 + JDK 21, Dynamic Web Module 6.0).
2. **DB 연동**: 교수님 임시 IP 대신 **로컬 Docker MariaDB**로 전환 (db명 `webstorage`, localhost:3306).
3. **파일 공유 기능(팀플 A/B/C) 바이브코딩 구현**: 로그인 없이 파일 업로드 → 6자리 pass_code 발급 → 코드로 다운로드, 10분 후 자동 삭제.
4. **자유주제로 "파일 미리보기" 구현 완료**: 받기 화면에서 코드 입력 후 [미리보기]로 이미지/PDF/텍스트를 화면에서 미리 보고 [← 돌아가기]로 복귀.
5. **버그 수정**: `mainAdminMode.jsp`의 깨진 `<script>` 태그(원본 프로젝트 기존 오타) 수정.

---

## 3. 추가/수정한 파일 목록 (정확한 경로)

### 새로 만든 파일
| 파일 | 역할 |
|------|------|
| `src/main/java/webs/base/FileShareListener.java` | [C] ServletContextListener. ws_file 테이블 생성, 1분마다 만료(10분) 파일 정리, 종료 시 전체 삭제, 6자리 passCode 발급. `getGuestFolder()`, `EXPIRY_MINUTES=10`, `GUEST_EMAIL="guest@webstorage.com"` |
| `src/main/java/webs/file/SendFile.java` | [A] `/sendFile.go` `@MultipartConfig`. 손님 폴더에 저장 + passCode 발급 + DB INSERT, JSON 반환 |
| `src/main/java/webs/file/ReceiveFile.java` | [B] `/receiveFile.go`. 코드로 조회→만료/존재 검증(DB NOW() 기준)→파일 다운로드(attachment) |
| `src/main/java/webs/file/PreviewFile.java` | [자유주제] `/previewFile.go`. `mode=info`(JSON) / 기본(inline 스트리밍). 미리보기 전용 |
| `src/main/webapp/sendFile.html` | [A] 파일 보내기 화면 |
| `src/main/webapp/receiveFile.html` | [B] 파일 받기 화면 + **미리보기 영역/버튼/JS** |

### 수정한 파일
| 파일 | 수정 내용 |
|------|------|
| `src/main/webapp/WEB-INF/web.xml` | `FileShareListener` 리스너 등록 (AppInitializer 다음. **순서 중요**) |
| `src/main/java/webs/base/util/ws_queries.properties` | ws_file 관련 SQL 9~16번 추가. `FIND_FILE_BY_PASSCODE`는 만료를 **DB NOW() 기준**으로 계산(시간대 버그 수정) |
| `src/main/java/webs/base/ErrorCode.java` | `SendFile_*`, `ReceiveFile_*` enum 추가 |
| `src/main/webapp/assets/js/i18n.js` | ko/en: sendFile*/receiveFile* 라벨, 에러 메시지, **미리보기 키**(`receiveFilePreview`, `receiveFilePreviewBack`, `JS_handlePreviewFile_*`) |
| `src/main/webapp/secure/mainAdminMode.jsp` | `<head>`의 깨진 `<script>` 태그 3개를 올바르게 닫음 (ws-action.js 미로딩 버그 수정) |
| `src/main/webapp/index.html` | sendFile/receiveFile 링크 (대부분 기존) |

> **미리보기 기능은 `receiveFile.html` + `i18n.js` + `PreviewFile.java`만** 건드림. `web.xml`/`ws_queries.properties`/`ReceiveFile.java`/`ErrorCode.java`는 미리보기 때문에 바꾸지 않음.

---

## 4. 핵심 설계 결정 (왜 이렇게 했는지)
- **미리보기도 다운로드와 동일하게 코드 검증 + 10분 만료 적용.** 이유: 미리보기는 내용 노출 측면에서 다운로드와 동등 → "미리보기는 누구나, 다운로드만 코드"는 의미 없는 보안.
- **파일 실물은 호스트 디스크**(`wtpwebapps/.../WEB-INF/webstorage/(guest@webstorage.com)/`)에 저장. **Docker(MariaDB)에는 메타데이터만**(pass_code, original_name, stored_name, upload_time).
- 만료 판정은 **DB의 NOW() 기준** (DB=UTC, JVM=KST 시간대 9시간 차이로 오판하던 버그 수정함).
- 게스트 계정은 `ws_user`에 status `'D'`로 시드되어 **로그인 불가**. 관리자: `admin@webstorage.com` / `Security1st!`.

---

## 5. 실행 방법

### (A) Docker MariaDB
- DB명 `webstorage`, 포트 `3306`. 자세한 docker 명령은 같은 폴더 `README.md` 참고.
- 컨테이너가 이미 있으면 `docker start <컨테이너명>`만 하면 됨 (run 다시 X).
- DB 내용 확인 명령은 `DB명령어정리.txt` 참고. 공유 파일 목록: `SELECT pass_code, original_name, stored_name, upload_time FROM ws_file;`

### (B) Eclipse(Tomcat) 배포 — 코드 바꾼 뒤 매번
1. 프로젝트 우클릭 → **F5(Refresh)**
2. **Project → Clean**
3. 서버 우클릭 → **Clean** → **Start**
> Java 클래스를 새로 추가/수정했는데 이 과정을 안 하면 클래스 미배포로 **전체 404**가 날 수 있음(과거 실제 사고).

### (C) 브라우저
- HTML/JS 바꾼 뒤엔 **`Ctrl + Shift + R`**(캐시 무시 강력 새로고침). 안 그러면 옛 화면이 보임.

### 컴파일만 따로 검증(선택)
```
javac -encoding UTF-8 -cp "<jakarta.servlet-api.jar>;<mariadb-java-client.jar>;<배포본 WEB-INF/classes>" \
  -d /tmp/out src/main/java/webs/file/PreviewFile.java
```
(jar 경로 예: `C:/Users/dong7/.p2/pool/plugins/jakarta.servlet-api_6.1.0.jar`, `.../WEB-INF/lib/mariadb-java-client-3.5.8.jar`)

---

## 6. 같은 폴더의 산출물 문서
- `README.md` — Docker/실행 가이드 (최초 설치 + 재부팅 후)
- `DB명령어정리.txt` — DB 접속~조회~종료 명령
- `WebStorage_파일공유_구현문서.docx` — 파일공유 기능 구현 설명(팀 공유용)
- `WebStorage_디버깅_보고서.docx` — 오류 5건 디버깅 보고서(발표용). 3·4번 ★핵심
- `WebStorage_미리보기_기능추가_정리.docx` — 미리보기 추가분 정리(팀 공유용)

---

## 7. 진행 상태 / 다음 할 수 있는 일
- ✅ 파일 공유(A/B/C) + 미리보기 + 관리자 버그 수정 = 구현·컴파일 완료.
- ⏳ 사용자가 Eclipse 재배포(F5→Clean→Start) 후 미리보기/관리자 화면 동작 확인 중.
- 💡 후보(미확정): 팀플 D(통합) 마무리, UI 다듬기(다크모드 등), 계정 간 파일 전송("받은 파일함") — 원하면 설계안 다시 제시 가능.

---

## 8. 다음 Claude를 위한 작업 팁
- 사용자는 학부생이고 Eclipse/Tomcat/Docker 환경. **한국어로, 단계별로** 설명할 것.
- 코드 수정 후 항상 (B) 재배포 + (C) 강력 새로고침을 안내할 것.
- Java 새 클래스 추가 시 web.xml 리스너/배포 누락으로 전체 404 가능 → 컴파일 검증 후 재배포 강조.
- 파일 경로에 한글/괄호(`(guest@webstorage.com)`)가 있으니 셸 명령 시 따옴표 주의.
