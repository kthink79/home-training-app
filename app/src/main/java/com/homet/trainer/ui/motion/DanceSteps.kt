package com.homet.trainer.ui.motion

/**
 * 댄스 종목의 주요 기본 동작(스텝) 하나.
 *
 * 트레이닝 화면에서 '전체' 대신 이 스텝만 골라 두면, 그 동작만 계속 반복하며
 * 박자와 자세를 익힐 수 있다(0.75x / 1.0x 속도 설정과 그대로 연동).
 *
 * @param id 운동 id 안에서 고유한 스텝 id (예: 셔플 댄스 → running_man)
 * @param name 화면 칩에 보이는 이름 (예: 러닝맨)
 * @param rhythm 박자 안내 한 줄 (예: "1·2에 오른발 앞, 3·4에 왼발 앞")
 * @param tip 이 스텝에서 특히 신경 쓸 자세 팁 한 줄
 * @param script 스텝 전용 모션 가이드 A↔B 자세
 */
data class DanceStep(
    val id: String,
    val name: String,
    val rhythm: String,
    val tip: String,
    val script: MotionScript
)

/**
 * 댄스 4종의 기본 동작 분할 연습 목록(v0.4.5).
 *
 * 셔플 댄스는 요청대로 러닝맨 / T스텝 / 킥&슬라이드 / 연결콤보 4단계,
 * 나머지 세 종목은 각 종목 특성에 맞는 3~4단계로 나눴다.
 * 스크립트는 Compose 없이 순수 Kotlin이라 단위 테스트에서 관절 좌표를 그대로 검증한다.
 */
object DanceSteps {

    // ---------------- 셔플 댄스 : 러닝맨 · T스텝 · 킥&슬라이드 · 연결콤보 ----------------

    private val runningMan = DanceStep(
        id = "running_man",
        name = "러닝맨",
        rhythm = "1·2에 오른무릎 들고, 3·4에 왼무릎 들기",
        tip = "무릎은 허리 높이까지, 반대 발은 뒤로 밀어 바닥을 민다",
        script = MotionScript(
            from = ExerciseMotions.STAND,
            to = Pose(
                hipY = 0.58f, lean = 6f,
                thighL = -34f, shinL = -26f,
                thighR = 72f, shinR = -18f,
                armL = 68f, foreL = 104f,
                armR = -64f, foreR = 36f
            ),
            note = "무릎을 들고 반대 발로 바닥을 민다"
        )
    )

    private val tStep = DanceStep(
        id = "t_step",
        name = "T스텝",
        rhythm = "1에 오른발 앞꿈치 터치, 2에 제자리, 3·4에 반대발",
        tip = "발끝이 아니라 앞꿈치로 톡 찍고 상체는 세운 채 골반만 살짝 튼다",
        script = MotionScript(
            from = ExerciseMotions.STAND,
            to = Pose(
                hipY = 0.585f, lean = 3f,
                thighL = 30f, shinL = 24f,
                thighR = -2f, shinR = 2f,
                armL = -40f, foreL = -20f,
                armR = 40f, foreR = 20f
            ),
            note = "한 발을 앞으로 내밀어 T자로 터치한다"
        )
    )

    private val kickSlide = DanceStep(
        id = "kick_slide",
        name = "킥&슬라이드",
        rhythm = "1·2에 발차기, 3·4에 뒤로 슬라이드",
        tip = "차는 다리는 무릎을 편 채 앞으로, 서 있는 발은 살짝 굽혀 중심을 잡는다",
        script = MotionScript(
            from = Pose(
                hipY = 0.60f, lean = -4f,
                thighL = -20f, shinL = -10f,
                thighR = 6f, shinR = -4f,
                armL = 20f, foreL = 60f,
                armR = -20f, foreR = -30f
            ),
            to = Pose(
                hipY = 0.60f, lean = -10f,
                thighL = 52f, shinL = 40f,
                thighR = 4f, shinR = -4f,
                armL = -60f, foreL = -20f,
                armR = 60f, foreR = 30f
            ),
            note = "앞으로 차고 뒤로 미끄러지듯 돌아온다"
        )
    )

    private val shuffleCombo = DanceStep(
        id = "shuffle_combo",
        name = "연결콤보",
        rhythm = "러닝맨 4박 → T스텝 4박을 한 세트로",
        tip = "동작이 바뀔 때 상체가 흔들리지 않게 배에 힘을 유지한다",
        script = MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 6f,
                thighL = 72f, shinL = -18f,
                thighR = -34f, shinR = -26f,
                armL = -64f, foreL = 36f,
                armR = 68f, foreR = 104f
            ),
            to = Pose(
                hipY = 0.585f, lean = 3f,
                thighL = 30f, shinL = 24f,
                thighR = -2f, shinR = 2f,
                armL = -40f, foreL = -20f,
                armR = 40f, foreR = 20f
            ),
            note = "러닝맨에서 T스텝으로 자연스럽게 넘어간다"
        )
    )

    // ---------------- 리듬 스텝 터치 : 사이드 터치 · 힙 스위치 · 리듬 콤보 ----------------

    private val sideTouch = DanceStep(
        id = "side_touch",
        name = "사이드 터치",
        rhythm = "1에 옆으로 내딛고, 2에 발 모아 터치",
        tip = "무릎은 항상 살짝 굽힌 채로, 발을 끌지 말고 들어 옮긴다",
        script = MotionScript(
            from = ExerciseMotions.STAND,
            to = Pose(
                hipX = 0.54f, hipY = 0.585f, lean = 2f,
                thighL = -26f, shinL = 8f,
                thighR = 26f, shinR = -6f,
                armL = -88f, foreL = -92f,
                armR = 88f, foreR = 92f
            ),
            note = "옆으로 내딛고 발을 모아 터치한다"
        )
    )

    private val hipSwitch = DanceStep(
        id = "hip_switch",
        name = "힙 스위치",
        rhythm = "1·2에 골반 오른쪽, 3·4에 왼쪽",
        tip = "어깨는 정면을 유지하고 골반만 좌우로 민다",
        script = MotionScript(
            from = Pose(
                hipX = 0.45f, hipY = 0.585f, lean = 2f,
                thighL = -18f, shinL = -4f,
                thighR = 14f, shinR = -6f,
                armL = -60f, foreL = -50f,
                armR = 50f, foreR = 40f
            ),
            to = Pose(
                hipX = 0.55f, hipY = 0.585f, lean = 2f,
                thighL = -14f, shinL = -6f,
                thighR = 18f, shinR = -4f,
                armL = -50f, foreL = -40f,
                armR = 60f, foreR = 50f
            ),
            note = "골반을 좌우로 밀며 팔을 반대로 흔든다"
        )
    )

    private val rhythmCombo = DanceStep(
        id = "rhythm_combo",
        name = "리듬 콤보",
        rhythm = "사이드 터치 4박 → 힙 스위치 4박",
        tip = "터치할 때 어깨를 으쓱하지 말고 팔은 힘을 뺀 채 크게 흔든다",
        script = MotionScript(
            from = Pose(
                hipX = 0.54f, hipY = 0.585f, lean = 2f,
                thighL = -26f, shinL = 8f,
                thighR = 26f, shinR = -6f,
                armL = -88f, foreL = -92f,
                armR = 88f, foreR = 92f
            ),
            to = Pose(
                hipX = 0.46f, hipY = 0.585f, lean = 2f,
                thighL = 10f, shinL = -6f,
                thighR = -8f, shinR = -4f,
                armL = -30f, foreL = 30f,
                armR = 30f, foreR = -30f
            ),
            note = "사이드 터치에서 힙 스위치로 이어 간다"
        )
    )

    // ---------------- 그래이프바인 스텝 : 프론트 크로스 · 백 크로스 · 사이드 포인트 · 콤보 ----------------

    private val frontCross = DanceStep(
        id = "front_cross",
        name = "프론트 크로스",
        rhythm = "1에 옆으로, 2에 반대발을 앞으로 교차",
        tip = "교차하는 발이 서 있는 발보다 앞쪽으로 지나가게 한다",
        script = MotionScript(
            from = ExerciseMotions.STAND,
            to = Pose(
                hipX = 0.52f, hipY = 0.58f, lean = 2f,
                thighL = 24f, shinL = -6f,
                thighR = -12f, shinR = -8f,
                armL = -62f, foreL = -20f,
                armR = 56f, foreR = 16f
            ),
            note = "한 발을 앞쪽으로 교차해 붙인다"
        )
    )

    private val backCross = DanceStep(
        id = "back_cross",
        name = "백 크로스",
        rhythm = "1에 옆으로, 2에 반대발을 뒤로 교차",
        tip = "뒤로 교차할 때 무릎이 안쪽으로 모이지 않게 발끝 방향을 유지한다",
        script = MotionScript(
            from = ExerciseMotions.STAND,
            to = Pose(
                hipX = 0.48f, hipY = 0.58f, lean = 2f,
                thighL = -22f, shinL = -8f,
                thighR = 16f, shinR = -6f,
                armL = -20f, foreL = 40f,
                armR = 20f, foreR = -40f
            ),
            note = "한 발을 뒤쪽으로 교차해 붙인다"
        )
    )

    private val sidePoint = DanceStep(
        id = "side_point",
        name = "사이드 포인트",
        rhythm = "1·2에 옆으로 내딛고, 3·4에 발끝 포인트",
        tip = "포인트하는 발은 무릎을 펴고 발끝만 바닥에 살짝 댄다",
        script = MotionScript(
            from = Pose(
                hipX = 0.44f, hipY = 0.58f, lean = 2f,
                thighL = -8f, shinL = -6f,
                thighR = 12f, shinR = -8f,
                armL = -70f, foreL = -60f,
                armR = 40f, foreR = 10f
            ),
            to = Pose(
                hipX = 0.56f, hipY = 0.58f, lean = 2f,
                thighL = -34f, shinL = -10f,
                thighR = 6f, shinR = -4f,
                armL = -40f, foreL = -10f,
                armR = 70f, foreR = 60f
            ),
            note = "옆으로 내딛고 반대 발끝으로 바닥을 짚는다"
        )
    )

    private val grapevineCombo = DanceStep(
        id = "grapevine_combo",
        name = "그래이프바인 콤보",
        rhythm = "옆 → 앞 교차 → 옆 → 뒤 교차, 8박 한 세트",
        tip = "네 걸음 동안 골반과 어깨가 정면을 계속 유지하게 한다",
        script = MotionScript(
            from = Pose(
                hipX = 0.52f, hipY = 0.58f, lean = 2f,
                thighL = 24f, shinL = -6f,
                thighR = -12f, shinR = -8f,
                armL = -62f, foreL = -20f,
                armR = 56f, foreR = 16f
            ),
            to = Pose(
                hipX = 0.48f, hipY = 0.58f, lean = 2f,
                thighL = -22f, shinL = -8f,
                thighR = 16f, shinR = -6f,
                armL = -20f, foreL = 40f,
                armR = 20f, foreR = -40f
            ),
            note = "앞 교차와 뒤 교차를 이어 8박으로 묶는다"
        )
    )

    // ---------------- 바운스 카디오 댄스 : 니 바운스 · 암 펌프 · 점프 바운스 · 콤보 ----------------

    private val kneeBounce = DanceStep(
        id = "knee_bounce",
        name = "니 바운스",
        rhythm = "1·2에 무릎 굽히고, 3·4에 펴기",
        tip = "무릎이 발끝보다 안쪽으로 들어가지 않게 엉덩이로 바닥을 민다",
        script = MotionScript(
            from = Pose(
                hipY = 0.56f, lean = 2f,
                thighL = -5f, shinL = 3f,
                thighR = 5f, shinR = -3f,
                armL = -20f, foreL = 20f,
                armR = 20f, foreR = -20f
            ),
            to = Pose(
                hipY = 0.64f, lean = 8f,
                thighL = 34f, shinL = -30f,
                thighR = 38f, shinR = -34f,
                armL = 36f, foreL = 96f,
                armR = 42f, foreR = 102f
            ),
            note = "무릎을 굽혔다 페며 상하로 바운스한다"
        )
    )

    private val armPump = DanceStep(
        id = "arm_pump",
        name = "암 펌프",
        rhythm = "1·2에 팔 아래로, 3·4에 머리 위로",
        tip = "팔을 올릴 때 갈비뼈가 들리지 않게 배에 힘을 유지한다",
        script = MotionScript(
            from = Pose(
                hipY = 0.60f, lean = 2f,
                thighL = 12f, shinL = -10f,
                thighR = 14f, shinR = -12f,
                armL = 40f, foreL = 92f,
                armR = 46f, foreR = 98f
            ),
            to = Pose(
                hipY = 0.60f, lean = 0f,
                thighL = 10f, shinL = -8f,
                thighR = 12f, shinR = -10f,
                armL = -150f, foreL = -156f,
                armR = 150f, foreR = 156f
            ),
            note = "팔을 아래에서 머리 위까지 크게 젓는다"
        )
    )

    private val jumpBounce = DanceStep(
        id = "jump_bounce",
        name = "점프 바운스",
        rhythm = "1에 굽히고, 2에 가볍게 점프, 3·4에 착지",
        tip = "착지할 때 발바닥 전체가 아니라 발볼부터 부드럽게 내려놓는다",
        script = MotionScript(
            from = Pose(
                hipY = 0.64f, lean = 6f,
                thighL = 34f, shinL = -30f,
                thighR = 38f, shinR = -34f,
                armL = 30f, foreL = 80f,
                armR = 36f, foreR = 86f
            ),
            to = Pose(
                hipY = 0.52f, lean = 0f, lift = -0.03f,
                thighL = -8f, shinL = 6f,
                thighR = 8f, shinR = -6f,
                armL = -140f, foreL = -148f,
                armR = 140f, foreR = 148f
            ),
            note = "굽혔다 가볍게 뛰어올랐다 착지한다"
        )
    )

    private val bounceCombo = DanceStep(
        id = "bounce_combo",
        name = "바운스 콤보",
        rhythm = "니 바운스 4박 → 암 펌프 4박",
        tip = "바운스 높이는 낮게, 팔 동작은 크게 해서 층간 소음을 줄인다",
        script = MotionScript(
            from = Pose(
                hipY = 0.64f, lean = 8f,
                thighL = 34f, shinL = -30f,
                thighR = 38f, shinR = -34f,
                armL = 36f, foreL = 96f,
                armR = 42f, foreR = 102f
            ),
            to = Pose(
                hipY = 0.60f, lean = 0f, lift = -0.015f,
                thighL = 8f, shinL = -6f,
                thighR = 10f, shinR = -8f,
                armL = -150f, foreL = -156f,
                armR = 150f, foreR = 156f
            ),
            note = "무릎 바운스에서 팔 펌프로 이어 간다"
        )
    )

    private val byExercise: Map<String, List<DanceStep>> = mapOf(
        "shuffle_dance" to listOf(runningMan, tStep, kickSlide, shuffleCombo),
        "rhythm_step_touch" to listOf(sideTouch, hipSwitch, rhythmCombo),
        "grapevine_step" to listOf(frontCross, backCross, sidePoint, grapevineCombo),
        "bounce_cardio_dance" to listOf(kneeBounce, armPump, jumpBounce, bounceCombo)
    )

    /** 이 운동의 기본 동작 목록(댄스가 아니면 빈 목록). */
    fun forExercise(exerciseId: String): List<DanceStep> = byExercise[exerciseId].orEmpty()

    /** 기본 동작이 정의된 댄스 종목인지. */
    fun has(exerciseId: String): Boolean = byExercise.containsKey(exerciseId)

    /** 운동 id + 스텝 id로 스텝 하나를 찾는다. */
    fun step(exerciseId: String, stepId: String): DanceStep? =
        forExercise(exerciseId).firstOrNull { it.id == stepId }

    /** 기본 동작이 정의된 댄스 종목 수. */
    val exerciseCount: Int get() = byExercise.size

    /** 전체 스텝 수(테스트·요약용). */
    val totalSteps: Int get() = byExercise.values.sumOf { it.size }
}
