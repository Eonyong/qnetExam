# qnetExam (Q-Net 자격증 학습 앱)

안드로이드 기반 Q-Net 자격증 문제 학습 앱입니다.  
과목/단원별 학습, 플래시카드, 모의고사, 즐겨찾기, 알림 학습 기능을 제공합니다.

## 버전
- `versionName`: `11.0`
- `versionCode`: `23`

## 주요 기능
- 과목 선택 및 단원별 학습
- 플래시카드 학습 (순차/랜덤/즐겨찾기)
- 실전 모의고사 (랜덤 20문제, 제한 시간)
- 오답/해설 기반 복습
- 알림 기반 재참여 유도
  - 알림 On/Off
  - 알림 시간 설정
  - 문제 추천 방식 선택
  - 종목/단원 범위 선택
- 광고 연동
  - 배너
  - 전면 광고
  - 네이티브 고급 광고(조건부 노출)

## 기술 스택
- Kotlin + Jetpack Compose
- Room
- Navigation Compose
- Firebase Analytics
- Google Mobile Ads (AdMob)

## 개발 환경
- Android Studio
- JDK 17
- `compileSdk 36`
- `minSdk 26`
- `targetSdk 35`

## 실행 방법
1. Android Studio에서 프로젝트 열기
2. `local.properties`에 SDK 경로 확인
3. 필요한 Firebase/AdMob 설정 파일 준비
4. `Run`으로 디바이스/에뮬레이터 실행

## 보안/비공개 파일 정책
공개 저장소에 올라가면 안 되는 파일은 `.gitignore`에 포함되어 있습니다.

- `google-services.json` (루트/앱)
- `local.properties`
- 키스토어/서명 관련 파일 (`*.jks`, `*.keystore`, `key.properties` 등)
- 서비스 계정/시크릿 파일 (`serviceAccountKey.json`, `.env*`, `secrets.properties` 등)

## 참고
- 디버그 빌드에서는 광고 검증을 위해 테스트 광고 ID를 사용하도록 분기되어 있습니다.
- 릴리즈 빌드에서는 실제 광고 ID를 사용합니다.
