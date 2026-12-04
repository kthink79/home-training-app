package com.homet.trainer.ui.motion

/**
 * 34종 운동의 모션 가이드 반복 동작(댄스 4종 포함).
 * 영상이 아직 없는 종목은 이 A↔B 자세를 캐릭터 색으로 부드럽게 오가며 보여 준다.
 * (영상이 추가되면 그 종목은 자동으로 영상 재생으로 바뀐다.)
 */
object ExerciseMotions {

    /** 기본 서 있는 자세. */
    val STAND = Pose(
        hipY = 0.58f,
        lean = 2f,
        thighL = -6f, shinL = 4f,
        thighR = 6f, shinR = -4f,
        armL = -12f, foreL = -6f,
        armR = 12f, foreR = 6f
    )

    private val scripts: Map<String, MotionScript> = mapOf(
        "squat" to MotionScript(
            from = STAND,
            to = Pose(
                hipY = 0.70f, lean = 20f,
                thighL = 40f, shinL = -40f,
                thighR = 46f, shinR = -44f,
                armL = 55f, foreL = 82f,
                armR = 62f, foreR = 86f
            ),
            note = "엉덩이를 뒤로 빼고 앉았다 일어난다"
        ),
        "lunge" to MotionScript(
            from = STAND,
            to = Pose(
                hipY = 0.63f, lean = 8f,
                thighL = -34f, shinL = -18f,
                thighR = 58f, shinR = -30f,
                armL = -14f, foreL = -8f,
                armR = 20f, foreR = 30f
            ),
            note = "앞무릎을 굽혀 내려갔다 올라온다"
        ),
        "glute_bridge" to MotionScript(
            from = Pose(
                hipX = 0.45f, hipY = 0.88f, lean = -90f,
                thighL = 150f, shinL = 20f,
                thighR = 155f, shinR = 25f,
                armL = -100f, foreL = -95f,
                armR = -95f, foreR = -90f
            ),
            to = Pose(
                hipX = 0.45f, hipY = 0.74f, lean = -95f,
                thighL = 80f, shinL = -6f,
                thighR = 85f, shinR = -2f,
                armL = -100f, foreL = -95f,
                armR = -95f, foreR = -90f
            ),
            note = "엉덩이로 바닥을 밀어 올린다"
        ),
        "calf_raise" to MotionScript(
            from = STAND,
            to = Pose(
                hipY = 0.58f, lean = 2f, lift = -0.035f,
                thighL = -6f, shinL = 4f,
                thighR = 6f, shinR = -4f,
                armL = -16f, foreL = -10f,
                armR = 16f, foreR = 10f
            ),
            note = "뒤꿈치를 들어 올렸다 천천히 내린다"
        ),
        "push_up" to MotionScript(
            from = Pose(
                hipX = 0.46f, hipY = 0.62f, lean = 80f,
                thighL = -49f, shinL = -49f,
                thighR = -45f, shinR = -45f,
                armL = 0f, foreL = 0f,
                armR = 3f, foreR = 1f
            ),
            to = Pose(
                hipX = 0.46f, hipY = 0.70f, lean = 80f,
                thighL = -79f, shinL = -52f,
                thighR = -75f, shinR = -48f,
                armL = 50f, foreL = -45f,
                armR = 53f, foreR = -43f
            ),
            note = "가슴을 바닥 가까이 내렸다 민다"
        ),
        "pike_push_up" to MotionScript(
            from = Pose(
                hipX = 0.42f, hipY = 0.48f, lean = 130f,
                thighL = -22f, shinL = -22f,
                thighR = -18f, shinR = -18f,
                armL = -9f, foreL = -6f,
                armR = -6f, foreR = -3f
            ),
            to = Pose(
                hipX = 0.42f, hipY = 0.52f, lean = 140f,
                thighL = -22f, shinL = -22f,
                thighR = -18f, shinR = -18f,
                armL = -34f, foreL = 35f,
                armR = -31f, foreR = 32f
            ),
            note = "정수리가 바닥을 향하게 내렸다 민다"
        ),
        "superman" to MotionScript(
            from = Pose(
                hipX = 0.45f, hipY = 0.82f, lean = 90f,
                thighL = -90f, shinL = -90f,
                thighR = -94f, shinR = -94f,
                armL = 90f, foreL = 86f,
                armR = 94f, foreR = 90f
            ),
            to = Pose(
                hipX = 0.45f, hipY = 0.82f, lean = 84f, lift = -0.015f,
                thighL = -102f, shinL = -108f,
                thighR = -98f, shinR = -104f,
                armL = 101f, foreL = 97f,
                armR = 105f, foreR = 101f
            ),
            note = "팔과 다리를 동시에 살짝 들어 올린다"
        ),
        "crunch" to MotionScript(
            from = Pose(
                hipX = 0.45f, hipY = 0.86f, lean = -90f,
                thighL = 150f, shinL = 25f,
                thighR = 155f, shinR = 30f,
                armL = -95f, foreL = -30f,
                armR = -90f, foreR = -25f
            ),
            to = Pose(
                hipX = 0.45f, hipY = 0.86f, lean = -48f,
                thighL = 150f, shinL = 25f,
                thighR = 155f, shinR = 30f,
                armL = -95f, foreL = -30f,
                armR = -90f, foreR = -25f
            ),
            note = "배에 힘을 주고 어깨를 띄운다"
        ),
        "leg_raise" to MotionScript(
            from = Pose(
                hipX = 0.45f, hipY = 0.86f, lean = -90f,
                thighL = 90f, shinL = 90f,
                thighR = 86f, shinR = 86f,
                armL = -90f, foreL = -90f,
                armR = -86f, foreR = -86f
            ),
            to = Pose(
                hipX = 0.45f, hipY = 0.86f, lean = -90f,
                thighL = 180f, shinL = 175f,
                thighR = 176f, shinR = 171f,
                armL = -90f, foreL = -90f,
                armR = -86f, foreR = -86f
            ),
            note = "다리를 들었다 천천히 내린다"
        ),
        "plank" to MotionScript(
            from = Pose(
                hipX = 0.46f, hipY = 0.64f, lean = 84f,
                thighL = -52f, shinL = -52f,
                thighR = -48f, shinR = -48f,
                armL = 4f, foreL = 62f,
                armR = 8f, foreR = 66f
            ),
            to = Pose(
                hipX = 0.46f, hipY = 0.63f, lean = 84f,
                thighL = -52f, shinL = -52f,
                thighR = -48f, shinR = -48f,
                armL = 3f, foreL = 60f,
                armR = 7f, foreR = 64f
            ),
            note = "머리·등·발끝을 한 줄로 유지한다"
        ),
        "bicycle_crunch" to MotionScript(
            from = Pose(
                hipX = 0.45f, hipY = 0.86f, lean = -55f,
                thighL = 120f, shinL = 60f,
                thighR = 175f, shinR = 150f,
                armL = -120f, foreL = 60f,
                armR = -60f, foreR = -120f
            ),
            to = Pose(
                hipX = 0.45f, hipY = 0.86f, lean = -55f,
                thighL = 175f, shinL = 150f,
                thighR = 120f, shinR = 60f,
                armL = -60f, foreL = -120f,
                armR = -120f, foreR = 60f
            ),
            note = "반대쪽 팔꿈치와 무릎을 가깝게"
        ),
        "jumping_jack" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 0f,
                thighL = -4f, shinL = -3f,
                thighR = 4f, shinR = 3f,
                armL = -12f, foreL = -6f,
                armR = 12f, foreR = 6f
            ),
            to = Pose(
                hipY = 0.58f, lean = 0f, lift = -0.03f,
                thighL = -34f, shinL = -22f,
                thighR = 34f, shinR = 22f,
                armL = -155f, foreL = -160f,
                armR = 155f, foreR = 160f
            ),
            note = "팔을 위로, 다리를 옆으로 벌린다"
        ),
        "mountain_climber" to MotionScript(
            from = Pose(
                hipX = 0.46f, hipY = 0.62f, lean = 80f,
                thighL = -49f, shinL = -49f,
                thighR = 70f, shinR = -40f,
                armL = 0f, foreL = 0f,
                armR = 3f, foreR = 1f
            ),
            to = Pose(
                hipX = 0.46f, hipY = 0.62f, lean = 80f,
                thighL = 70f, shinL = -40f,
                thighR = -49f, shinR = -49f,
                armL = 0f, foreL = 0f,
                armR = 3f, foreR = 1f
            ),
            note = "플랭크에서 무릎을 번갈아 당긴다"
        ),
        "burpee" to MotionScript(
            from = STAND,
            to = Pose(
                hipY = 0.74f, lean = 30f,
                thighL = 55f, shinL = -55f,
                thighR = 60f, shinR = -58f,
                armL = 40f, foreL = 60f,
                armR = 46f, foreR = 64f
            ),
            note = "앉았다 일어나며 가볍게 점프"
        ),
        "dumbbell_squat" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 2f,
                thighL = -6f, shinL = 4f,
                thighR = 6f, shinR = -4f,
                armL = 18f, foreL = 78f,
                armR = 22f, foreR = 82f
            ),
            to = Pose(
                hipY = 0.70f, lean = 18f,
                thighL = 40f, shinL = -40f,
                thighR = 46f, shinR = -44f,
                armL = 24f, foreL = 84f,
                armR = 28f, foreR = 88f
            ),
            note = "덤벨을 가슴 앞에 들고 앉았다 일어난다"
        ),
        "dumbbell_shoulder_press" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 0f,
                thighL = -5f, shinL = 3f,
                thighR = 5f, shinR = -3f,
                armL = 82f, foreL = 168f,
                armR = 88f, foreR = 172f
            ),
            to = Pose(
                hipY = 0.58f, lean = 0f,
                thighL = -5f, shinL = 3f,
                thighR = 5f, shinR = -3f,
                armL = -150f, foreL = -158f,
                armR = 150f, foreR = 158f
            ),
            note = "덤벨을 머리 위로 밀어 올렸다 내린다"
        ),
        "dumbbell_curl" to MotionScript(
            from = STAND.copy(armL = -4f, foreL = 6f, armR = 4f, foreR = -6f),
            to = STAND.copy(armL = 2f, foreL = 132f, armR = 6f, foreR = 128f),
            note = "팔꿈치를 고정한 채 덤벨을 들어 올린다"
        ),
        "dumbbell_bent_over_row" to MotionScript(
            from = Pose(
                hipY = 0.62f, lean = 52f,
                thighL = -22f, shinL = -44f,
                thighR = -18f, shinR = -40f,
                armL = 6f, foreL = 10f,
                armR = 10f, foreR = 14f
            ),
            to = Pose(
                hipY = 0.62f, lean = 54f,
                thighL = -22f, shinL = -44f,
                thighR = -18f, shinR = -40f,
                armL = -32f, foreL = -118f,
                armR = -28f, foreR = -114f
            ),
            note = "상체를 숙인 채 덤벨을 갈비뼈 옆으로 당긴다"
        ),
        "dumbbell_deadlift" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 2f,
                thighL = -5f, shinL = 3f,
                thighR = 5f, shinR = -3f,
                armL = 2f, foreL = 4f,
                armR = 6f, foreR = 8f
            ),
            to = Pose(
                hipY = 0.66f, lean = 54f,
                thighL = -26f, shinL = -46f,
                thighR = -22f, shinR = -42f,
                armL = 4f, foreL = 6f,
                armR = 8f, foreR = 10f
            ),
            note = "엉덩이를 뒤로 빼며 덤벨을 다리 앞으로 내린다"
        ),
        "wide_squat" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 2f,
                thighL = -22f, shinL = 6f,
                thighR = 22f, shinR = -6f,
                armL = 80f, foreL = 88f,
                armR = 84f, foreR = 92f
            ),
            to = Pose(
                hipY = 0.70f, lean = 16f,
                thighL = 40f, shinL = -34f,
                thighR = 46f, shinR = -38f,
                armL = 86f, foreL = 92f,
                armR = 90f, foreR = 96f
            ),
            note = "발을 넓게 벌리고 앉았다 일어난다"
        ),
        "side_lunge" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 2f,
                thighL = -16f, shinL = 6f,
                thighR = 16f, shinR = -6f,
                armL = 70f, foreL = 80f,
                armR = 74f, foreR = 84f
            ),
            to = Pose(
                hipY = 0.72f, lean = 10f,
                thighL = 62f, shinL = -54f,
                thighR = -52f, shinR = -8f,
                armL = 74f, foreL = 84f,
                armR = 78f, foreR = 88f
            ),
            note = "옆으로 내딛고 앉았다 일어난다"
        ),
        "wall_sit" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = -2f,
                thighL = -4f, shinL = 3f,
                thighR = 4f, shinR = -3f,
                armL = 30f, foreL = 44f,
                armR = 34f, foreR = 48f
            ),
            to = Pose(
                hipY = 0.70f, lean = -2f,
                thighL = 86f, shinL = 2f,
                thighR = 90f, shinR = -2f,
                armL = 36f, foreL = 50f,
                armR = 40f, foreR = 54f
            ),
            note = "등을 벽에 붙이고 허벅지가 바닥과 평행하게 버틴다"
        ),
        "chair_dips" to MotionScript(
            from = Pose(
                hipY = 0.64f, lean = 8f,
                thighL = 76f, shinL = 8f,
                thighR = 80f, shinR = 4f,
                armL = -150f, foreL = -60f,
                armR = -146f, foreR = -56f
            ),
            to = Pose(
                hipY = 0.74f, lean = 4f,
                thighL = 74f, shinL = 6f,
                thighR = 78f, shinR = 2f,
                armL = -118f, foreL = -70f,
                armR = -114f, foreR = -66f
            ),
            note = "의자에 손을 짚고 팔꿈치를 굽혀 내려갔다 올라온다"
        ),
        "shoulder_tap" to MotionScript(
            from = Pose(
                hipX = 0.46f, hipY = 0.62f, lean = 80f,
                thighL = -49f, shinL = -49f,
                thighR = -45f, shinR = -45f,
                armL = 2f, foreL = 2f,
                armR = 5f, foreR = 3f
            ),
            to = Pose(
                hipX = 0.46f, hipY = 0.62f, lean = 80f,
                thighL = -49f, shinL = -49f,
                thighR = -45f, shinR = -45f,
                armL = 46f, foreL = 84f,
                armR = 5f, foreR = 3f
            ),
            note = "플랭크에서 한 손으로 반대쪽 어깨를 짚는다"
        ),
        "bird_dog" to MotionScript(
            from = Pose(
                hipX = 0.50f, hipY = 0.62f, lean = 90f,
                thighL = 2f, shinL = -2f,
                thighR = -2f, shinR = 2f,
                armL = 0f, foreL = 0f,
                armR = 3f, foreR = 1f
            ),
            to = Pose(
                hipX = 0.50f, hipY = 0.62f, lean = 90f,
                thighL = 2f, shinL = -2f,
                thighR = -92f, shinR = -90f,
                armL = 92f, foreL = 90f,
                armR = 3f, foreR = 1f
            ),
            note = "한 팔과 반대쪽 다리를 길게 뻗는다"
        ),
        "dead_bug" to MotionScript(
            from = Pose(
                hipX = 0.45f, hipY = 0.88f, lean = -90f,
                thighL = 178f, shinL = 88f,
                thighR = 174f, shinR = 84f,
                armL = -178f, foreL = -176f,
                armR = 178f, foreR = 176f
            ),
            to = Pose(
                hipX = 0.45f, hipY = 0.88f, lean = -90f,
                thighL = 178f, shinL = 88f,
                thighR = 104f, shinR = 98f,
                armL = -92f, foreL = -90f,
                armR = 178f, foreR = 176f
            ),
            note = "허리를 바닥에 붙인 채 팔과 반대 다리를 뻗는다"
        ),
        "side_plank" to MotionScript(
            from = Pose(
                hipX = 0.46f, hipY = 0.78f, lean = 84f,
                thighL = -62f, shinL = -60f,
                thighR = -58f, shinR = -56f,
                armL = 18f, foreL = 64f,
                armR = 22f, foreR = 68f
            ),
            to = Pose(
                hipX = 0.46f, hipY = 0.66f, lean = 86f,
                thighL = -62f, shinL = -60f,
                thighR = -58f, shinR = -56f,
                armL = 16f, foreL = 62f,
                armR = 20f, foreR = 66f
            ),
            note = "옆으로 누워 엉덩이를 띄우고 한 줄로 버틴다"
        ),
        "high_knees" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 2f,
                thighL = 94f, shinL = 40f,
                thighR = -8f, shinR = 4f,
                armL = -60f, foreL = 40f,
                armR = 60f, foreR = 110f
            ),
            to = Pose(
                hipY = 0.58f, lean = 2f,
                thighL = -8f, shinL = 4f,
                thighR = 94f, shinR = 40f,
                armL = 60f, foreL = 110f,
                armR = -60f, foreR = 40f
            ),
            note = "무릎을 허리 높이까지 번갈아 올린다"
        ),
        "dumbbell_lateral_raise" to MotionScript(
            from = STAND.copy(armL = -8f, foreL = -6f, armR = 8f, foreR = 6f),
            to = STAND.copy(armL = -86f, foreL = -88f, armR = 86f, foreR = 88f),
            note = "덤벨을 어깨 높이까지 옆으로 들어 올린다"
        ),
        "dumbbell_russian_twist" to MotionScript(
            from = Pose(
                hipX = 0.45f, hipY = 0.80f, lean = -58f,
                thighL = 128f, shinL = 40f,
                thighR = 132f, shinR = 44f,
                armL = 72f, foreL = 104f,
                armR = 76f, foreR = 108f
            ),
            to = Pose(
                hipX = 0.45f, hipY = 0.80f, lean = -58f,
                thighL = 128f, shinL = 40f,
                thighR = 132f, shinR = 44f,
                armL = 26f, foreL = 66f,
                armR = 112f, foreR = 148f
            ),
            note = "덤벨을 잡고 갈비뼈를 좌우로 돌린다"
        ),
        // ---------------- 댄스 4종 (v0.4.5) ----------------
        "shuffle_dance" to MotionScript(
            from = Pose(
                hipY = 0.58f, lean = 6f,
                thighL = 72f, shinL = -18f,
                thighR = -34f, shinR = -26f,
                armL = -64f, foreL = 36f,
                armR = 68f, foreR = 104f
            ),
            to = Pose(
                hipY = 0.58f, lean = 6f,
                thighL = -34f, shinL = -26f,
                thighR = 72f, shinR = -18f,
                armL = 68f, foreL = 104f,
                armR = -64f, foreR = 36f
            ),
            note = "한 발은 앞으로 들고 반대 발은 뒤로 밀며 번갈아 튄다"
        ),
        "rhythm_step_touch" to MotionScript(
            from = Pose(
                hipX = 0.47f, hipY = 0.58f, lean = 2f,
                thighL = -6f, shinL = 4f,
                thighR = 6f, shinR = -4f,
                armL = -34f, foreL = -44f,
                armR = 34f, foreR = 44f
            ),
            to = Pose(
                hipX = 0.54f, hipY = 0.585f, lean = 2f,
                thighL = -26f, shinL = 8f,
                thighR = 26f, shinR = -6f,
                armL = -88f, foreL = -92f,
                armR = 88f, foreR = 92f
            ),
            note = "옆으로 내딛고 발을 터치하며 골반을 흔든다"
        ),
        "grapevine_step" to MotionScript(
            from = Pose(
                hipX = 0.48f, hipY = 0.58f, lean = 2f,
                thighL = 22f, shinL = -4f,
                thighR = -14f, shinR = -8f,
                armL = -70f, foreL = -30f,
                armR = 60f, foreR = 20f
            ),
            to = Pose(
                hipX = 0.52f, hipY = 0.58f, lean = 2f,
                thighL = -18f, shinL = -6f,
                thighR = 18f, shinR = -6f,
                armL = -40f, foreL = -100f,
                armR = 90f, foreR = 40f
            ),
            note = "옆으로 내딛고 반대 발을 앞뒤로 교차해 붙인다"
        ),
        "bounce_cardio_dance" to MotionScript(
            from = Pose(
                hipY = 0.64f, lean = 8f,
                thighL = 34f, shinL = -30f,
                thighR = 38f, shinR = -34f,
                armL = 36f, foreL = 96f,
                armR = 42f, foreR = 102f
            ),
            to = Pose(
                hipY = 0.56f, lean = 0f, lift = -0.02f,
                thighL = -5f, shinL = 3f,
                thighR = 5f, shinR = -3f,
                armL = -152f, foreL = -158f,
                armR = 152f, foreR = 158f
            ),
            note = "무릎을 굽혔다 페며 팔을 머리 위까지 올린다"
        )
    )

    private val fallback = MotionScript(from = STAND, to = STAND.copy(hipY = 0.66f, lean = 12f), note = "천천히 따라 해 보세요")

    fun forExercise(id: String): MotionScript = scripts[id] ?: fallback

    /** 이 id에 전용 모션 스크립트가 있는지(새 운동 누락 검사용). */
    fun has(id: String): Boolean = scripts.containsKey(id)

    /** 전용 스크립트가 준비된 운동 수. */
    val scriptedCount: Int get() = scripts.size
}
