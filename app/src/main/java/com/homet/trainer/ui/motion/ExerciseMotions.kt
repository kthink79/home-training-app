package com.homet.trainer.ui.motion

/**
 * 14종 운동의 모션 가이드 반복 동작.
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
        )
    )

    private val fallback = MotionScript(from = STAND, to = STAND.copy(hipY = 0.66f, lean = 12f), note = "천천히 따라 해 보세요")

    fun forExercise(id: String): MotionScript = scripts[id] ?: fallback
}
