package com.homet.trainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainerCharacterTest {

    @Test
    fun `캐릭터는 4명이고 id가 겹치지 않는다`() {
        assertEquals(4, TrainerCharacters.all.size)
        assertEquals(4, TrainerCharacters.all.map { it.id }.toSet().size)
        assertEquals(listOf("mint", "luna", "theo", "lumina"), TrainerCharacters.all.map { it.id })
    }

    @Test
    fun `네 캐릭터 모두 앱 영상을 가진다`() {
        assertEquals(listOf("mint", "luna", "theo", "lumina"), TrainerCharacters.withVideo.map { it.id })
        assertTrue(TrainerCharacters.all.all { it.hasVideo })
    }

    @Test
    fun `루미나 카드는 밸런스 코치로 채워져 있다`() {
        val lumina = TrainerCharacters.lumina
        assertEquals("루미나", lumina.name)
        assertEquals("✨", lumina.emoji)
        assertEquals("밸런스", lumina.role.split("·").first())
        assertTrue(lumina.hasVideo)
        assertEquals(lumina, TrainerCharacters.byId("lumina"))
    }

    @Test
    fun `모든 캐릭터가 응원 멘트를 갖고 있다`() {
        TrainerCharacters.all.forEach { c ->
            assertTrue("${c.name} 인사말", c.voice.greeting.isNotBlank())
            listOf(
                c.voice.halfway,
                c.voice.lastTwo,
                c.voice.setDone,
                c.voice.restStart,
                c.voice.restEnd,
                c.voice.finish
            ).forEach { lines ->
                assertTrue("${c.name} 응원 멘트 비어 있음", lines.isNotEmpty())
                assertTrue(lines.none { it.isBlank() })
            }
        }
    }

    @Test
    fun `캐릭터마다 응원 말투가 다르다`() {
        val mintHalf = TrainerCharacters.mint.voice.halfway.first()
        val lunaHalf = TrainerCharacters.luna.voice.halfway.first()
        val theoHalf = TrainerCharacters.theo.voice.halfway.first()
        val luminaHalf = TrainerCharacters.lumina.voice.halfway.first()
        assertEquals(4, setOf(mintHalf, lunaHalf, theoHalf, luminaHalf).size)
        assertNotEquals(mintHalf, luminaHalf)
    }

    @Test
    fun `멘트 선택은 목록을 순환한다`() {
        val voice = TrainerCharacters.mint.voice
        assertEquals(voice.halfway[0], voice.pick(voice.halfway, 0))
        assertEquals(voice.halfway[1], voice.pick(voice.halfway, 1))
        assertEquals(voice.halfway[0], voice.pick(voice.halfway, 2))
        assertEquals(voice.halfway[1], voice.pick(voice.halfway, -1))
    }

    @Test
    fun `알 수 없는 id는 민트 코치로 대체된다`() {
        assertEquals("mint", TrainerCharacters.byId("없는캐릭터").id)
    }

    @Test
    fun `캐릭터 이름과 특화 분야가 채워져 있다`() {
        TrainerCharacters.all.forEach { c ->
            assertTrue(c.name.isNotBlank())
            assertTrue(c.specialty.isNotBlank())
            assertTrue(c.role.isNotBlank())
            assertTrue(c.emoji.isNotBlank())
        }
    }
}
