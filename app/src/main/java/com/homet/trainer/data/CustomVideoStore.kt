package com.homet.trainer.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

/**
 * 폰에서 가져온 사용자 영상 파일 이름 규칙.
 * 홈트 앱·Game Video Studio 모두 **`{character_id}_{exercise_id}.mp4`** 를 쓴다(예: `mint_squat.mp4`).
 */
object VideoNaming {

    const val EXTENSION = ".mp4"

    fun fileName(characterId: String, exerciseId: String): String =
        "${characterId}_${exerciseId}$EXTENSION"

    /** 확장자를 떼고 소문자·`_`만 남긴 이름. */
    fun normalize(fileName: String): String {
        val stem = fileName.substringBeforeLast('.').trim().lowercase()
        return stem.replace(Regex("[^a-z0-9_]+"), "_").trim('_')
    }

    /**
     * 파일 이름을 (캐릭터 id, 운동 id)로 해석한다.
     * 캐릭터 id가 길이가 긴 것부터 매칭해 `mint_01_squat.mp4` 같은 이름도 올바르게 나눈다.
     */
    fun parse(
        fileName: String,
        characterIds: Collection<String>,
        exerciseIds: Collection<String>
    ): Pair<String, String>? {
        val stem = normalize(fileName)
        if (stem.isEmpty()) return null
        val chars = characterIds.map { it.lowercase() }.sortedByDescending { it.length }
        val exercises = exerciseIds.map { it.lowercase() }.toSet()
        chars.forEach { charId ->
            val prefix = "${charId}_"
            if (!stem.startsWith(prefix)) return@forEach
            val rest = stem.removePrefix(prefix)
            if (rest in exercises) return charId to rest
        }
        // `{운동id}.mp4` 공용 이름은 캐릭터를 알 수 없으므로 해석하지 않는다.
        return null
    }

    /** 사용자가 고른 파일 이름이 규칙에 맞지 않을 때 붙일 안전한 이름. */
    fun sanitizeForTarget(fileName: String): String {
        val stem = normalize(fileName)
        return if (stem.isEmpty()) "video" else stem
    }

    fun displayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0 && !cursor.isNull(index)) cursor.getString(index) else null
                } else {
                    null
                }
            }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
}

/**
 * 앱 내부 저장소의 사용자 영상 보관함.
 * `filesDir/custom_videos/{character_id}_{exercise_id}.mp4` 로 복사해 두면 앱이 우선 재생한다.
 */
class CustomVideoStore(context: Context) {

    private val appContext = context.applicationContext

    val directory: File
        get() = File(appContext.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }

    fun fileFor(characterId: String, exerciseId: String): File =
        File(directory, VideoNaming.fileName(characterId, exerciseId))

    fun exists(characterId: String, exerciseId: String): Boolean =
        fileFor(characterId, exerciseId).let { it.isFile && it.length() > 0 }

    /** 보관함의 모든 mp4 파일(이름순). */
    fun all(): List<File> = directory.listFiles()
        ?.filter { it.isFile && it.name.lowercase().endsWith(VideoNaming.EXTENSION) && it.length() > 0 }
        ?.sortedBy { it.name }
        ?: emptyList()

    fun nameSet(): Set<String> = all().map { it.name.substringBeforeLast('.') }.toSet()

    /**
     * SAF Uri 의 내용을 목적지 파일로 복사한다.
     * @return 복사한 바이트 수
     * @throws IllegalStateException 스트림을 열 수 없거나 용량이 너무 클 때
     */
    fun importFromUri(uri: Uri, target: File): Long {
        val input = appContext.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("파일을 열 수 없습니다: $uri")
        input.use { source ->
            target.parentFile?.mkdirs()
            val temp = File(target.parentFile, "${target.name}.part")
            var total = 0L
            temp.outputStream().use { out ->
                val buffer = ByteArray(256 * 1024)
                while (true) {
                    val read = source.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > MAX_BYTES) {
                        temp.delete()
                        throw IllegalStateException("영상이 너무 큽니다(최대 ${MAX_BYTES / 1024 / 1024}MB)")
                    }
                    out.write(buffer, 0, read)
                }
            }
            if (temp.length() <= 0L) {
                temp.delete()
                throw IllegalStateException("빈 파일입니다")
            }
            if (target.exists()) target.delete()
            if (!temp.renameTo(target)) {
                // rename 실패 시 복사로 대체
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            return total
        }
    }

    fun delete(file: File): Boolean = runCatching { file.delete() }.getOrDefault(false)

    fun sizeMb(file: File): Long = (file.length() / 1024.0 / 1024.0).toLong().coerceAtLeast(1)

    companion object {
        const val DIR_NAME = "custom_videos"
        const val MAX_BYTES = 400L * 1024 * 1024
    }
}
