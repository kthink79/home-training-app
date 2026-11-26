package com.homet.trainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** MET 공식 기반 예상 칼로리 계산 검증. */
class CalorieEstimatorTest {

    @Test
    fun `분당 칼로리는 MET 공식을 따른다`() {
        // 5 MET · 65kg → 5 × 3.5 × 65 ÷ 200 = 5.6875 kcal/분
        assertEquals(5.6875, CalorieEstimator.kcalPerMinute(5.0f), 0.0001)
        assertEquals(5.6875, CalorieEstimator.kcalPerMinute(5.0f, 65.0), 0.0001)
    }

    @Test
    fun `스쿼트 3세트 10회는 약 9kcal`() {
        val squats = CalorieEstimator.kcal(ExerciseCatalog.squat, sets = 3, reps = 10, seconds = 30)
        assertEquals(9, squats)
        assertEquals(1.5, CalorieEstimator.workMinutes(ExerciseCatalog.squat, 3, 10, 30), 0.0001)
    }

    @Test
    fun `플랭크는 버티는 시간으로 계산한다`() {
        val plank = CalorieEstimator.kcal(ExerciseCatalog.plank, sets = 3, reps = 10, seconds = 30)
        assertEquals(6, plank)
        assertEquals(1.5, CalorieEstimator.workMinutes(ExerciseCatalog.plank, 3, 10, 30), 0.0001)
    }

    @Test
    fun `세트가 0이면 0kcal`() {
        assertEquals(0, CalorieEstimator.kcal(ExerciseCatalog.burpee, sets = 0, reps = 10, seconds = 30))
        assertEquals(0.0, CalorieEstimator.workMinutes(ExerciseCatalog.burpee, 0, 10, 30), 0.0001)
    }

    @Test
    fun `고강도 운동이 저강도보다 칼로리가 많다`() {
        val burpee = CalorieEstimator.kcal(ExerciseCatalog.burpee, 3, 10, 30)
        val curl = CalorieEstimator.kcal(ExerciseCatalog.dumbbellCurl, 3, 10, 30)
        assertTrue("버피 > 컬", burpee > curl)
        val squat = CalorieEstimator.kcal(ExerciseCatalog.squat, 3, 10, 30)
        val plank = CalorieEstimator.kcal(ExerciseCatalog.plank, 3, 10, 30)
        assertTrue("스쿼트 > 플랭크", squat > plank)
    }

    @Test
    fun `느린 속도는 같은 횟수에 시간이 더 걸려 칼로리가 늘어난다`() {
        val normal = CalorieEstimator.kcal(ExerciseCatalog.squat, 3, 10, 30, speed = 1.0f)
        val slow = CalorieEstimator.kcal(ExerciseCatalog.squat, 3, 10, 30, speed = 0.75f)
        assertTrue(slow > normal)
    }

    @Test
    fun `체중이 늘면 칼로리도 늘어난다`() {
        val light = CalorieEstimator.kcal(ExerciseCatalog.squat, 3, 10, 30, weightKg = 55.0)
        val heavy = CalorieEstimator.kcal(ExerciseCatalog.squat, 3, 10, 30, weightKg = 85.0)
        assertTrue(heavy > light)
    }

    @Test
    fun `코스 칼로리는 완료한 세트만 반영한다`() {
        val routine = RoutineCatalog.lowerFocus
        val all = CalorieEstimator.routineKcal(routine, routine.items.map { it.sets })
        val half = CalorieEstimator.routineKcal(routine, listOf(1, 0, 0, 0))
        assertTrue(all > 0)
        assertTrue(half > 0)
        assertTrue(all > half)
        assertEquals(0, CalorieEstimator.routineKcal(routine, listOf(0, 0, 0, 0)))
    }

    @Test
    fun `세트 기록에서도 칼로리를 추정한다`() {
        val kcal = CalorieEstimator.kcalOfSets(mapOf("squat" to 3, "burpee" to 2, "없는운동" to 5))
        assertTrue(kcal > 0)
        assertEquals(0, CalorieEstimator.kcalOfSets(emptyMap()))
    }
}
