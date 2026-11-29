package com.homet.trainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 영상 가져오기 사전 용량 점검(400MB 제한) 검증. */
class VideoImportGuardTest {

    @Test
    fun `400MB 이하는 통과한다`() {
        assertTrue(VideoImportGuard.check(1L).allowed)
        assertTrue(VideoImportGuard.check(399L * 1024 * 1024).allowed)
        assertTrue(VideoImportGuard.check(VideoImportGuard.MAX_BYTES).allowed)
    }

    @Test
    fun `400MB 를 넘으면 미리 막고 안내 문구를 준다`() {
        val check = VideoImportGuard.check(VideoImportGuard.MAX_BYTES + 1)
        assertFalse(check.allowed)
        assertTrue(check.message!!.contains("400MB"))
        assertTrue(check.message!!.contains("너무 커요"))
    }

    @Test
    fun `크기를 모르는 파일은 막지 않는다`() {
        assertTrue(VideoImportGuard.check(null).allowed)
        assertTrue(VideoImportGuard.check(0L).allowed)
        assertNull(VideoImportGuard.check(null).message)
    }

    @Test
    fun `큰 파일에는 시간이 걸린다는 안내를 붙인다`() {
        assertNull(VideoImportGuard.slowHint(10L * 1024 * 1024))
        assertTrue(VideoImportGuard.slowHint(300L * 1024 * 1024)!!.contains("시간이 걸릴"))
        assertNull(VideoImportGuard.slowHint(null))
    }

    @Test
    fun `용량 표기`() {
        assertEquals("0MB", VideoNaming.formatBytes(0))
        assertEquals("5MB", VideoNaming.formatBytes(5L * 1024 * 1024))
        assertEquals("1.5GB", VideoNaming.formatBytes(1536L * 1024 * 1024))
    }
}
