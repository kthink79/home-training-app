package com.homet.trainer.data

/** 운동 부위 분류. 홈 화면의 필터 탭과 1:1로 대응한다. */
enum class MuscleGroup(val label: String, val emoji: String) {
    LOWER("하체", "🦵"),
    UPPER("상체", "💪"),
    CORE("코어", "🧘"),
    FULL_BODY("전신·유산소", "🔥")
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
 * @param hasSampleVideo 앱에 실제 영상이 들어 있는 종목인지(현재 스쿼트 1종)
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
    val hasSampleVideo: Boolean = false
) {
    val isTimeBased: Boolean get() = moveType == MoveType.TIME

    /** 카드에 표시할 기본 목표 문구. */
    val defaultGoalLabel: String
        get() = if (isTimeBased) "${defaultSeconds}초" else "${defaultReps}회"
}

/**
 * 맨몸 홈트 14종 목록.
 * 부위: 하체 4 · 상체 3 · 코어 4 · 전신·유산소 3 = 14종.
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
        hasSampleVideo = true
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
        defaultReps = 10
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
        quietAlternative = "발을 바닥에 붙인 채로 하는 기본 브릿지라 소리가 거의 없습니다"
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
        quietAlternative = "뒤꿈치를 천천히 내려 착지 소리를 줄이면 아파트에서도 무리 없습니다"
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
        defaultReps = 10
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
        defaultReps = 8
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
        quietAlternative = "바닥에 엎드린 자세라 소음이 없습니다"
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
        quietAlternative = "바닥에서 하는 동작이라 소음이 거의 없습니다"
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
        quietAlternative = "천천히 내리는 동작만 지켜도 소리가 나지 않습니다"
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
        quietAlternative = "정지 자세라 소음이 전혀 없습니다"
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
        defaultReps = 12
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
        quietAlternative = "제자리 사이드 스텝으로 팔만 크게 벌려 뛰지 않아도 같은 효과"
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
        quietAlternative = "무릎을 천천히 당기는 '슬로우 클라이머'로 바꾸면 발소리가 나지 않습니다"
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
        quietAlternative = "점프 대신 스쿼트 + 스텝 플랭크로 바꾸면 아랫집 소리 걱정이 없습니다"
    )

    /** 홈에 노출되는 순서: 하체 → 상체 → 코어 → 전신. */
    val all: List<Exercise> = listOf(
        squat, lunge, gluteBridge, calfRaise,
        pushUp, pikePushUp, superman,
        crunch, legRaise, plank, bicycleCrunch,
        jumpingJack, mountainClimber, burpee
    )

    fun byId(id: String): Exercise? = all.firstOrNull { it.id == id }

    fun byGroup(group: MuscleGroup?): List<Exercise> =
        if (group == null) all else all.filter { it.group == group }

    /** 층간 소음 대체 동작이 준비된 종목 수(배지·토글 안내에 사용). */
    val quietFriendly: List<Exercise> = all.filter { it.quietAlternative != null }
}
