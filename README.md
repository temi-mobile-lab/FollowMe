# Follow Me — temi 교내 길 안내 앱

광운대학교 '모바일로봇의 이해' A조 / 새빛관·비마관 동행 길 안내 서비스.

## 현재 진행 상황

| 단계 | 내용 | 상태 |
|---|---|---|
| 1 | 프로젝트 세팅 (gradle, manifest, 패키지 구조) | 완료 |
| 2 | 데이터 모델 + destinations.json 로더 | 완료 |
| 3 | RobotController interface + FakeRobotController | 미착수 |
| 4 | GuideState / GuideEvent / transition() + JUnit | State/Event 정의만 완료 |
| 5 | GuideStateMachine (onEnter, 타임아웃, 로그) | 미착수 (임시 DemoGuideViewModel 사용 중) |
| 6 | UI 화면 | 완료 |
| 7 | TemiRobotController | 미착수 |
| 8 | 확장 기능 (사람 감지, 음성 입력) | 미착수 |

## 패키지 구조

```
kr.ac.kw.followme
├─ MainActivity.kt            키오스크 설정(화면 꺼짐 방지, 시스템 바 숨김) + Compose 진입점
├─ data/
│   ├─ Destination.kt         Destination / RouteStep / DestinationCatalog
│   ├─ DestinationRepository.kt  assets/destinations.json 로더 (org.json)
│   └─ SampleData.kt          @Preview·테스트용 더미 데이터
├─ guide/
│   ├─ GuideState.kt          상태 (Idle ~ Error, WaitingUser)
│   └─ GuideEvent.kt          이벤트 (사용자 / 로봇 콜백 / 타이머)
└─ ui/
    ├─ FollowMeApp.kt         GuideState -> 화면 라우팅
    ├─ DemoGuideViewModel.kt  ⚠️ 임시 드라이버 (5단계에서 교체)
    ├─ theme/                 색·타이포·셰이프
    ├─ components/            PrimaryButton, StatusScreen, RouteProgress
    └─ screens/               대기 / 선택 / 확인 / 안내 / 도착 / 복구 / 복귀 / 오류
```

## 빌드 · 실행

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:assembleDebug

# 에뮬레이터 또는 temi
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n kr.ac.kw.followme/.MainActivity

# temi 실기기 (개발자 모드 켠 뒤)
adb connect <temi-IP>:5555
```

### Medium Tablet에서 확인하기

Android Studio의 Device Manager에서 **Medium Tablet** AVD를 가로로 실행한다. 아래 명령은 로컬 테미 설정과 관계없이 모의 로봇으로 빌드한다. 에뮬레이터가 한 대 실행 중일 때 사용할 수 있다.

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest -PuseRealRobot=false
adb -e install -r app/build/outputs/apk/debug/app-debug.apk
adb -e shell am start -n kr.ac.kw.followme/.MainActivity
```

첫 화면에서 **목적지 찾기**나 공간 사진을 누르면 길 안내를 시작할 수 있다. **층별 지도 보기**를 누르면 태블릿에서 새빛관 1~3층 도면을 살펴보거나, 옆의 QR을 스캔해 휴대폰으로 지도를 열 수 있다. 에뮬레이터에서는 오른쪽 위 키보드 버튼으로 음성 명령도 시험할 수 있다.

다른 AVD에서 temi의 1280×800 화면 크기를 따로 시험하려면 아래처럼 에뮬레이터의 크기와 밀도를 지정할 수 있다.

```bash
adb -e shell wm size 1280x800
adb -e shell wm density 160
# 시험 후 기본 설정 복원
adb -e shell wm size reset
adb -e shell wm density reset
```

### 화면에 사용한 사진과 도면

- 새빛관 호실 사진과 공간명은 광운대학교 인공지능융합대학 캠퍼스 안내에 실린 호실을 기준으로 연결했다. [1층](https://aicon.kw.ac.kr/introduce/campus.php?page=5) · [1~2층](https://aicon.kw.ac.kr/introduce/campus.php?page=4) · [2~3층](https://aicon.kw.ac.kr/introduce/campus.php?page=3) · [304호](https://aicon.kw.ac.kr/introduce/campus.php?page=2)
- 첫 화면의 우니는 광운대학교 홍보팀이 공개한 ‘걷다 우니’ 이미지를 사용한다. 학교는 마스코트 사용 신청서 접수 후 원본을 제공한다. [공식 마스코트와 사용 신청 안내](https://news.kw.ac.kr/mascot/mascot.html)
- 첫 화면과 출입문 카드의 새빛관 전경은 학교 캠퍼스투어에서 가져왔다. [광운대학교 캠퍼스투어](https://www.kw.ac.kr/ko/tour/tour01.jsp)
- 1~3층 도면은 도착 화면의 QR이 연결하는 새빛관 층별 안내도와 같은 자료다. 사진과 도면은 앱에 포함되어 오프라인에서도 표시된다. [새빛관 층별 안내도](https://100seoyoung.github.io/temi-qr-map/)

## 테미에서 음성 안내 사용하기

대기 화면에 **음성 안내 설정**이 보이면 눌러 Follow Me를 키오스크 앱으로 지정한다.
“엘리베이터로 안내해 줘” 또는 “새빛관 출입문으로 가자”라고 말하면 테미가 목적지를 다시 읽는다.
“네”라고 답하거나 **안내 시작**을 누르면 출발한다. 도착 후에는 다음 목적지를 말하거나 “안내 종료”라고 말해 새빛관 출입문으로 돌아갈 수 있다.
터치와 음성은 함께 사용할 수 있다. 기본 안내 명령에는 Gemini API 키가 필요 없다.

## 대기 위치와 관리자 배터리 시험

일반 모드에서는 앱 시작과 안내 종료 후 새빛관 출입문에서 대기한다. 배터리가 80% 이하로 내려가도 앱은 충전 복귀를 시작하지 않는다.

대기 화면 오른쪽 위 **⋯**를 누르면 관리자 메뉴에서 테미 본체의 배터리 잔량을 확인할 수 있다.

- **배터리 감시 시작**을 선택하면 관리자 모드가 켜지고 실제 잔량이 80% 이하일 때 충전을 위해 홈베이스로 이동한다.
- **80% 이하 복귀 시험**을 선택하면 현재 잔량에 관계없이 저전력 안내를 말하고 홈베이스로 이동한다. 이후 충전 여부와 잔량은 실제 본체 값을 사용한다.
- 100%까지 충전하면 관리자 모드가 끝나고 출입문으로 복귀한다. 도중에 끝내려면 오른쪽 위 **관리자 모드 → 관리자 모드 종료**를 누른다.

## 목적지 데이터

`app/src/main/assets/destinations.json` 만 고치면 맵이 바뀌어도 코드 수정이 필요 없다.
`route[].location` 은 temi 에 저장된 위치 이름과 **철자까지 같아야** 한다.
새빛관 1층은 `새빛관 출입문`, `1층 엘리베이터`, `1층 화장실`, `101호`부터 `106호`까지 각 위치를 테미 지도에 저장한다. 앱은 출발 전에 필요한 위치가 등록되어 있는지 확인한다.
2·3층 강의실을 선택하면 1층 엘리베이터까지 안내한다. 엘리베이터에 도착하면 층별 안내도 QR이 열리고, 같은 화면에서 설문 QR로 전환하거나 다음 목적지를 선택할 수 있다.

## 빌드 환경 메모

- AGP 9 부터 Kotlin 지원이 AGP 에 내장되어 있어 `org.jetbrains.kotlin.android` 플러그인을 적용하면 안 된다.
- `minSdk 23` (temi V2 = Android 6.0.1). temi V3 는 Android 11.
- temi SDK 의존성은 7단계에서 추가한다 (`app/build.gradle.kts` 주석 참고).
