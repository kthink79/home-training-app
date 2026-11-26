package com.homet.trainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** `{character_id}_{exercise_id}.mp4` 파일명 규칙 · 사용자 영상 우선순위 검증. */
class VideoNamingTest {

    private val characters = setOf("mint", "luna", "theo", "mint_01")
    private val exercises = ExerciseCatalog.all.map { it.id }.toSet()

    @Test
    fun `파일 이름은 캐릭터_운동 순서다`() {
        assertEquals("mint_squat.mp4", VideoNaming.fileName("mint", "squat"))
        assertEquals("theo_dumbbell_curl.mp4", VideoNaming.fileName("theo", "dumbbell_curl"))
        assertTrue(VideoNaming.fileName("mint", "squat").startsWith("mint_"))
    }

    @Test
    fun `이름을 소문자와 밑줄로 정규화한다`() {
        assertEquals("mint_squat", VideoNaming.normalize("Mint_Squat.MP4"))
        assertEquals("mint_squat", VideoNaming.normalize("mint squat.mp4"))
        assertEquals("", VideoNaming.normalize("한글만.mp4"))
        assertEquals("video", VideoNaming.sanitizeForTarget("한글만.mp4"))
        assertEquals("my_video", VideoNaming.sanitizeForTarget("My Video!.mp4"))
    }

    @Test
    fun `규칙에 맞는 이름은 캐릭터와 운동으로 해석된다`() {
        assertEquals("mint" to "squat", VideoNaming.parse("mint_squat.mp4", characters, exercises))
        assertEquals("luna" to "jumping_jack", VideoNaming.parse("luna_jumping_jack.mp4", characters, exercises))
        assertEquals(
            "theo" to "dumbbell_shoulder_press",
            VideoNaming.parse("THEO_DUMBBELL_SHOULDER_PRESS.MP4", characters, exercises)
        )
    }

    @Test
    fun `캐릭터 id에 밑줄이 있어도 가장 긴 이름으로 먼저 맞춘다`() {
        assertEquals("mint_01" to "squat", VideoNaming.parse("mint_01_squat.mp4", characters, exercises))
    }

    @Test
    fun `규칙을 벗어난 이름은 해석하지 않는다`() {
        assertNull(VideoNaming.parse("squat.mp4", characters, exercises))
        assertNull(VideoNaming.parse("없는캐릭터_squat.mp4", characters, exercises))
        assertNull(VideoNaming.parse("mint_없는운동.mp4", characters, exercises))
        assertNull(VideoNaming.parse("random.mp4", characters, exercises))
        assertNull(VideoNaming.parse("", characters, exercises))
    }

    @Test
    fun `사용자 영상은 캐릭터 전용이 공용보다 먼저다`() {
        val both = setOf("mint_squat", "squat")
        assertEquals("mint_squat", ExerciseVideoRegistry.resolveCustomName("mint", "squat", both))
        assertEquals("squat", ExerciseVideoRegistry.resolveCustomName("luna", "squat", both))
        assertNull(ExerciseVideoRegistry.resolveCustomName("luna", "burpee", both))
        assertEquals(
            listOf("mint_squat", "squat"),
            ExerciseVideoRegistry.customCandidates("mint", "squat")
        )
    }

    @Test
    fun `앱 내장 영상 후보 순서는 그대로 유지된다`() {
        assertEquals(
            listOf("mint_squat", "squat"),
            ExerciseVideoRegistry.candidates("mint", "squat")
        )
        assertEquals("mint_squat", ExerciseVideoRegistry.resolve("mint", "squat", setOf("mint_squat", "squat")))
    }

    @Test
    fun `영상 출처 라벨이 구분된다`() {
        assertEquals("모션 가이드", ExerciseVideoRegistry.sourceLabel(VideoSource.Motion))
        assertEquals("내 영상", ExerciseVideoRegistry.sourceLabel(VideoSource.Custom(java.io.File("x.mp4"))))
        assertEquals("앱 영상", ExerciseVideoRegistry.sourceLabel(VideoSource.Raw(1)))
        assertTrue(VideoSource.Motion.hasVideo.not())
        assertTrue(VideoSource.Raw(1).hasVideo)
    }
}
