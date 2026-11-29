package com.homet.trainer.session

/**
 * 이어하기(운동 중 상태 저장)용 단일 운동 세션 스냅샷.
 * 화면이 사라지거나 앱이 종료돼도 다음에 같은 지점에서 다시 시작할 수 있게 한다.
 */
data class SessionSnapshot(
    val phase: String,
    val currentSet: Int,
    val repsInSet: Int,
    val elapsedInSetMillis: Long,
    val completedSets: Int,
    val restElapsedMillis: Long
)

/** 이어하기용 코스(루틴) 세션 스냅샷. */
data class CourseSnapshot(
    val phase: String,
    val itemIndex: Int,
    val setIndex: Int,
    val elapsedInSetMillis: Long,
    val repsInSet: Int,
    val completedSetsByItem: List<Int>,
    val restElapsedMillis: Long,
    val totalElapsedMillis: Long,
    val nextItemIndex: Int,
    val nextSet: Int
)
