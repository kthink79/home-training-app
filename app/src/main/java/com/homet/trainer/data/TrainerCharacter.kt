package com.homet.trainer.data

/**
 * 함께 운동하는 코치 캐릭터.
 *
 * 캐릭터를 늘릴 때는 이 목록에 한 줄 추가하고
 * `res/raw/{characterId}_{exerciseId}.mp4` 영상을 넣기만 하면 된다.
 * (예: luna_squat.mp4 → 루나 + 스쿼트)
 *
 * @param emoji 목록·배지에 쓰는 캐릭터 아이콘
 * @param hasVideo 이 캐릭터의 운동 영상이 앱에 들어 있는지
 * @param specialty 잘 맞는 운동 계열
 * @param accent 채팅·카드에서 쓰는 캐릭터 색
 */
data class TrainerCharacter(
    val id: String,
    val name: String,
    val role: String,
    val emoji: String,
    val specialty: String,
    val accent: Long,
    val hasVideo: Boolean,
    val voice: CoachVoice
)

/**
 * 캐릭터별 응원 멘트. 같은 시점이라도 말투가 다르게 들리도록 나눠 둔다.
 */
data class CoachVoice(
    val greeting: String,
    val halfway: List<String>,
    val lastTwo: List<String>,
    val setDone: List<String>,
    val restStart: List<String>,
    val restEnd: List<String>,
    val finish: List<String>
) {
    fun pick(lines: List<String>, seed: Int): String =
        if (lines.isEmpty()) "" else lines[Math.floorMod(seed, lines.size)]
}

object TrainerCharacters {

    val mint = TrainerCharacter(
        id = "mint",
        name = "민트 코치",
        role = "기본 코치",
        emoji = "🌿",
        specialty = "균형 잡힌 전신 루틴",
        accent = 0xFF2ED3A6,
        hasVideo = true,
        voice = CoachVoice(
            greeting = "민트 코치와 함께 시작해 볼까요?",
            halfway = listOf("절반 왔어요! 자세 아주 안정적이에요!", "좋아요, 지금 리듬 그대로 가요!"),
            lastTwo = listOf("마지막 두 개! 끝까지 화이팅!", "두 개 남았어요, 힘내요!"),
            setDone = listOf("세트 완료! 정말 잘했어요.", "한 세트 끝! 숨 고르고 다시 가요."),
            restStart = listOf("잠깐 쉬어요. 어깨 힘 빼고 숨 크게 들이마셔요."),
            restEnd = listOf("휴식 끝! 다음 세트 시작해요."),
            finish = listOf("오늘 운동 완료! 스스로 해낸 게 제일 멋져요.")
        )
    )

    val luna = TrainerCharacter(
        id = "luna",
        name = "루나",
        role = "스피드·유산소 특화",
        emoji = "🌙",
        specialty = "유산소·전신 서킷",
        accent = 0xFF7C6BFF,
        hasVideo = true,
        voice = CoachVoice(
            greeting = "루나예요. 오늘은 템포 있게 달려 볼게요!",
            halfway = listOf("절반! 페이스 좋아요, 그대로 밀어붙여요!", "지금 속도 딱 좋아요!"),
            lastTwo = listOf("마지막 두 개! 빠르게, 가볍게!", "둘 남았어요, 스퍼트!"),
            setDone = listOf("세트 클리어! 숨 고르고 바로 갈 준비해요.", "끝! 템포 유지, 최고예요."),
            restStart = listOf("짧게 숨 고르고 바로 이어가요."),
            restEnd = listOf("다음 세트, 준비됐죠? 가요!"),
            finish = listOf("오늘 루틴 완주! 심폐가 한 단계 올라갔어요.")
        )
    )

    val theo = TrainerCharacter(
        id = "theo",
        name = "테오",
        role = "근력·코어 특화",
        emoji = "🐻",
        specialty = "근력·코어 집중",
        accent = 0xFFFFA24B,
        hasVideo = true,
        voice = CoachVoice(
            greeting = "테오예요. 천천히, 정확하게 갑니다.",
            halfway = listOf("절반. 힘은 배에서 나와요, 버텨 봐요.", "자세 좋아요. 그대로 유지해요."),
            lastTwo = listOf("마지막 두 개. 천천히, 끝까지.", "두 개 남았어요. 힘을 모아요."),
            setDone = listOf("세트 완료. 근육이 기억하고 있어요.", "한 세트 끝. 아주 단단해요."),
            restStart = listOf("휴식. 숨을 길게 내쉬며 힘을 풀어요."),
            restEnd = listOf("휴식 끝. 다시 코어에 힘 주고 시작해요."),
            finish = listOf("완주했어요. 오늘 쌓은 게 다음에 그대로 남습니다.")
        )
    )

    /** 루미나 — 부드러운 톤의 밸런스 코치. v0.4.0부터 스쿼트·런지 영상이 들어 있다. */
    val lumina = TrainerCharacter(
        id = "lumina",
        name = "루미나",
        role = "밸런스·하체 특화",
        emoji = "✨",
        specialty = "하체·밸런스 루틴",
        accent = 0xFFB79CFF,
        hasVideo = true,
        voice = CoachVoice(
            greeting = "루미나예요. 오늘은 호흡에 맞춰 천천히, 우아하게 움직여 볼까요?",
            halfway = listOf("절반이에요. 자세가 참 고와요, 그대로 이어가요.", "지금 리듬 좋아요. 어깨 힘은 살짝 내려놓아요."),
            lastTwo = listOf("두 개 남았어요. 마지막까지 정확하게!", "마지막 두 개, 천천히 그리고 끝까지."),
            setDone = listOf("한 세트 완성! 몸이 한결 가벼워졌죠?", "세트 완료, 아주 매끄러웠어요."),
            restStart = listOf("잠시 쉬어요. 길게 들이마시고 천천히 내쉬어요."),
            restEnd = listOf("휴식 끝. 다시 중심을 잡고 시작해요."),
            finish = listOf("오늘 운동 완성! 스스로를 칭찬해 줘도 좋아요.")
        )
    )

    /**
     * 코치 선택 화면에 노출하는 목록(v0.4.29부터 민트·테오 2명만).
     * 루나·루미나는 데이터와 영상(res/raw)만 보존하고 화면에는 보여 주지 않는다.
     */
    val selectable: List<TrainerCharacter> = listOf(mint, theo)

    /**
     * 내부 전체 카탈로그(노출하지 않는 루나·루미나 포함 — 영상·멘트 데이터 보존용).
     * 화면의 선택지에는 [selectable]을 쓴다.
     */
    val all: List<TrainerCharacter> = listOf(mint, luna, theo, lumina)

    /**
     * 노출 목록([selectable])에서 id로 찾는다.
     * 저장돼 있던 `lumina`·`luna`·알 수 없는 id는 노출 코치의 첫 번째(민트)로 폴백한다.
     */
    fun byId(id: String): TrainerCharacter = selectable.firstOrNull { it.id == id } ?: selectable.first()

    /** 앱에 실제 영상이 있는 캐릭터(전원, 내부 카탈로그 기준). */
    val withVideo: List<TrainerCharacter> = all.filter { it.hasVideo }
}
