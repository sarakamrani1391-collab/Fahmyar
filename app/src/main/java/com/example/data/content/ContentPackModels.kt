package com.example.data.content

import com.example.domain.model.Chapter
import com.example.domain.model.CrimeSceneCase
import com.example.domain.model.MisconceptionItem
import com.example.domain.model.PracticeKind
import com.example.domain.model.PracticeQuestion
import com.example.domain.model.PrerequisiteGraph
import com.example.domain.model.SubjectMeta
import com.example.domain.model.TeachDetectiveCase
import kotlinx.serialization.Serializable

@Serializable
data class PackManifestEntry(
  val id: String,
  val fileName: String,
  val sha256: String,
)

@Serializable
data class PackManifest(
  val schemaVersion: Int,
  val versionCode: Int,
  val versionName: String,
  val releasedAt: String,
  val notes: String,
  val files: List<PackManifestEntry>,
)

@Serializable
data class SubjectCorePack(
  val schemaVersion: Int,
  val subject: SubjectMeta,
  val misconceptionCatalog: List<MisconceptionItem>,
  val prerequisiteGraph: PrerequisiteGraph,
)

@Serializable
data class ChapterCasesPack(
  val schemaVersion: Int,
  val chapter: Chapter,
  val crimeSceneCases: List<CrimeSceneCase>,
  val teachDetectiveCases: List<TeachDetectiveCase>,
  val practiceExercises: List<PracticeQuestion> = emptyList(),
  val chapterExamQuestions: List<PracticeQuestion> = emptyList(),
)

data class LoadedCurriculum(
  val versionName: String,
  val versionCode: Int,
  val manifestChecksum: String,
  val subject: SubjectMeta,
  val chapters: List<Chapter>,
  val misconceptionCatalog: List<MisconceptionItem>,
  val prerequisiteGraph: PrerequisiteGraph,
  val crimeSceneCases: List<CrimeSceneCase>,
  val teachDetectiveCases: List<TeachDetectiveCase>,
  val practiceQuestions: List<PracticeQuestion> = emptyList(),
) {
  fun findChapter(chapterId: String): Chapter? = chapters.firstOrNull { it.id == chapterId }

  fun findTopic(topicId: String) =
    chapters.flatMap { it.topics }.firstOrNull { it.id == topicId }

  fun findCrimeCase(caseId: String): CrimeSceneCase? =
    crimeSceneCases.firstOrNull { it.id == caseId }

  fun findTeachCase(teachId: String): TeachDetectiveCase? =
    teachDetectiveCases.firstOrNull { it.id == teachId }

  fun casesForChapter(chapterId: String): List<CrimeSceneCase> =
    crimeSceneCases.filter { it.chapterId == chapterId }

  fun teachCasesForChapter(chapterId: String): List<TeachDetectiveCase> =
    teachDetectiveCases.filter { it.chapterId == chapterId }

  fun exercisesForChapter(chapterId: String): List<PracticeQuestion> =
    practiceQuestions.filter {
      it.chapterId == chapterId && it.kind == PracticeKind.LESSON_EXERCISE
    }

  fun exercisesForTopic(topicId: String): List<PracticeQuestion> =
    practiceQuestions.filter {
      it.topicId == topicId && it.kind == PracticeKind.LESSON_EXERCISE
    }

  fun examQuestionsForChapter(chapterId: String): List<PracticeQuestion> =
    practiceQuestions.filter {
      it.chapterId == chapterId && it.kind == PracticeKind.CHAPTER_EXAM
    }
}
