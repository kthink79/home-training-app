# 홈트 코치 (home-training-app)

집에서 맨몸으로 하는 홈트레이닝을 도와주는 안드로이드 앱입니다.
운동 영상(또는 모션 가이드)을 보며 세트·횟수를 자동으로 세고, 캐릭터 코치가 한국어 음성으로 응원합니다.

- 버전: **v0.1.0** (versionCode 1) — 프로그램 틀 단계
- 기술: Kotlin + Jetpack Compose + Material 3, minSdk 26 / targetSdk 35
- 패키지: `com.homet.trainer`

## 핵심 기능

| 화면 | 내용 |
| --- | --- |
| 홈 | 부위별 필터(전체·하체·상체·코어·전신·유산소), 층간 소음 안심 모드 토글, 오늘 완료 현황, 운동 카드(목표 부위·횟수/시간형·영상 여부 표시) |
| 설정 시트 | 캐릭터 선택(민트 코치·루나·테오), 세트 수(1~10), 세트당 횟수(5~30) 또는 버티기 시간(15~90초, 5초 단위), 동작 속도(0.75x/1.0x/1.25x), 세트 간 휴식(10~60초), 예상 소요 시간 |
| 트레이닝 | 영상 또는 모션 가이드, 현재 세트/횟수·남은 시간, 전체 진행률, 자동 카운트, 휴식 타이머, 일시정지·다음 세트·종료, 음소거 토글 |
| 완료 요약 | 완료 세트·총 횟수(또는 버티기 시간)·운동 시간, 오늘 누적 기록, 한 번 더 / 홈으로 |

### 14종 맨몸 운동
- 하체: 스쿼트, 런지, 글루트 브릿지, 카프 레이즈
- 상체: 푸시업, 파이크 푸시업, 슈퍼맨 등운동
- 코어: 크런치·윗몸일으키기, 레그 레이즈, 플랭크(시간형), 바이시클 크런치
- 전신·유산소: 팔벌려뛰기, 마운틴 클라이머, 버피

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
  `crunch`, `leg_raise`, `plank`, `bicycle_crunch`, `jumping_jack`, `mountain_climber`, `burpee`
- 캐릭터 전용 영상이 없으면 `{운동id}.mp4` 공용 영상 → 그것도 없으면 Compose 모션 가이드 순서로 대체됩니다
  (`data/ExerciseVideoRegistry.kt`).
- 재생 속도는 설정한 0.75x / 1.0x / 1.25x 를 `MediaPlayer.PlaybackParams` 로 그대로 반영합니다.

## 구조

```
app/src/main/java/com/homet/trainer/
├─ MainActivity.kt              화면 이동(홈 ↔ 트레이닝 ↔ 요약), 기록 저장
├─ data/
│  ├─ Exercise.kt               14종 운동 목록과 부위/횟수형·시간형 분류
│  ├─ TrainerCharacter.kt       캐릭터 3명과 캐릭터별 응원 멘트
│  ├─ ExerciseVideoRegistry.kt  (캐릭터, 운동) → 영상 리소스 매핑
│  └─ WorkoutRecords.kt         날짜별 완료 운동·세트 수(SharedPreferences)
├─ session/
│  └─ SessionEngine.kt          세트·횟수·속도·휴식 상태 머신(Android 비의존, 단위 테스트 대상)
├─ audio/VoiceCoach.kt          한국어 TTS(카운트·응원·음소거)
└─ ui/                          홈·설정 시트·트레이닝·요약 화면, 모션 가이드 캔버스
```

## 빌드와 테스트

```bash
./gradlew testDebugUnitTest     # 47개 단위 테스트
./gradlew assembleDebug         # app/build/outputs/apk/debug/app-debug.apk
```

- 단위 테스트: 운동 목록 14종 무결성, 세트/횟수/속도 계산과 카운터 상태 머신,
  캐릭터·영상 매핑, 기록 저장 형식, 모션 가이드 포즈 범위
- 모션 가이드 미리보기: `python3 tools/render_motion_preview.py app/build/motion-preview/poses.json`
  (테스트가 `build/motion-preview/poses.json` 을 만들어 줍니다)
- 디버그 APK는 기존 앱들과 같은 고정 debug keystore(SHA-256 `1C:DB:4F:63…`)로 서명됩니다.
