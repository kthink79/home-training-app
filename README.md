# 홈트 코치 (home-training-app)

집에서 맨몸·아령으로 하는 홈트레이닝을 도와주는 안드로이드 앱입니다.
운동 영상(또는 모션 가이드)을 보며 세트·횟수를 자동으로 세고, 캐릭터 코치가 한국어 음성으로 응원합니다.

- 버전: **v0.2.0** (versionCode 2) — 연속 루틴·기록·아령·영상 가져오기
- 기술: Kotlin + Jetpack Compose + Material 3, minSdk 26 / targetSdk 35
- 패키지: `com.homet.trainer`

## 화면 구성 (하단 탭 3개)

| 탭 | 내용 |
| --- | --- |
| 🏠 홈 | 오늘 완료(세트·예상 kcal·연속 일수), 층간 소음 안심 모드, **부위 필터 + 장비 필터(맨몸/아령) + 허리 부담 적은 필터**, 19종 운동 카드, 영상 관리 진입, 설정(⚙️) |
| 📋 루틴 | **추천 프리셋 코스 4종**(하체 집중 / 상체·아령 / 전신 유산소 / 허리 부담 적은 코어·스트레칭), **나만의 루틴** 만들기·수정·삭제·시작 |
| 📅 기록 | **월간 출석 캘린더**, 이번 주 출석, **연속 운동 일수(스트릭)**, **부위별 밸런스(최근 30일)**, 오늘·이번 달·누적 예상 kcal |

## v0.2.0 신규 기능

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
res/raw/mint_squat.mp4     ← 지금 들어 있는 샘플 (민트 코치 + 스쿼트)
res/raw/luna_jumping_jack.mp4
res/raw/theo_plank.mp4
```

- 캐릭터 id: `mint`, `luna`, `theo` (`data/TrainerCharacter.kt`)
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

- 단위 테스트: **105건** (운동 목록·루틴 코덱·코스 상태 머신·칼로리·스트릭/캘린더 집계·영상 이름 규칙·모션 포즈)
- 디버그 키: `app/debug.keystore` (SHA-256 `1C:DB:4F:63…`, 기존 SLG·TCG·기록장·게임통과 같은 키)

## 구조

```
data/Exercise.kt              운동 19종 카탈로그(부위·장비·MET·호흡 팁·허리 안내)
data/Routine.kt               RoutineItem/Routine/Catalog(프리셋 4종)/Codec/Store
data/WorkoutRecords.kt        날짜별 세트·칼로리·운동 시간 저장
data/WorkoutStats.kt          스트릭·캘린더·부위 밸런스 집계(순수 함수)
data/CalorieEstimator.kt      MET 기반 예상 칼로리
data/CustomVideoStore.kt      SAF 영상 복사(filesDir/custom_videos)
data/ExerciseVideoRegistry.kt 사용자 영상 → res/raw → 모션 우선순위
data/TrainingSettings.kt      카운트다운·메트로놈·체중 설정
session/SessionEngine.kt      한 운동 세트/휴식 상태 머신(v0.1.0)
session/CourseEngine.kt       연속 루틴 상태 머신(v0.2.0)
ui/...                        홈·루틴·기록·설정·영상 관리·트레이닝·코스·요약 화면
```
