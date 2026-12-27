package com.homet.trainer.data

import android.content.Context
import java.io.File

/** 트레이닝 화면이 실제로 재생할 영상 출처. */
sealed interface VideoSource {
    /** 폰에서 가져온 사용자 영상(filesDir/custom_videos). */
    data class Custom(val file: File) : VideoSource

    /** 앱에 들어 있는 res/raw 영상. */
    data class Raw(val resId: Int) : VideoSource

    /** 영상이 없어 Compose 모션 가이드로 대체. */
    data object Motion : VideoSource

    val hasVideo: Boolean get() = this is Custom || this is Raw
}

/**
 * (캐릭터, 운동) → 영상 리소스 매핑.
 *
 * 찾는 순서(v0.2.0):
 *  1. `filesDir/custom_videos/{characterId}_{exerciseId}.mp4` (폰에서 가져온 영상)
 *  2. `res/raw/{characterId}_{exerciseId}` (앱 내장 캐릭터 전용)
 *  3. `res/raw/{exerciseId}` (앱 내장 공용)
 *  4. 없으면 Compose 모션 가이드
 *
 * 파일 이름 규칙은 Game Video Studio 출력과 같다 — `mint_squat.mp4` 를 그대로 넣으면 된다.
 */
object ExerciseVideoRegistry {

    /** res/raw 후보 이름(우선순위): 캐릭터 전용 → 공용. */
    fun candidates(characterId: String, exerciseId: String): List<String> = listOf(
        "${characterId}_${exerciseId}",
        exerciseId
    )

    /** 사용자 영상 보관함에서 찾을 이름(확장자 제외, 우선순위): 캐릭터 전용 → 공용. */
    fun customCandidates(characterId: String, exerciseId: String): List<String> = listOf(
        VideoNaming.fileName(characterId, exerciseId).removeSuffix(VideoNaming.EXTENSION),
        exerciseId
    )

    /** 사용 가능한 리소스 이름 목록을 받아 실제로 쓸 영상 이름을 고른다(테스트용 순수 함수). */
    fun resolve(characterId: String, exerciseId: String, available: Set<String>): String? =
        candidates(characterId, exerciseId).firstOrNull { it in available }

    /** 사용자 영상 보관함 파일 이름 집합에서 고를 이름(테스트용 순수 함수). */
    fun resolveCustomName(characterId: String, exerciseId: String, available: Set<String>): String? =
        customCandidates(characterId, exerciseId).firstOrNull { it in available }

    /**
     * 이 빌드에 실제로 들어 있는 영상 리소스 이름(리소스 이름 = 확장자를 뺀 파일명).
     * v0.4.28: 테오 최종 8종(버피·마운틴 클라이머·슈퍼맨·버드독 6초, 바운스 카디오 댄스·그래이프바인 스텝·
     * 리듬 스텝 터치·셔플 댄스 10초)을 완전 동작으로 교체했다(영상 수 103종 그대로, 테오 34/34종 100% 완성).
     * v0.4.27: 테오 3차 상체·코어·홀드 10종(푸시업·파이크 푸시업·체어 딥스·숄더 탭·크런치·바이시클 크런치·
     * 레그 레이즈·데드버그 6초, 플랭크·사이드 플랭크 5초)을 완전 동작으로 교체했다(영상 수 103종 그대로,
     * 테오 26/34종이 6초/5초 기준).
     * v0.4.26: 테오 2차 덤벨 7종(고블릿 스쿼트·데드리프트·벤트오버 로우·숄더 프레스·레터럴 레이즈·컬·
     * 러시안 트위스트)을 6초 완전 동작(왕복 2회·복귀, 세로 720×1280·24fps·무음 H.264)으로 교체했다
     * (영상 수 103종 그대로, 테오 16/34종이 6초 기준).
     * v0.4.25: 테오 1차 9종(스쿼트·와이드 스쿼트·런지·사이드 런지·카프 레이즈·글루트 브릿지·
     * 점핑잭·하이 니즈·월 싯)을 새 길이 기준(일반 6초 / 월 싯 홀드 5초, 억지로 자르지 않은
     * 완전한 동작)의 세로 720×1280·24fps·무음 H.264로 교체했다(영상 수 103종 그대로).
     * v0.4.24: 민트 마지막 미제작 8종(버드독·슈퍼맨·버피·마운틴 클라이머 6초, 바운스 카디오 댄스·
     * 그래이프바인 스텝·리듬 스텝 터치·셔플 댄스 10초)을 새로 추가 — 민트 26종 → 34종(34/34 100% 완성),
     * 영상 95종 → 103종(전부 세로 720×1280·24fps·무음 H.264).
     * v0.4.21: 민트 1차 9종(스쿼트·와이드 스쿼트·런지·사이드 런지·카프 레이즈·글루트 브릿지·
     * 점핑잭·하이 니즈·월 싯)을 새 길이 기준(일반 6초 / 월 싯 홀드 5초, 억지로 자르지 않은
     * 완전한 동작)의 세로 720×1280·24fps·무음 H.264로 교체했다(영상 수 95종 그대로).
     * 민트 스쿼트도 세로로 바뀌어 이제 95종 전부 세로다.
     * v0.4.20: 민트 2차 10종(푸시업·파이크 푸시업·체어 딥스·플랭크·사이드 플랭크·플랭크 숄더 탭·
     * 크런치·바이시클 크런치·레그 레이즈·데드버그) 추가 — 민트 16종 → 26종.
     * 모두 Veo 5초·9:16 세로 원본을 루프로 잘라 넣었다(2D 셀 셰이딩 애니메이션 화풍).
     * (v0.4.19: 민트 1차 10종 추가 — 민트 16종 · 루나 1종 · 테오 34종 · 루미나 34종 = 85종)
     */
    val shippedNames: Set<String> = setOf(
        "mint_squat",
        "mint_lunge",
        "mint_glute_bridge",
        "mint_calf_raise",
        "mint_wide_squat",
        "mint_jumping_jack",
        "mint_side_lunge",
        "mint_high_knees",
        "mint_wall_sit",
        "mint_dumbbell_squat",
        "mint_dumbbell_curl",
        "mint_dumbbell_shoulder_press",
        "mint_dumbbell_lateral_raise",
        "mint_dumbbell_bent_over_row",
        "mint_dumbbell_deadlift",
        "mint_dumbbell_russian_twist",
        "mint_push_up",
        "mint_pike_push_up",
        "mint_chair_dips",
        "mint_plank",
        "mint_side_plank",
        "mint_shoulder_tap",
        "mint_crunch",
        "mint_bicycle_crunch",
        "mint_leg_raise",
        "mint_dead_bug",
        "mint_bird_dog",
        "mint_superman",
        "mint_burpee",
        "mint_mountain_climber",
        "mint_bounce_cardio_dance",
        "mint_grapevine_step",
        "mint_rhythm_step_touch",
        "mint_shuffle_dance",
        "luna_squat",
        "theo_squat",
        "theo_lunge",
        "theo_glute_bridge",
        "theo_calf_raise",
        "theo_push_up",
        "theo_wide_squat",
        "theo_jumping_jack",
        "theo_side_lunge",
        "theo_high_knees",
        "theo_dumbbell_curl",
        "theo_dumbbell_shoulder_press",
        "theo_dumbbell_lateral_raise",
        "theo_mountain_climber",
        "theo_dumbbell_squat",
        "theo_dumbbell_bent_over_row",
        "theo_dumbbell_deadlift",
        "theo_dumbbell_russian_twist",
        "theo_burpee",
        "theo_wall_sit",
        "theo_pike_push_up",
        "theo_superman",
        "theo_shoulder_tap",
        "theo_crunch",
        "theo_chair_dips",
        "theo_leg_raise",
        "theo_plank",
        "theo_bicycle_crunch",
        "theo_bird_dog",
        "theo_dead_bug",
        "theo_side_plank",
        "theo_shuffle_dance",
        "theo_rhythm_step_touch",
        "theo_grapevine_step",
        "theo_bounce_cardio_dance",
        "lumina_squat",
        "lumina_lunge",
        "lumina_glute_bridge",
        "lumina_calf_raise",
        "lumina_shuffle_dance",
        "lumina_wide_squat",
        "lumina_side_lunge",
        "lumina_jumping_jack",
        "lumina_dumbbell_curl",
        "lumina_dumbbell_squat",
        "lumina_dumbbell_shoulder_press",
        "lumina_dumbbell_lateral_raise",
        "lumina_high_knees",
        "lumina_rhythm_step_touch",
        "lumina_bounce_cardio_dance",
        "lumina_wall_sit",
        "lumina_dumbbell_bent_over_row",
        "lumina_dumbbell_deadlift",
        "lumina_dumbbell_russian_twist",
        "lumina_plank",
        "lumina_crunch",
        "lumina_leg_raise",
        "lumina_bicycle_crunch",
        "lumina_bird_dog",
        "lumina_burpee",
        "lumina_chair_dips",
        "lumina_dead_bug",
        "lumina_grapevine_step",
        "lumina_mountain_climber",
        "lumina_pike_push_up",
        "lumina_push_up",
        "lumina_shoulder_tap",
        "lumina_side_plank",
        "lumina_superman"
    )

    /**
     * 세로(9:16)로 찍힌 영상 이름. 가로 16:9 카드에 넣으면 인물이 작아지므로
     * 화면은 이 영상들만 세로 카드로 보여 준다. (v0.4.21부터 전부 세로 — v0.4.24 기준 103종)
     */
    val portraitNames: Set<String> = setOf(
        "mint_squat",
        "mint_lunge",
        "mint_glute_bridge",
        "mint_calf_raise",
        "mint_wide_squat",
        "mint_jumping_jack",
        "mint_side_lunge",
        "mint_high_knees",
        "mint_wall_sit",
        "mint_dumbbell_squat",
        "mint_dumbbell_curl",
        "mint_dumbbell_shoulder_press",
        "mint_dumbbell_lateral_raise",
        "mint_dumbbell_bent_over_row",
        "mint_dumbbell_deadlift",
        "mint_dumbbell_russian_twist",
        "mint_push_up",
        "mint_pike_push_up",
        "mint_chair_dips",
        "mint_plank",
        "mint_side_plank",
        "mint_shoulder_tap",
        "mint_crunch",
        "mint_bicycle_crunch",
        "mint_leg_raise",
        "mint_dead_bug",
        "mint_bird_dog",
        "mint_superman",
        "mint_burpee",
        "mint_mountain_climber",
        "mint_bounce_cardio_dance",
        "mint_grapevine_step",
        "mint_rhythm_step_touch",
        "mint_shuffle_dance",
        "luna_squat",
        "theo_squat",
        "theo_lunge",
        "theo_glute_bridge",
        "theo_calf_raise",
        "theo_push_up",
        "theo_wide_squat",
        "theo_jumping_jack",
        "theo_side_lunge",
        "theo_high_knees",
        "theo_dumbbell_curl",
        "theo_dumbbell_shoulder_press",
        "theo_dumbbell_lateral_raise",
        "theo_mountain_climber",
        "theo_dumbbell_squat",
        "theo_dumbbell_bent_over_row",
        "theo_dumbbell_deadlift",
        "theo_dumbbell_russian_twist",
        "theo_burpee",
        "theo_wall_sit",
        "theo_pike_push_up",
        "theo_superman",
        "theo_shoulder_tap",
        "theo_crunch",
        "theo_chair_dips",
        "theo_leg_raise",
        "theo_plank",
        "theo_bicycle_crunch",
        "theo_bird_dog",
        "theo_dead_bug",
        "theo_side_plank",
        "theo_shuffle_dance",
        "theo_rhythm_step_touch",
        "theo_grapevine_step",
        "theo_bounce_cardio_dance",
        "lumina_squat",
        "lumina_lunge",
        "lumina_glute_bridge",
        "lumina_calf_raise",
        "lumina_shuffle_dance",
        "lumina_wide_squat",
        "lumina_side_lunge",
        "lumina_jumping_jack",
        "lumina_dumbbell_curl",
        "lumina_dumbbell_squat",
        "lumina_dumbbell_shoulder_press",
        "lumina_dumbbell_lateral_raise",
        "lumina_high_knees",
        "lumina_rhythm_step_touch",
        "lumina_bounce_cardio_dance",
        "lumina_wall_sit",
        "lumina_dumbbell_bent_over_row",
        "lumina_dumbbell_deadlift",
        "lumina_dumbbell_russian_twist",
        "lumina_plank",
        "lumina_crunch",
        "lumina_leg_raise",
        "lumina_bicycle_crunch",
        "lumina_bird_dog",
        "lumina_burpee",
        "lumina_chair_dips",
        "lumina_dead_bug",
        "lumina_grapevine_step",
        "lumina_mountain_climber",
        "lumina_pike_push_up",
        "lumina_push_up",
        "lumina_shoulder_tap",
        "lumina_side_plank",
        "lumina_superman"
    )

    /** 리소스 id가 세로 영상인지(화면 레이아웃 선택용). */
    fun isPortraitResource(context: Context, resId: Int): Boolean {
        if (resId == 0) return false
        val name = runCatching { context.resources.getResourceEntryName(resId) }.getOrNull() ?: return false
        return name in portraitNames
    }

    /** 런타임 리소스 조회. 없으면 0. */
    fun rawResId(context: Context, characterId: String, exerciseId: String): Int {
        candidates(characterId, exerciseId).forEach { name ->
            val id = context.resources.getIdentifier(name, "raw", context.packageName)
            if (id != 0) return id
        }
        return 0
    }

    fun hasVideo(context: Context, characterId: String, exerciseId: String): Boolean =
        rawResId(context, characterId, exerciseId) != 0

    /** 카드 배지에 쓸 "이 캐릭터로 영상 재생 가능" 여부(빌드에 들어 있는 영상 기준). */
    fun hasShippedVideo(characterId: String, exerciseId: String): Boolean =
        resolve(characterId, exerciseId, shippedNames) != null

    /**
     * 이 종목 영상이 들어 있는 첫 캐릭터 id(설정 시트 기본 캐릭터 선택용).
     * 예: 스쿼트 → 민트. 영상이 있는 캐릭터가 없으면 null.
     * v0.4.29부터 코치 선택지가 민트·테오 2명뿐이므로 노출 목록(`TrainerCharacters.selectable`)에서만
     * 고른다(루미나·루나는 영상이 남아 있어도 기본으로 뽑지 않는다).
     */
    fun defaultCharacterFor(exerciseId: String): String? =
        TrainerCharacters.selectable.firstOrNull { hasShippedVideo(it.id, exerciseId) }?.id

    /** 사용자 영상까지 포함해 실제 재생할 출처를 고른다. */
    fun resolveSource(
        context: Context,
        characterId: String,
        exerciseId: String,
        availableCustom: Set<String>? = null
    ): VideoSource {
        val names = availableCustom ?: CustomVideoStore(context).nameSet()
        val customName = resolveCustomName(characterId, exerciseId, names)
        if (customName != null) {
            val file = File(File(context.filesDir, CustomVideoStore.DIR_NAME), "$customName${VideoNaming.EXTENSION}")
            if (file.isFile && file.length() > 0) return VideoSource.Custom(file)
        }
        val raw = rawResId(context, characterId, exerciseId)
        if (raw != 0) return VideoSource.Raw(raw)
        return VideoSource.Motion
    }

    /** 화면 배지 문구. */
    fun sourceLabel(source: VideoSource): String = when (source) {
        is VideoSource.Custom -> "내 영상"
        is VideoSource.Raw -> "앱 영상"
        VideoSource.Motion -> "모션 가이드"
    }
}
