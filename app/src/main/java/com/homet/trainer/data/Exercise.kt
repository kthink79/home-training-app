package com.homet.trainer.data

/** 운동 부위 분류. 홈 화면의 부위 필터 탭과 1:1로 대응한다. */
enum class MuscleGroup(val label: String, val emoji: String) {
    LOWER("하체", "🦵"),
    UPPER("상체", "💪"),
    CORE("코어", "🧘"),
    FULL_BODY("전신·유산소", "🔥"),
    DANCE("댄스", "💃")
}

/** 운동에 쓰는 장비. 홈 화면의 장비 필터와 대응한다. */
enum class Equipment(val label: String, val emoji: String) {
    BODYWEIGHT("맨몸", "🤸"),
    DUMBBELL("아령", "🏋️")
}

/** 횟수형(REPS) / 시간 버티기형(TIME). */
enum class MoveType(val label: String) {
    REPS("횟수"),
    TIME("시간")
}

/**
 * 운동 한 종목.
 *
 * @param id 영상 파일 이름·기록 키로 쓰는 고정 식별자 (예: squat → {characterId}_squat.mp4)
 * @param targets 한 줄 목표 부위
 * @param formPoints 실행 화면에 보여 줄 자세 포인트(짧게 2~3개)
 * @param quietAlternative 층간 소음 안심 모드에서 안내하는 무소음 대체 동작
 * @param hasSampleVideo 앱에 실제 영상이 들어 있는 종목인지(스쿼트·런지·와이드 스쿼트·사이드 런지·글루트 브릿지·카프 레이즈·
 *   푸시업·팔벌려뛰기·하이 니즈·덤벨 컬·셔플 댄스 11종)
 * @param equipment 맨몸/아령 구분
 * @param breathingTip 운동 중 호흡법 한 줄 가이드(트레이닝·상세 화면에 표시)
 * @param met 예상 소모 칼로리 계산에 쓰는 운동 강도(MET)
 * @param lowBackFriendly 허리 부담이 적은 종목인지('허리 부담 적은' 필터·배지)
 * @param lowBackNote 허리 부담을 줄이는 자세 한 줄 안내(해당 종목만)
 */
data class Exercise(
    val id: String,
    val name: String,
    val group: MuscleGroup,
    val moveType: MoveType,
    val targets: String,
    val formPoints: List<String>,
    val defaultReps: Int = 10,
    val defaultSeconds: Int = 30,
    val quietAlternative: String? = null,
    val hasSampleVideo: Boolean = false,
    val equipment: Equipment = Equipment.BODYWEIGHT,
    val breathingTip: String = "",
    val met: Float = 4.0f,
    val lowBackFriendly: Boolean = false,
    val lowBackNote: String? = null
) {
    val isTimeBased: Boolean get() = moveType == MoveType.TIME

    /** 카드에 표시할 기본 목표 문구. */
    val defaultGoalLabel: String
        get() = if (isTimeBased) "${defaultSeconds}초" else "${defaultReps}회"

    val isDumbbell: Boolean get() = equipment == Equipment.DUMBBELL
}

/**
 * 홈트 운동 34종.
 * 맨몸 27종(하체 7 · 상체 5 · 코어 7 · 전신·유산소 4 · 댄스 4) + 아령 7종(하체 2 · 상체 4 · 코어 1).
 * 댄스 4종은 모두 45초 시간형 유산소이고, 종목마다 기본 동작 3~4단계를 따로 연습할 수 있다
 * (ui/motion/DanceSteps.kt).
 */
object ExerciseCatalog {

    val squat = Exercise(
        id = "squat",
        name = "스쿼트",
        group = MuscleGroup.LOWER,
        moveType = MoveType.REPS,
        targets = "허벅지·엉덩이",
        formPoints = listOf(
            "무릎은 발끝 방향으로, 엉덩이는 뒤로",
            "가슴을 편 채 허벅지가 바닥과 평행까지",
            "올라올 때 발바닥 전체로 지면을 민다"
        ),
        defaultReps = 10,
        hasSampleVideo = true,
        breathingTip = "내려갈 때 숨을 들이마시고, 일어나며 길게 내쉬세요",
        met = 5.0f,
        lowBackFriendly = true,
        lowBackNote = "허리를 중립으로 세우고 엉덩이부터 뒤로 보내면 허리 부담이 줄어요"
    )

    val lunge = Exercise(
        id = "lunge",
        name = "런지",
        group = MuscleGroup.LOWER,
        moveType = MoveType.REPS,
        targets = "허벅지 앞·뒤",
        formPoints = listOf(
            "한 발을 크게 앞으로 내딛는다",
            "앞무릎이 발끝을 넘지 않게 내려간다",
            "상체는 세우고 좌우를 번갈아"
        ),
        defaultReps = 10,
        hasSampleVideo = true,
        breathingTip = "내려갈 때 들이마시고, 올라오며 내쉬세요",
        met = 5.0f,
        lowBackFriendly = true,
        lowBackNote = "상체를 세우고 골반을 정면으로 유지하면 허리 부담이 적어요"
    )

    val wideSquat = Exercise(
        id = "wide_squat",
        name = "와이드 스쿼트",
        group = MuscleGroup.LOWER,
        moveType = MoveType.REPS,
        targets = "허벅지 안쪽·엉덩이",
        formPoints = listOf(
            "발을 어깨너비 1.5배로 넓게 벌리고 발끝은 15도 밖으로",
            "무릎은 발끝 방향으로 벌리며 엉덩이를 뒤로",
            "허벅지가 바닥과 평행할 때까지 앉았다 일어난다"
        ),
        defaultReps = 12,
        quietAlternative = "천천히 앉고 일어나면 소리 없이 할 수 있습니다",
        hasSampleVideo = true,
        breathingTip = "앉을 때 들이마시고, 일어나며 길게 내쉬세요",
        met = 5.0f,
        lowBackFriendly = true,
        lowBackNote = "무릎을 안쪽으로 모으지 말고 허리를 곧게 세운 채 엉덩이부터 뒤로 보내요"
    )

    val sideLunge = Exercise(
        id = "side_lunge",
        name = "사이드 런지",
        group = MuscleGroup.LOWER,
        moveType = MoveType.REPS,
        targets = "허벅지 안쪽·엉덩이 옆",
        formPoints = listOf(
            "한 발을 옆으로 크게 내딛는다",
            "내딛은 쪽 무릎을 굽히고 반대 다리는 편다",
            "엉덩이를 뒤로 빼며 좌우를 번갈아"
        ),
        defaultReps = 10,
        quietAlternative = "발을 끌지 않고 들어 옮기면 아파트에서도 조용합니다",
        breathingTip = "옆으로 내려갈 때 들이마시고, 일어나며 내쉬세요",
        hasSampleVideo = true,
        met = 5.0f,
        lowBackNote = "상체를 세우고 엉덩이를 뒤로 보내면 허리 부담이 줄어요"
    )

    val wallSit = Exercise(
        id = "wall_sit",
        name = "월 싯",
        group = MuscleGroup.LOWER,
        moveType = MoveType.TIME,
        targets = "허벅지 앞·엉덩이",
        formPoints = listOf(
            "등과 엉덩이를 벽에 붙이고 서서 발을 앞으로",
            "허벅지가 바닥과 평행, 무릎이 90도가 되게 앉는다",
            "허리를 벽에 평평하게 붙이고 버틴다"
        ),
        defaultSeconds = 30,
        quietAlternative = "자세를 유지하는 동작이라 소음이 전혀 없습니다",
        hasSampleVideo = true,
        breathingTip = "숨을 참지 말고 편하게 들이마시고 내쉬며 버티세요",
        met = 3.5f,
        lowBackFriendly = true,
        lowBackNote = "허리를 벽에서 떼지 말고 허리와 벽 사이에 손이 겨우 들어갈 정도로 붙여요"
    )

    val gluteBridge = Exercise(
        id = "glute_bridge",
        name = "글루트 브릿지",
        group = MuscleGroup.LOWER,
        moveType = MoveType.REPS,
        targets = "엉덩이·허리",
        formPoints = listOf(
            "누워서 발바닥을 지면에 붙인다",
            "엉덩이로 바닥을 밀어 올린다",
            "정점에서 1초 멈추고 천천히 내린다"
        ),
        defaultReps = 10,
        quietAlternative = "발을 바닥에 붙인 채로 하는 기본 브릿지라 소리가 거의 없습니다",
        hasSampleVideo = true,
        breathingTip = "올릴 때 숨을 내쉬고, 내릴 때 들이마셔요",
        met = 3.5f,
        lowBackFriendly = true,
        lowBackNote = "허리를 꺾어 올리지 말고 엉덩이 힘으로만 들어 올려요"
    )

    val calfRaise = Exercise(
        id = "calf_raise",
        name = "카프 레이즈",
        group = MuscleGroup.LOWER,
        moveType = MoveType.REPS,
        targets = "종아리",
        formPoints = listOf(
            "발볼로 지면을 밀어 뒤꿈치를 든다",
            "정점에서 1초 멈춘다",
            "내릴 때 천천히, 벽을 잡아도 좋다"
        ),
        defaultReps = 15,
        quietAlternative = "뒤꿈치를 천천히 내려 착지 소리를 줄이면 아파트에서도 무리 없습니다",
        hasSampleVideo = true,
        breathingTip = "들어 올리며 내쉬고, 천천히 내리며 들이마셔요",
        met = 3.0f,
        lowBackFriendly = true
    )

    val pushUp = Exercise(
        id = "push_up",
        name = "푸시업",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "가슴·어깨·삼두",
        formPoints = listOf(
            "손은 어깨보다 조금 넓게",
            "머리·엉덩이·발끝이 한 줄",
            "가슴이 바닥에 닿기 직전까지 내린다"
        ),
        defaultReps = 10,
        hasSampleVideo = true,
        breathingTip = "내려갈 때 들이마시고, 밀어 올리며 내쉬세요",
        met = 8.0f,
        lowBackFriendly = true,
        lowBackNote = "엉덩이가 처지지 않게 배에 힘을 주면 허리가 편해요"
    )

    val pikePushUp = Exercise(
        id = "pike_push_up",
        name = "파이크 푸시업",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "어깨·윗등",
        formPoints = listOf(
            "엉덩이를 높이 든 V자 자세",
            "머리 정수리가 바닥을 향하게 내린다",
            "팔꿈치를 옆으로 벌리지 않는다"
        ),
        defaultReps = 8,
        hasSampleVideo = true,
        breathingTip = "머리를 내릴 때 들이마시고, 밀어 올리며 내쉬세요",
        met = 8.0f
    )

    val superman = Exercise(
        id = "superman",
        name = "슈퍼맨 등운동",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "허리·등 전체",
        formPoints = listOf(
            "엎드려 팔과 다리를 길게 뻗는다",
            "팔·다리를 동시에 살짝 들어 올린다",
            "정점에서 1~2초 버티고 천천히 내린다"
        ),
        defaultReps = 10,
        quietAlternative = "바닥에 엎드린 자세라 소음이 없습니다",
        hasSampleVideo = true,
        breathingTip = "들어 올릴 때 내쉬고, 내릴 때 들이마셔요",
        met = 3.0f
    )

    val chairDips = Exercise(
        id = "chair_dips",
        name = "체어 딥스",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "삼두·어깨 앞",
        formPoints = listOf(
            "튼튼한 의자 끝에 손을 짚고 엉덩이를 띄운다",
            "팔꿈치를 뒤로 굽혀 엉덩이를 의자 가까이 내린다",
            "어깨가 으쓱하지 않게 몸통은 의자에 붙여 유지"
        ),
        defaultReps = 10,
        quietAlternative = "의자를 벽 가까이 두고 천천히 하면 흔들림과 소리가 적습니다",
        hasSampleVideo = true,
        breathingTip = "내려갈 때 들이마시고, 밀어 올리며 내쉬세요",
        met = 5.0f
    )

    val shoulderTap = Exercise(
        id = "shoulder_tap",
        name = "플랭크 숄더 탭",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "어깨·코어",
        formPoints = listOf(
            "팔을 편 플랭크(하이 플랭크) 자세에서 시작",
            "한 손을 반대쪽 어깨에 가볍게 톡 짚는다",
            "골반이 흔들리지 않게 배에 힘을 유지"
        ),
        defaultReps = 16,
        quietAlternative = "무릎을 대고 하는 플랭크로 바꾸면 소리가 거의 없습니다",
        hasSampleVideo = true,
        breathingTip = "손을 짚을 때 짧게 내쉬고, 엉덩이는 낮게 유지하세요",
        met = 4.5f
    )

    val crunch = Exercise(
        id = "crunch",
        name = "크런치·윗몸일으키기",
        group = MuscleGroup.CORE,
        moveType = MoveType.REPS,
        targets = "복직근",
        formPoints = listOf(
            "무릎을 세우고 손은 가슴 앞이나 귀 옆",
            "배에 힘을 주며 어깨를 바닥에서 띄운다",
            "목을 당기지 말고 천천히 내린다"
        ),
        defaultReps = 15,
        quietAlternative = "바닥에서 하는 동작이라 소음이 거의 없습니다",
        hasSampleVideo = true,
        breathingTip = "올라올 때 숨을 내쉬고, 내려가며 들이마셔요",
        met = 3.8f
    )

    val legRaise = Exercise(
        id = "leg_raise",
        name = "레그 레이즈",
        group = MuscleGroup.CORE,
        moveType = MoveType.REPS,
        targets = "아랫배·골반",
        formPoints = listOf(
            "누워 허리에 힘을 주고 다리를 든다",
            "다리를 천천히 내리되 바닥에 닿기 전 멈춘다",
            "허리가 뜨면 무릎을 살짝 굽힌다"
        ),
        defaultReps = 12,
        quietAlternative = "천천히 내리는 동작만 지켜도 소리가 나지 않습니다",
        hasSampleVideo = true,
        breathingTip = "다리를 들 때 내쉬고, 내릴 때 들이마셔요",
        met = 3.8f
    )

    val plank = Exercise(
        id = "plank",
        name = "플랭크",
        group = MuscleGroup.CORE,
        moveType = MoveType.TIME,
        targets = "코어 전체",
        formPoints = listOf(
            "팔꿈치가 어깨 바로 아래",
            "머리·등·엉덩이·발끝이 한 줄",
            "배에 힘을 주고 호흡을 멈추지 않는다"
        ),
        defaultSeconds = 30,
        quietAlternative = "정지 자세라 소음이 전혀 없습니다",
        hasSampleVideo = true,
        breathingTip = "숨을 참지 말고 3초 들이마시고 3초 내쉬는 리듬을 유지하세요",
        met = 3.8f,
        lowBackFriendly = true,
        lowBackNote = "엉덩이를 살짝 말아 허리가 뜨지 않게 하면 부담이 적어요"
    )

    val bicycleCrunch = Exercise(
        id = "bicycle_crunch",
        name = "바이시클 크런치",
        group = MuscleGroup.CORE,
        moveType = MoveType.REPS,
        targets = "옆구리·복부",
        formPoints = listOf(
            "한쪽 무릎을 가슴으로 당긴다",
            "반대쪽 팔꿈치를 무릎에 가깝게",
            "허리를 바닥에 붙인 채 회전한다"
        ),
        defaultReps = 12,
        hasSampleVideo = true,
        breathingTip = "몸을 비틀 때 숨을 내쉬고, 돌아올 때 들이마셔요",
        met = 4.5f
    )

    val birdDog = Exercise(
        id = "bird_dog",
        name = "버드독",
        group = MuscleGroup.CORE,
        moveType = MoveType.REPS,
        targets = "허리 주변·엉덩이·등",
        formPoints = listOf(
            "네발 자세에서 팔은 어깨 아래, 무릎은 골반 아래",
            "한쪽 팔과 반대쪽 다리를 길게 뻗는다",
            "허리가 흔들리지 않게 1~2초 버티고 바꾼다"
        ),
        defaultReps = 10,
        quietAlternative = "바닥에서 하는 정지 자세라 소음이 없습니다",
        hasSampleVideo = true,
        breathingTip = "팔·다리를 뻗을 때 내쉬고, 모을 때 들이마셔요",
        met = 3.0f,
        lowBackFriendly = true,
        lowBackNote = "팔·다리를 많이 들어 올리지 말고 허리 높이에서 멈추면 허리 부담이 거의 없어요"
    )

    val deadBug = Exercise(
        id = "dead_bug",
        name = "데드버그",
        group = MuscleGroup.CORE,
        moveType = MoveType.REPS,
        targets = "코어·허리 안정",
        formPoints = listOf(
            "누워 팔은 천장, 무릎은 90도로 들어 올린다",
            "허리를 바닥에 붙인 채 한쪽 팔과 반대쪽 다리를 뻗는다",
            "허리가 뜨기 직전까지만 뻗고 돌아온다"
        ),
        defaultReps = 10,
        quietAlternative = "바닥에서 천천히 하는 동작이라 소음이 없습니다",
        hasSampleVideo = true,
        breathingTip = "팔·다리를 뻗을 때 내쉬고, 돌아올 때 들이마셔요",
        met = 3.5f,
        lowBackFriendly = true,
        lowBackNote = "허리가 바닥에서 뜨면 뻗는 범위를 줄이세요 — 허리 통증 재활에 많이 쓰는 동작이에요"
    )

    val sidePlank = Exercise(
        id = "side_plank",
        name = "사이드 플랭크",
        group = MuscleGroup.CORE,
        moveType = MoveType.TIME,
        targets = "옆구리·둔근",
        formPoints = listOf(
            "옆으로 누워 팔꿈치를 어깨 바로 아래에 둔다",
            "엉덩이를 띄워 머리·골반·발끝이 한 줄",
            "한쪽 30초씩, 골반이 떨어지지 않게"
        ),
        defaultSeconds = 30,
        quietAlternative = "정지 자세라 소음이 전혀 없습니다",
        hasSampleVideo = true,
        breathingTip = "숨을 참지 말고 천천히 들이마시고 내쉬며 버티세요",
        met = 3.8f,
        lowBackNote = "아래쪽 어깨를 으쓱하지 말고 골반을 살짝 말아 허리가 꺾이지 않게 유지하세요"
    )

    val jumpingJack = Exercise(
        id = "jumping_jack",
        name = "팔벌려뛰기",
        group = MuscleGroup.FULL_BODY,
        moveType = MoveType.REPS,
        targets = "전신·심폐",
        formPoints = listOf(
            "점프하며 팔을 머리 위로, 다리를 옆으로",
            "착지할 때 무릎을 살짝 굽힌다",
            "호흡은 편하게 유지"
        ),
        defaultReps = 20,
        quietAlternative = "제자리 사이드 스텝으로 팔만 크게 벌려 뛰지 않아도 같은 효과",
        hasSampleVideo = true,
        breathingTip = "동작 내내 짧게 끊지 말고 리듬 있게 숨을 쉬세요",
        met = 8.0f,
        lowBackFriendly = true
    )

    val highKnees = Exercise(
        id = "high_knees",
        name = "하이 니즈",
        group = MuscleGroup.FULL_BODY,
        moveType = MoveType.REPS,
        targets = "전신·심폐",
        formPoints = listOf(
            "제자리에서 무릎을 허리 높이까지 번갈아 올린다",
            "상체는 세우고 팔은 달리기처럼 앞뒤로",
            "발볼로 가볍게 착지하며 리듬을 유지"
        ),
        defaultReps = 30,
        quietAlternative = "무릎을 허리 높이까지 올리지 않고 '제자리 걷기'로 바꾸면 아랫집 소리 걱정이 없습니다",
        breathingTip = "빠르게 끊지 말고 리듬에 맞춰 짧게 숨을 쉬세요",
        hasSampleVideo = true,
        met = 8.0f,
        lowBackFriendly = true
    )

    val mountainClimber = Exercise(
        id = "mountain_climber",
        name = "마운틴 클라이머",
        group = MuscleGroup.FULL_BODY,
        moveType = MoveType.REPS,
        targets = "전신·코어",
        formPoints = listOf(
            "플랭크 자세에서 무릎을 가슴으로 당긴다",
            "엉덩이가 너무 뜨지 않게",
            "빠르게 번갈아 당긴다"
        ),
        defaultReps = 20,
        quietAlternative = "무릎을 천천히 당기는 '슬로우 클라이머'로 바꾸면 발소리가 나지 않습니다",
        breathingTip = "무릎을 당길 때마다 짧게 내쉬고, 엉덩이는 낮게 유지하세요",
        hasSampleVideo = true,
        met = 8.0f
    )

    val burpee = Exercise(
        id = "burpee",
        name = "버피",
        group = MuscleGroup.FULL_BODY,
        moveType = MoveType.REPS,
        targets = "전신·지구력",
        formPoints = listOf(
            "스쿼트 → 손 짚고 발 뻗기 → 다시 모으기",
            "일어나며 가볍게 점프",
            "지칠 땐 점프 없이 일어서기"
        ),
        defaultReps = 10,
        quietAlternative = "점프 대신 스쿼트 + 스텝 플랭크로 바꾸면 아랫집 소리 걱정이 없습니다",
        hasSampleVideo = true,
        breathingTip = "내려갈 때 들이마시고, 일어나 점프할 때 크게 내쉬세요",
        met = 10.0f
    )

    // ---------------- 댄스 4종 (v0.4.5 신규) ----------------

    val shuffleDance = Exercise(
        id = "shuffle_dance",
        name = "셔플 댄스",
        group = MuscleGroup.DANCE,
        moveType = MoveType.TIME,
        targets = "전신·심폐·리듬감",
        formPoints = listOf(
            "한 발은 앞, 반대 발은 뒤로 번갈아 밀며 무릎을 가볍게 든다",
            "발끝으로 살짝 옮기되 발바닥을 끌지 않아 소리를 죽인다",
            "팔은 다리와 반대 방향으로 흔들어 상체 리듬을 살린다"
        ),
        defaultSeconds = 45,
        quietAlternative = "점프를 빼고 '제자리 스텝 셔플'로 바꾸면 아랫집 소리 없이 같은 리듬을 탈 수 있어요",
        hasSampleVideo = true,
        breathingTip = "박자에 맞춰 짧게 들이마시고 길게 내쉬며 리듬을 유지하세요",
        met = 6.5f,
        lowBackNote = "허리를 젖히지 말고 배에 힘을 준 채 상체를 세워 리듬을 타요"
    )

    val rhythmStepTouch = Exercise(
        id = "rhythm_step_touch",
        name = "리듬 스텝 터치",
        group = MuscleGroup.DANCE,
        moveType = MoveType.TIME,
        targets = "전신·심폐·옆구리",
        formPoints = listOf(
            "한 발을 옆으로 내딛고 반대 발을 끌어와 가볍게 터치한다",
            "무릎은 항상 살짝 굽힌 채 골반을 좌우로 흔든다",
            "팔은 어깨 높이에서 좌우로 크게 흔들어 준다"
        ),
        defaultSeconds = 45,
        quietAlternative = "발을 끌지 않고 한 발씩 들어 옮기면 소리 없이 할 수 있어요",
        hasSampleVideo = true,
        breathingTip = "옆으로 내딛을 때 들이마시고, 발을 모으며 내쉬세요",
        met = 5.0f
    )

    val grapevineStep = Exercise(
        id = "grapevine_step",
        name = "그래이프바인 스텝",
        group = MuscleGroup.DANCE,
        moveType = MoveType.TIME,
        targets = "전신·하체 협응·심폐",
        formPoints = listOf(
            "옆으로 한 발 내딛고, 반대 발을 앞뒤로 교차해 붙인다",
            "골반과 어깨는 정면을 유지하고 무릎은 가볍게 굽힌다",
            "교차할 때 발이 꼬이지 않게 한 박자씩 천천히 옮긴다"
        ),
        defaultSeconds = 45,
        quietAlternative = "점프 없이 발만 교차해 옮기는 동작이라 층간 소음이 거의 없습니다",
        hasSampleVideo = true,
        breathingTip = "한 걸음마다 끊지 말고 네 박자에 맞춰 길게 호흡하세요",
        met = 5.5f
    )

    val bounceCardioDance = Exercise(
        id = "bounce_cardio_dance",
        name = "바운스 카디오 댄스",
        group = MuscleGroup.DANCE,
        moveType = MoveType.TIME,
        targets = "전신·심폐·엉덩이",
        formPoints = listOf(
            "무릎을 굽혔다 펴며 제자리에서 가볍게 바운스한다",
            "팔은 머리 위까지 올렸다 내리며 리듬을 크게 만든다",
            "착지할 때 무릎을 살짝 굽혀 발소리를 줄인다"
        ),
        defaultSeconds = 45,
        quietAlternative = "점프 대신 '카프 바운스'(뒤꿈치만 들었다 내리기)로 바꾸면 층간 소음 없이 심폐를 자극해요",
        hasSampleVideo = true,
        breathingTip = "올라갈 때 내쉬고 바운스에서 가볍게 들이마시며 리듬을 타세요",
        met = 7.0f,
        lowBackNote = "허리를 젖히지 말고 갈비뼈를 살짝 말아 배에 힘을 유지하세요"
    )

    // ---------------- 아령 5종 (v0.2.0 신규) ----------------

    val dumbbellSquat = Exercise(
        id = "dumbbell_squat",
        name = "덤벨 고블릿 스쿼트",
        group = MuscleGroup.LOWER,
        moveType = MoveType.REPS,
        targets = "허벅지·엉덩이",
        formPoints = listOf(
            "덤벨 한 개를 가슴 앞에 세로로 잡는다",
            "팔꿈치는 몸에 붙이고 가슴을 편 채 앉는다",
            "무릎은 발끝 방향, 엉덩이는 뒤로"
        ),
        defaultReps = 10,
        quietAlternative = "천천히 앉고 일어나면 소리 없이 할 수 있습니다",
        equipment = Equipment.DUMBBELL,
        hasSampleVideo = true,
        breathingTip = "앉을 때 들이마시고, 일어나며 내쉬세요",
        met = 5.5f,
        lowBackFriendly = true,
        lowBackNote = "덤벨을 가슴 가까이 붙여 들면 허리 부담이 크게 줄어요"
    )

    val dumbbellShoulderPress = Exercise(
        id = "dumbbell_shoulder_press",
        name = "덤벨 숄더프레스",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "어깨·삼두",
        formPoints = listOf(
            "덤벨을 귀 옆 높이로 들고 손바닥은 앞을 향한다",
            "머리 위로 밀어 올리되 팔꿈치를 완전히 펴지 않는다",
            "허리를 젖히지 말고 배에 힘을 준다"
        ),
        defaultReps = 10,
        quietAlternative = "서서 하는 동작이라 소리가 거의 없습니다",
        equipment = Equipment.DUMBBELL,
        hasSampleVideo = true,
        breathingTip = "밀어 올릴 때 내쉬고, 내릴 때 들이마셔요",
        met = 5.0f,
        lowBackFriendly = true,
        lowBackNote = "갈비뼈가 들리지 않게 배에 힘을 주고 서서 하면 허리가 편해요"
    )

    val dumbbellCurl = Exercise(
        id = "dumbbell_curl",
        name = "덤벨 바이셉스 컬",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "이두·전완",
        formPoints = listOf(
            "팔을 몸 옆에 붙이고 덤벨을 든다",
            "팔꿈치를 고정한 채 손목만 들어 올린다",
            "내릴 때 천천히, 몸을 흔들지 않는다"
        ),
        defaultReps = 12,
        quietAlternative = "팔만 움직이는 동작이라 소음이 없습니다",
        equipment = Equipment.DUMBBELL,
        hasSampleVideo = true,
        breathingTip = "들어 올릴 때 내쉬고, 내리며 들이마셔요",
        met = 3.5f,
        lowBackFriendly = true
    )

    val dumbbellBentOverRow = Exercise(
        id = "dumbbell_bent_over_row",
        name = "덤벨 벤트오버 로우",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "등·이두",
        formPoints = listOf(
            "상체를 45도 앞으로 숙이고 허리를 편다",
            "덤벨을 갈비뼈 옆으로 당긴다",
            "어깨를 으쓱하지 말고 날개뼈를 모은다"
        ),
        defaultReps = 10,
        quietAlternative = "덤벨을 천천히 내리고 당기면 아파트에서도 무리 없습니다",
        equipment = Equipment.DUMBBELL,
        hasSampleVideo = true,
        breathingTip = "당길 때 내쉬고, 내릴 때 들이마셔요",
        met = 5.5f,
        lowBackNote = "허리를 굽히지 말고 가슴을 편 채 엉덩이를 뒤로 빼세요"
    )

    val dumbbellDeadlift = Exercise(
        id = "dumbbell_deadlift",
        name = "덤벨 루마니안 데드리프트",
        group = MuscleGroup.LOWER,
        moveType = MoveType.REPS,
        targets = "엉덩이·햄스트링·허리",
        formPoints = listOf(
            "덤벨을 허벅지 앞에 들고 무릎을 살짝 굽힌다",
            "엉덩이를 뒤로 빼며 덤벨을 정강이 쪽으로 내린다",
            "허리를 중립으로 유지하고 엉덩이로 일어선다"
        ),
        defaultReps = 10,
        quietAlternative = "덤벨을 바닥에 내려놓지 않고 천천히 하면 소음이 적습니다",
        equipment = Equipment.DUMBBELL,
        hasSampleVideo = true,
        breathingTip = "내릴 때 들이마시고, 일어서며 내쉬세요",
        met = 6.0f,
        lowBackNote = "허리를 굽히지 말고 가슴을 편 채 엉덩이를 뒤로 빼세요"
    )

    val dumbbellLateralRaise = Exercise(
        id = "dumbbell_lateral_raise",
        name = "덤벨 레터럴 레이즈",
        group = MuscleGroup.UPPER,
        moveType = MoveType.REPS,
        targets = "어깨 옆·승모근",
        formPoints = listOf(
            "덤벨을 몸 옆에 들고 팔꿈치를 살짝 굽힌다",
            "팔을 어깨 높이까지 옆으로 들어 올린다",
            "어깨를 으쓱하지 말고 천천히 내린다"
        ),
        defaultReps = 12,
        quietAlternative = "무게를 가볍게 하고 천천히 들면 소리가 거의 없습니다",
        equipment = Equipment.DUMBBELL,
        hasSampleVideo = true,
        breathingTip = "들어 올릴 때 내쉬고, 내릴 때 들이마셔요",
        met = 3.5f,
        lowBackNote = "허리를 젖히지 말고 배에 힘을 주고 서서 하세요"
    )

    val dumbbellRussianTwist = Exercise(
        id = "dumbbell_russian_twist",
        name = "덤벨 러시안 트위스트",
        group = MuscleGroup.CORE,
        moveType = MoveType.REPS,
        targets = "옆구리·복부",
        formPoints = listOf(
            "앉아서 무릎을 굽히고 상체를 살짝 뒤로 젖힌다",
            "덤벨을 두 손으로 잡고 좌우로 돌린다",
            "팔이 아니라 갈비뼈를 돌린다는 느낌으로"
        ),
        defaultReps = 16,
        quietAlternative = "바닥에 앉아 천천히 돌리면 소리가 나지 않습니다",
        equipment = Equipment.DUMBBELL,
        hasSampleVideo = true,
        breathingTip = "몸을 돌릴 때 내쉬고, 가운데로 올 때 들이마셔요",
        met = 4.0f,
        lowBackNote = "허리를 말아 둥글게 만들고 돌리면 허리 부담이 줄어요"
    )

    /** 홈에 노출되는 순서: 맨몸 하체 → 상체 → 코어 → 전신 → 댄스, 이어서 아령 7종. */
    val all: List<Exercise> = listOf(
        squat, lunge, wideSquat, sideLunge, wallSit, gluteBridge, calfRaise,
        pushUp, pikePushUp, superman, chairDips, shoulderTap,
        crunch, legRaise, plank, bicycleCrunch, birdDog, deadBug, sidePlank,
        jumpingJack, mountainClimber, burpee, highKnees,
        shuffleDance, rhythmStepTouch, grapevineStep, bounceCardioDance,
        dumbbellSquat, dumbbellShoulderPress, dumbbellCurl, dumbbellBentOverRow,
        dumbbellDeadlift, dumbbellLateralRaise, dumbbellRussianTwist
    )

    /** 아령 운동 7종. */
    val dumbbells: List<Exercise> = all.filter { it.isDumbbell }

    /** 댄스 유산소 4종(기본 동작 분할 연습 대상). */
    val dances: List<Exercise> = all.filter { it.group == MuscleGroup.DANCE }

    /** 허리 부담 적은 운동(필터·배지). */
    val lowBackFriendly: List<Exercise> = all.filter { it.lowBackFriendly }

    val totalCount: Int get() = all.size

    fun byId(id: String): Exercise? = all.firstOrNull { it.id == id }

    fun byGroup(group: MuscleGroup?): List<Exercise> =
        if (group == null) all else all.filter { it.group == group }

    fun byEquipment(equipment: Equipment?): List<Exercise> =
        if (equipment == null) all else all.filter { it.equipment == equipment }

    /**
     * 홈 화면 필터 3종(부위 · 장비 · 허리 부담 적은)을 한 번에 적용한다.
     * 모두 null/false면 전체 34종.
     */
    fun filtered(
        group: MuscleGroup? = null,
        equipment: Equipment? = null,
        lowBackOnly: Boolean = false
    ): List<Exercise> = all.filter { exercise ->
        (group == null || exercise.group == group) &&
            (equipment == null || exercise.equipment == equipment) &&
            (!lowBackOnly || exercise.lowBackFriendly)
    }

    /** 층간 소음 대체 동작이 준비된 종목 수(배지·토글 안내에 사용). */
    val quietFriendly: List<Exercise> = all.filter { it.quietAlternative != null }
}
