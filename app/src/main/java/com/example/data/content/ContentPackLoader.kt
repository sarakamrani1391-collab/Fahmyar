package com.example.data.content

import android.content.Context
import com.example.domain.model.Chapter
import com.example.domain.model.CrimeSceneCase
import com.example.domain.model.PracticeKind
import com.example.domain.model.PracticeQuestion
import com.example.domain.model.TeachDetectiveCase
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class ContentPackLoader(private val context: Context) {

  val json = Json {
    ignoreUnknownKeys = true
    isLenient = false
  }

  suspend fun loadCurriculum(): LoadedCurriculum =
    withContext(Dispatchers.IO) {
      val manifestBytes = readAssetBytes("curriculum/manifest.json")
      val manifest = json.decodeFromString<PackManifest>(manifestBytes.decodeToString())

      val coreEntry =
        manifest.files.firstOrNull { it.id == "core" }
          ?: error("Missing core entry in curriculum manifest")
      val coreBytes = readAssetBytes("curriculum/${coreEntry.fileName}")
      verifyChecksum(coreEntry, coreBytes)
      val corePack = json.decodeFromString<SubjectCorePack>(coreBytes.decodeToString())

      val chapters = mutableListOf<Chapter>()
      val crimeCases = mutableListOf<CrimeSceneCase>()
      val teachCases = mutableListOf<TeachDetectiveCase>()
      val practiceQuestions = mutableListOf<PracticeQuestion>()

      manifest.files
        .filter { it.id != "core" }
        .forEach { entry ->
          val bytes = readAssetBytes("curriculum/${entry.fileName}")
          verifyChecksum(entry, bytes)
          val chPack = json.decodeFromString<ChapterCasesPack>(bytes.decodeToString())
          chapters.add(chPack.chapter)
          crimeCases.addAll(chPack.crimeSceneCases)
          teachCases.addAll(chPack.teachDetectiveCases)
          practiceQuestions.addAll(
            chPack.practiceExercises.map { it.copy(kind = PracticeKind.LESSON_EXERCISE) }
          )
          practiceQuestions.addAll(
            chPack.chapterExamQuestions.map { it.copy(kind = PracticeKind.CHAPTER_EXAM) }
          )
        }

      LoadedCurriculum(
        versionName = manifest.versionName,
        versionCode = manifest.versionCode,
        manifestChecksum = sha256Hex(manifestBytes),
        subject = corePack.subject,
        chapters = chapters.sortedBy { it.officialNumber },
        misconceptionCatalog = corePack.misconceptionCatalog,
        prerequisiteGraph = corePack.prerequisiteGraph,
        crimeSceneCases = crimeCases,
        teachDetectiveCases = teachCases,
        practiceQuestions = practiceQuestions,
      )
    }

  private fun readAssetBytes(assetPath: String): ByteArray =
    context.assets.open(assetPath).use { it.readBytes() }

  private fun verifyChecksum(entry: PackManifestEntry, bytes: ByteArray) {
    if (entry.sha256.isNotBlank()) {
      val actual = sha256Hex(bytes)
      require(actual.equals(entry.sha256, ignoreCase = true)) {
        "SHA-256 verification failed for ${entry.fileName}: expected ${entry.sha256}, got $actual"
      }
    }
  }

  fun sha256Hex(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
  }
}
