package com.homet.trainer.data

import android.content.Context

/**
 * (캐릭터, 운동) → 영상 리소스 매핑.
 *
 * 영상은 `app/src/main/res/raw/` 아래에 `{characterId}_{exerciseId}.mp4` 이름으로 넣는다.
 *  - mint_squat.mp4  (민트 코치 + 스쿼트) ← v0.1.0에 포함된 샘플
 *  - luna_jumping_jack.mp4, theo_plank.mp4 …
 *
 * 캐릭터 전용 영상이 없으면 같은 이름 규칙의 공용 영상(`{exerciseId}.mp4`)을 찾고,
 * 그것도 없으면 null을 돌려주어 Compose 모션 가이드로 대체한다.
 * 파일만 추가하면 코드 수정 없이 다음 실행부터 바로 재생된다.
 */
object ExerciseVideoRegistry {

    /** 찾아보는 우선순위: 캐릭터 전용 → 공용. */
    fun candidates(characterId: String, exerciseId: String): List<String> = listOf(
        "${characterId}_${exerciseId}",
        exerciseId
    )

    /** 사용 가능한 리소스 이름 목록을 받아 실제로 쓸 영상 이름을 고른다(테스트용 순수 함수). */
    fun resolve(characterId: String, exerciseId: String, available: Set<String>): String? =
        candidates(characterId, exerciseId).firstOrNull { it in available }

    /** 이 빌드에 실제로 들어 있는 영상 리소스 이름(리소스 이름 = 확장자를 뺀 파일명). */
    val shippedNames: Set<String> = setOf("mint_squat")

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
}
