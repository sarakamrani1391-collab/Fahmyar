package com.example.data.content

import android.content.Context
import com.example.domain.model.ContentVersion
import com.example.domain.model.Subject
import com.example.domain.model.Topic
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class ContentPackLoader(private val context: Context) {

  val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    prettyPrint = false
  }

  private val overrideDir: File
    get() = File(context.filesDir, "content_packs")

  suspend fun loadCurriculum(): LoadedCurriculum =
    withContext(Dispatchers.IO) {
      val overrideManifestFile = File(overrideDir, "manifest.json")
      val usingOverride = overrideManifestFile.exists()

      if (usingOverride) {
        val loadedOverride = runCatching { loadFromDirectory(overrideDir) }.getOrNull()
        if (loadedOverride != null && loadedOverride.subjects.isNotEmpty()) {
          return@withContext loadedOverride
        }
      }

      // پشتیبان قطعی آفلاین از assets داخلی اپلیکیشن
      loadFromAssets()
    }

  private fun loadFromDirectory(dir: File): LoadedCurriculum {
    val manifestBytes = File(dir, "manifest.json").readBytes()
    val manifest = json.decodeFromString<ContentPackManifest>(manifestBytes.decodeToString())
    val subjects =
      manifest.subjects.map { entry ->
        val file = File(dir, entry.fileName)
        require(file.exists()) { "Missing pack file: ${entry.fileName}" }
        val bytes = file.readBytes()
        if (entry.sha256.isNotBlank()) {
          val actualHash = sha256Hex(bytes)
          require(actualHash.equals(entry.sha256, ignoreCase = true)) {
            "Checksum mismatch for ${entry.fileName}"
          }
        }
        json.decodeFromString<SubjectPack>(bytes.decodeToString()).subject
      }

    val combinedHash = sha256Hex(manifestBytes)
    return LoadedCurriculum(
      subjects = subjects,
      version =
        ContentVersion(
          versionCode = manifest.versionCode,
          versionName = manifest.versionName,
          updatedAt = System.currentTimeMillis(),
          sourceUrl = "بسته به‌روزشده محلی",
          checksumSha256 = combinedHash,
          statusMessage = "محتوا از بسته تأییدشده نسخه ${manifest.versionName} بارگذاری شد",
          isBundled = false,
        ),
    )
  }

  private fun loadFromAssets(): LoadedCurriculum {
    val manifestBytes = context.assets.open("curriculum/manifest.json").use { it.readBytes() }
    val manifest = json.decodeFromString<ContentPackManifest>(manifestBytes.decodeToString())
    val subjects =
      manifest.subjects.mapNotNull { entry ->
        runCatching {
            val packText =
              context.assets.open("curriculum/${entry.fileName}").use {
                it.readBytes().decodeToString()
              }
            json.decodeFromString<SubjectPack>(packText).subject
          }
          .getOrNull()
      }

    return LoadedCurriculum(
      subjects = subjects,
      version =
        ContentVersion(
          versionCode = manifest.versionCode,
          versionName = manifest.versionName,
          updatedAt = System.currentTimeMillis(),
          sourceUrl = "assets://curriculum/manifest.json",
          checksumSha256 = sha256Hex(manifestBytes),
          statusMessage = "نسخه آفلاین داخلی (${manifest.versionName}) فعال است",
          isBundled = true,
        ),
    )
  }

  fun sha256Hex(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
  }
}

data class LoadedCurriculum(
  val subjects: List<Subject>,
  val version: ContentVersion,
) {
  val allTopics: List<Topic> by lazy {
    subjects.flatMap { s -> s.chapters.flatMap { c -> c.topics } }
  }

  fun findSubject(subjectId: String): Subject? = subjects.firstOrNull { it.id == subjectId }

  fun findTopic(topicId: String): Topic? = allTopics.firstOrNull { it.id == topicId }
}
