# 홈트 코치 (home-training-app)

집에서 맨몸·아령으로 하는 홈트레이닝을 도와주는 안드로이드 앱입니다.
운동 영상(또는 모션 가이드)을 보며 세트·횟수를 자동으로 세고, 캐릭터 코치가 한국어 음성으로 응원합니다.

- 버전: **v0.4.1** (versionCode 5) — 루미나 스커트 버전 영상 교체·10종 동작 구간만 1회 루프로 트리밍
- 기술: Kotlin + Jetpack Compose + Material 3, minSdk 26 / targetSdk 35
- 패키지: `com.homet.trainer`

## 화면 구성 (하단 탭 4개)

| 탭 | 내용 |
| --- | --- |
| 🏠 홈 | 오늘 완료(세트·예상 kcal·연속 일수), **이어하기 카드**, 층간 소음 안심 모드, **부위 필터 + 장비 필터(맨몸/아령) + 허리 부담 적은 필터**, 19종 운동 카드, 30일 챌린지 진입, 영상 관리 진입, 설정(⚙️) |
| 📋 루틴 | **추천 프리셋 코스 4종**(하체 집중 / 상체·아령 / 전신 유산소 / 허리 부담 적은 코어·스트레칭), **나만의 루틴** 만들기·수정·삭제·시작 |
| 🏅 챌린지 | **목적별 30일 챌린지 4종**과 출석 도장(30칸)·진행률·연속 출석 |
| 📅 기록 | **월간 출석 캘린더**, 이번 주 출석, **연속 운동 일수(스트릭)**, **부위별 밸런스(최근 30일)**, 오늘·이번 달·누적 예상 kcal |

## v0.4.1 변경 내용

### 1. 운동 동작 구간만 잘라 1회 반복 재생
- 10종 영상 모두 0.25초 단위 프레임 분석(프레임 차분)으로 **한 번의 동작(내려갔다 올라오는 1회) 구간만** 남기고 잘랐다. 시작 자세와 끝 자세가 같은 지점을 골라 반복 재생 시 자세가 튀지 않는다.
- 길이: 2.5~4.5초 (영상별 표는 아래 '영상 목록' 참고). 앱은 `LoopVideo` 가 `isLooping = true` 로 계속 반복한다.
- 인코딩은 기존과 같이 H.264(`profile high`, `yuv420p`, `+faststart`, CRF 22, 무음)이고, 영상 총 용량은 10.4MB → **3.2MB** 로 줄었다.

| 영상 | 원본 구간(10초 중) | 루프 길이 |
| --- | --- | --- |
| `mint_squat` | 2.38–6.83초 | 4.46초 |
| `mint_lunge` | 4.71–8.21초 | 3.50초 |
| `mint_glute_bridge` | 4.71–7.25초 | 2.54초 |
| `mint_calf_raise` | 6.00–9.46초 | 3.46초 |
| `luna_squat` | 5.71–9.50초 | 3.79초 |
| `theo_lunge` | 5.96–9.67초 | 3.71초 |
| `theo_glute_bridge` | 5.67–8.46초 | 2.79초 |
| `theo_calf_raise` | 3.62–6.54초 | 2.92초 |
| `lumina_squat` | 6.08–9.17초 | 3.08초 |
| `lumina_lunge` | 5.75–8.33초 | 2.58초 |

### 2. 루미나 영상 스커트 버전으로 교체
- 스쿼트: 검은 운동복 → **핑크 니트·주름 스커트**(`gemini_generated_video_6740e6d4`)
- 런지: 검은 운동복 → **핑크 니트·스커트**(`gemini_generated_video_4e16a323`). 원본 왼쪽에 찍힌 삼각대·카메라와 그림자는 마스크 처리로 지웠다.

## v0.4.0 신규 기능

### 1. 네 번째 코치 '루미나'(✨) 추가
- `TrainerCharacter.kt` 에 `id = "lumina"` 를 추가했다 — 역할 **밸런스·하체 특화**, 전문분야 **하체·밸런스 루틴**, accent `0xFFB79CFF`, 전용 응원 멘트(인사·중반·마지막 두 개·세트 완료·휴식·마무리).
- 이제 네 캐릭터(민트·루나·테오·루미나) 모두 `hasVideo = true` 이고 캐릭터 선택 목록·루틴·영상 관리 화면에 그대로 나타난다.

### 2. 캐릭터 운동 영상 10종 탑재 (`res/raw`)
| 캐릭터 | 스쿼트 | 런지 | 글루트 브릿지 | 카프 레이즈 |
| --- | --- | --- | --- | --- |
| 민트 🌿 | `mint_squat` | `mint_lunge` | `mint_glute_bridge` | `mint_calf_raise` |
| 루나 🌙 | `luna_squat` | – | – | – |
| 테오 🐻 | – | `theo_lunge` | `theo_glute_bridge` | `theo_calf_raise` |
| 루미나 ✨ | `lumina_squat` | `lumina_lunge` | – | – |

- `ExerciseVideoRegistry.shippedNames` 를 위 10개로 갱신하고, 홈 카드의 '영상' 배지도 스쿼트·런지·글루트 브릿지·카프 레이즈 4종에 붙도록 `hasSampleVideo` 를 맞췄다.

### 3. 9:16 세로 영상은 세로 카드로 크게
- 16:9 카드에 세로 영상을 넣으면 인물이 작아 보여서, 세로 영상(`portraitNames`)은 **화면 높이의 45% 세로 카드(9:16)** 로 보여 준다. 가로 영상(민트 스쿼트)·모션 가이드는 기존 16:9 그대로다.

### 4. Veo 워터마크 제거
- 오른쪽 아래 구석의 반짝이(Veo) 로고를 로고 모양 마스크 + `removelogo` 로 지우고 H.264(`yuv420p`, faststart)로 다시 인코딩했다(10종 전부, 영상 총 10.4MB).

## v0.3.0 신규 기능

### 1. 화면이 꺼져도 이어지는 운동 타이머 (포그라운드 서비스)
- 타이머를 프레임 시계(`withFrameNanos`)에서 **벽시계(`SystemClock.elapsedRealtime()`) 기준**으로 바꿔, 프레임이 밀려도 30초 세트가 실제 30초로 흐른다.
- 운동 중에는 **포그라운드 서비스**(`timer/WorkoutTimerService`)가 함께 떠서 화면이 꺼지거나 다른 앱으로 가도 타이머·TTS가 멈추지 않는다(부분 wake lock 포함).
- 알림에 **현재 운동·세트·횟수(또는 남은 초)·진행률**과 **[일시정지/계속]·[다음]** 버튼이 있어 잠금 화면에서도 조작할 수 있다.
- `POST_NOTIFICATIONS`(Android 13+)와 `FOREGROUND_SERVICE`·`FOREGROUND_SERVICE_SPECIAL_USE` 권한을 처리하고, 운동 화면 첫 진입에서 알림 권한을 요청한다.

### 2. 영상 가져오기 ANR 제거 (백그라운드 복사)
- 최대 400MB `.mp4` 복사를 `Dispatchers.IO` 로 옮겨 선택 직후 화면이 얼지 않는다.
- **복사 진행률(%)**과 처리 중인 파일, 여러 개를 고를 때 `n / 전체` 를 보여 주고, 복사 중에는 시작 버튼을 잠근다.
- 파일을 고르는 순간 **용량을 먼저 확인**해 400MB를 넘으면 복사 전에 안내하고 가져오지 않는다.

### 3. 영상 전환 끊김 제거
- `LoopVideo` 가 동기 `prepare()` 대신 **`prepareAsync()` + `setOnPreparedListener`** 로 준비하고, 준비가 끝난 뒤에만 속도·재생 상태를 반영한다(운동이 바뀔 때 UI 멈춤 없음).

### 4. 부위별 30일 챌린지 + 출석 도장
- **허리·코어 10분**(초급) · **직장인 어깨·목 풀기**(초급) · **전신 근력 30일**(중급) · **아침 유산소 30일**(중급)
- 챌린지를 시작하면 오늘이 1일차, 코스를 마치면 하루 한 번 **출석 도장**이 찍힌다(30칸 그리드).
- 진행률·연속 출석·남은 일수를 카드에 표시하고, 기록 초기화도 가능하다.

### 5. 핸즈프리 음성 안내
- 휴식이 시작될 때 **다음 동작을 미리** 알려 준다 — “30초 쉬어요. 다음 동작은 스쿼트 12회 입니다”.
- 휴식 끝 **3·2·1 카운트다운**(“셋 / 둘 / 하나”) 뒤 “시작! 다음 동작은 …” 으로 이어진다.
- 마지막 3회는 “이제 세 번 남았어요”·“마지막 한 번!” 으로 강조해 화면을 보지 않아도 된다.

### 6. 운동 중 상태 저장(이어하기)
- 운동 3초마다 엔진 스냅샷(세트·횟수·남은 휴식·완료 세트)을 저장해, 앱이 꺼져도 홈의 **이어하기 카드**로 같은 지점에서 다시 시작한다(12시간 이내).
- 이어하기는 안전하게 **일시정지 상태**로 열리고, '계속하기'를 누르면 이어진다. 끝내거나 그만두면 저장은 지워진다.

### 7. 영상 보관함 용량·일괄 정리
- 영상 관리 화면 위에 **총 사용량·영상 개수·기기 여유 공간**을 표시한다.
- **이름 미확인 영상 n개 정리**, **전체 삭제**를 확인 대화상자와 함께 제공하고, 지운 용량을 알려 준다.

## v0.2.0 기능 (유지)

### 1. 연속 루틴(코스) 플레이어
- 운동 A → 세트 휴식 → 다음 세트 → **전환 휴식(최소 20초) + 다음 운동 안내** → 운동 B … 를 끊김 없이 진행
- 세트 사이는 `CourseEngine`(순수 상태 머신)이 시간을 굴리고, UI는 프레임마다 밀어 사건(횟수·세트 완료·휴식·운동 전환)을 받아 음성·화면을 갱신
- 완료 요약: **완료한 운동 수 / 총 세트 / 총 횟수(또는 버틴 시간) / 총 운동 시간 / 예상 소모 kcal**, 운동별 완료 세트
- 중간에 그만둬도 완료한 세트만 기록에 남김

### 2. 실전 편의 기능
- **시작 전 준비 카운트다운**(기본 5초, 설정에서 끄기/3/5/10초) + 한국어 TTS 안내
- 트레이닝·코스 화면이 떠 있는 동안 **화면 꺼짐 방지**(`view.keepScreenOn`)
- **박자·호흡 신호음(메트로놈)** 토글 — `ToneGenerator`를 예외 처리해 기기에서 실패해도 운동은 계속
- 운동별 **핵심 자세 팁 + 호흡법 1줄 가이드**(트레이닝 화면·설정 시트·코스 화면), 허리 부담 종목은 추가 안내

### 3. 기록·캘린더·통계
- 월간 캘린더(운동한 날 하이라이트, 이전/다음 달 이동), 주간 출석 7칸
- 연속 운동 일수(스트릭) — 오늘 아직 안 했으면 어제까지를 이어진 것으로 계산
- 부위별 밸런스: 하체 / 상체 / 코어 / 전신·유산소 / 아령(아령은 따로 집계)
- 칼로리: 표준 MET 공식 `kcal/분 = MET × 3.5 × 체중kg ÷ 200`(기본 65kg, 설정에서 변경)으로 **예상치** 표시

### 4. 아령 운동 5종 + 맞춤 필터
- `dumbbell_squat` 덤벨 고블릿 스쿼트 · `dumbbell_shoulder_press` 덤벨 숄더프레스 · `dumbbell_curl` 덤벨 바이셉스 컬 · `dumbbell_bent_over_row` 덤벨 벤트오버 로우 · `dumbbell_deadlift` 덤벨 루마니안 데드리프트
- 기존 맨몸 14종 + 아령 5종 = **19종**
- 홈 화면 장비 필터(전체 / 맨몸 / 아령)와 '🩺 허리 부담 적은' 필터·배지
- 모션 가이드 캔버스가 아령 5종 동작 포즈를 지원

### 5. 폰의 `.mp4` 영상 가져오기 + 파일명 통일
- 파일명 규칙 **`{character_id}_{exercise_id}.mp4`** (예: `mint_squat.mp4`) — Game Video Studio 출력과 동일
- 설정 → **영상 관리**에서 SAF(`OpenDocument` / `OpenMultipleDocuments`)로 영상을 골라
  `filesDir/custom_videos/{character_id}_{exercise_id}.mp4` 로 복사
- 규칙에 맞는 이름은 여러 개를 한 번에 넣어도 **자동 매칭**, 이름이 다르면 '운동 지정'으로 연결
- 재생 우선순위: **사용자 영상(`custom_videos`) → `res/raw/{character}_{exercise}` → `res/raw/{exercise}` → 모션 가이드**

## 운동 목록 (19종)

- 하체(6): 스쿼트, 런지, 글루트 브릿지, 카프 레이즈, 덤벨 고블릿 스쿼트, 덤벨 루마니안 데드리프트
- 상체(6): 푸시업, 파이크 푸시업, 슈퍼맨 등운동, 덤벨 숄더프레스, 덤벨 바이셉스 컬, 덤벨 벤트오버 로우
- 코어(4): 크런치·윗몸일으키기, 레그 레이즈, 플랭크(시간형), 바이시클 크런치
- 전신·유산소(3): 팔벌려뛰기, 마운틴 클라이머, 버피

층간 소음 안심 모드를 켜면 뛰는 동작(팔벌려뛰기·마운틴 클라이머·버피 등)에 무소음 대체 동작 안내가 함께 표시됩니다.

## 영상 추가 방법

영상은 `app/src/main/res/raw/` 아래에 **`{캐릭터id}_{운동id}.mp4`** 이름으로 넣으면 코드 수정 없이 다음 빌드에서 바로 재생됩니다.

```
res/raw/mint_squat.mp4          ← 가로 16:9 (민트 코치 + 스쿼트)
res/raw/lumina_lunge.mp4        ← 세로 9:16 (루미나 + 런지)
res/raw/theo_plank.mp4
```

- 세로(9:16) 영상은 `ExerciseVideoRegistry.portraitNames` 에 이름을 넣으면 훈련 화면이 세로 카드로 크게 보여 줍니다.
- 캐릭터 id: `mint`, `luna`, `theo`, `lumina` (`data/TrainerCharacter.kt`)
- 운동 id: `squat`, `lunge`, `glute_bridge`, `calf_raise`, `push_up`, `pike_push_up`, `superman`,
  `crunch`, `leg_raise`, `plank`, `bicycle_crunch`, `jumping_jack`, `mountain_climber`, `burpee`,
  `dumbbell_squat`, `dumbbell_shoulder_press`, `dumbbell_curl`, `dumbbell_bent_over_row`, `dumbbell_deadlift`
- 캐릭터 전용 영상이 없으면 `{운동id}.mp4` 공용 영상 → 그것도 없으면 Compose 모션 가이드 순서로 대체됩니다

## 빌드·테스트

```bash
./gradlew testDebugUnitTest --max-workers=2   # 단위 테스트
./gradlew assembleDebug                        # 디버그 APK
# app/build/outputs/apk/debug/app-debug.apk
```

- 단위 테스트: **144건** (v0.4.1에서 영상 파일만 교체해 테스트 수는 동일) (운동 목록·루틴 코덱·코스 상태 머신·칼로리·스트릭/캘린더 집계·영상 이름 규칙·모션 포즈 + v0.3.0의 벽시계 타이머·알림 문구·30일 챌린지 계산·이어하기 직렬화·음성 안내·영상 용량 점검 + v0.4.0의 캐릭터 4명·영상 10종/세로 영상 목록·샘플 영상 4종)
- 디버그 키: `app/debug.keystore` (SHA-256 `1C:DB:4F:63…`, 기존 SLG·TCG·기록장·게임통과 같은 키)

## 구조

```
data/Exercise.kt              운동 19종 카탈로그(부위·장비·MET·호흡 팁·허리 안내)
data/Routine.kt               RoutineItem/Routine/Catalog(프리셋 4종)/Codec/Store
data/Challenge.kt             30일 챌린지 4종 카탈로그
+data/ChallengeProgress.kt     챌린지 진행 기록 Codec/통계/Store(출석 도장)
data/WorkoutRecords.kt        날짜별 세트·칼로리·운동 시간 저장
data/WorkoutStats.kt          스트릭·캘린더·부위 밸런스 집계(순수 함수)
data/CalorieEstimator.kt      MET 기반 예상 칼로리
data/CustomVideoStore.kt      SAF 영상 복사(filesDir/custom_videos), 용량 점검·일괄 삭제
data/ExerciseVideoRegistry.kt 사용자 영상 → res/raw → 모션 우선순위
data/TrainingSettings.kt      카운트다운·메트로놈·체중 설정
session/SessionEngine.kt      한 운동 세트/휴식 상태 머신 + 스냅샷/복원
session/CourseEngine.kt       연속 루틴 상태 머신 + 스냅샷/복원
session/SessionSnapshot.kt    이어하기용 운동·코스 스냅샷
session/ResumeState.kt        이어하기 직렬화(ResumeCodec)·저장소(ResumeStore)
timer/WorkoutClock.kt         벽시계 기준 경과 계산(순수)
timer/WorkoutTimerHub.kt      알림 문구(WorkoutNotificationInfo)·명령 흐름
timer/WorkoutTimerService.kt  운동 타이머 포그라운드 서비스(알림·wake lock)
audio/VoiceCues.kt            핸즈프리 음성 안내 문구(순수)
ui/...                        홈·루틴·챌린지·기록·설정·영상 관리·트레이닝·코스·요약 화면
```
