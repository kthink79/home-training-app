package com.homet.trainer.data

/**
 * 목적별 30일 챌린지.
 *
 * 챌린지마다 고정 루틴(코스)을 가지고, 하루 한 번 완료하면 출석 도장이 찍힌다.
 * 진행률·출석 기록은 [ChallengeStore]가 저장한다.
 */
data class Challenge(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val focus: String,
    val level: String,
    val days: Int = 30,
    val routine: Routine
) {
    val estimatedMinutes: Int get() = routine.estimatedMinutes

    val totalSets: Int get() = routine.totalSets

    /** 카드에 한 줄로 보여 줄 운동 이름들. */
    val itemSummary: String
        get() = routine.items.joinToString(" · ") { item -> item.exercise?.name ?: item.exerciseId }

    val goalLabel: String get() = "${days}일 · 하루 ${estimatedMinutes}분"
}

/**
 * 챌린지 4종.
 * 모든 루틴 id는 `challenge_` 로 시작해 '나만의 루틴'과 겹치지 않는다.
 */
object ChallengeCatalog {

    val lowBackCore = Challenge(
        id = "ch_lowback_core30",
        name = "허리·코어 10분",
        emoji = "🧘",
        description = "허리를 중립으로 지키는 코어·둔근만 골라 매일 10분, 30일 동안 허리 중심을 잡아요.",
        focus = "코어·둔근",
        level = "초급",
        routine = Routine(
            id = "challenge_lowback_core30",
            name = "허리·코어 10분",
            description = "글루트 브릿지 → 플랭크 → 카프 레이즈 → 슈퍼맨",
            items = listOf(
                RoutineItem("glute_bridge", sets = 3, reps = 12, restSeconds = 25),
                RoutineItem("plank", sets = 2, seconds = 30, restSeconds = 25),
                RoutineItem("calf_raise", sets = 2, reps = 15, restSeconds = 20),
                RoutineItem("superman", sets = 2, reps = 10, restSeconds = 25)
            )
        )
    )

    val officeNeck = Challenge(
        id = "ch_office_neck30",
        name = "직장인 어깨·목 풀기",
        emoji = "💺",
        description = "책상에 오래 앉아 굳은 어깨와 등·목 주변을 열어 주는 상체 위주 8분 루틴이에요.",
        focus = "어깨·등",
        level = "초급",
        routine = Routine(
            id = "challenge_office_neck30",
            name = "직장인 어깨·목 풀기",
            description = "슈퍼맨 → 파이크 푸시업 → 플랭크 → 카프 레이즈",
            items = listOf(
                RoutineItem("superman", sets = 3, reps = 10, restSeconds = 20),
                RoutineItem("pike_push_up", sets = 2, reps = 8, restSeconds = 25),
                RoutineItem("plank", sets = 2, seconds = 20, restSeconds = 20),
                RoutineItem("calf_raise", sets = 2, reps = 15, restSeconds = 15)
            )
        )
    )

    val fullBodyStrength = Challenge(
        id = "ch_fullbody_strength30",
        name = "전신 근력 30일",
        emoji = "💪",
        description = "스쿼트·푸시업·런지·플랭크로 온몸을 고르게 쓰는 기본 근력 루틴이에요.",
        focus = "전신 근력",
        level = "중급",
        routine = Routine(
            id = "challenge_fullbody_strength30",
            name = "전신 근력 30일",
            description = "스쿼트 → 푸시업 → 런지 → 플랭크",
            items = listOf(
                RoutineItem("squat", sets = 3, reps = 15, restSeconds = 30),
                RoutineItem("push_up", sets = 3, reps = 10, restSeconds = 35),
                RoutineItem("lunge", sets = 2, reps = 10, restSeconds = 30),
                RoutineItem("plank", sets = 2, seconds = 40, restSeconds = 25)
            )
        )
    )

    val morningCardio = Challenge(
        id = "ch_morning_cardio30",
        name = "아침 유산소 30일",
        emoji = "🌅",
        description = "팔벌려뛰기·마운틴 클라이머·버피로 잠을 깨우는 12분 아침 루틴이에요. 층간 소음이 걱정되면 무소음 대체 동작을 확인하세요.",
        focus = "전신·유산소",
        level = "중급",
        routine = Routine(
            id = "challenge_morning_cardio30",
            name = "아침 유산소 30일",
            description = "팔벌려뛰기 → 마운틴 클라이머 → 버피",
            items = listOf(
                RoutineItem("jumping_jack", sets = 3, reps = 20, restSeconds = 25),
                RoutineItem("mountain_climber", sets = 3, reps = 20, restSeconds = 25),
                RoutineItem("burpee", sets = 2, reps = 8, restSeconds = 35)
            )
        )
    )

    val all: List<Challenge> = listOf(lowBackCore, officeNeck, fullBodyStrength, morningCardio)

    fun byId(id: String): Challenge? = all.firstOrNull { it.id == id }

    /** 챌린지 루틴 id로 챌린지를 찾는다(이어하기 복원용). */
    fun byRoutineId(routineId: String): Challenge? =
        all.firstOrNull { it.routine.id == routineId }
}
