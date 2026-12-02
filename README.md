# 2048 UNIVERSE — 웹 시연 및 프로젝트 블로그

## 실행
ZIP 전체를 압축 해제하고 index.html을 Chrome/Edge로 열거나, 폴더에서 `python -m http.server 8000` 실행 후 http://localhost:8000 으로 접속하세요. 서버 실행 방식이 저장 동작 확인에 권장됩니다. 외부 라이브러리나 빌드 과정은 필요하지 않습니다.

## GitHub Pages 배포
1. GitHub에서 새 저장소를 만듭니다 (예: 2048-universe).
2. 압축 해제한 폴더 **안의 파일과 폴더 전체**를 저장소 루트에 업로드하고 commit합니다. index.html이 루트에 있어야 합니다.
3. Settings → Pages → Build and deployment → Deploy from a branch → main / (root) → Save.
4. Pages에 표시된 URL에서 게임을 테스트합니다. 이 작업은 아직 수행하지 않았습니다.

## 검증
- `node test-engine.cjs`: 15개 테스트 통과 (결과 source/web-engine-tests.txt).
- Java 원본 ZIP 및 9개 Java 파일을 그대로 포함했습니다. Java 테스트 결과는 원본에 포함된 37개 결과입니다.
- 브라우저 자동 테스트는 현재 환경의 로컬 페이지 접근 제한으로 완료하지 못했습니다. 실제 브라우저에서 메뉴, 새 게임/이어하기, 챌린지, 설정, 도감, 기록, 팝업, 키보드 및 모바일 레이아웃을 검수해야 합니다.
- 웹판은 JavaScript 이식본이며 Java 자체를 브라우저에서 실행하는 방식이 아닙니다. 저장 데이터는 Java판과 공유하지 않습니다. EXIT는 브라우저 탭을 닫지 않고 소개 화면으로 이동합니다. 화면 구성은 웹에 맞춰 조정했습니다.
- 공개 배포 전 수업자료 링크 및 프로젝트 공개 범위와 AI 활용 표기를 확인하세요.
