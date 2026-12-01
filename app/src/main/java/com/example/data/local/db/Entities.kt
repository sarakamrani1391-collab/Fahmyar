package com.example.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.Attempt
import com.example.domain.model.CaseFile
import com.example.domain.model.CaseStatus
import com.example.domain.model.ContentVersion
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.LearningMastery
import com.example.domain.model.MasteryStatus
import com.example.domain.model.MisconceptionType
import com.example.domain.model.PracticeMode
import com.example.domain.model.UserProfile

@Entity(tableName = "attempts")
data class AttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val questionId: String,
  val topicId: String,
  val subjectId: String,
  val selectedOptionId: String,
  val isCorrect: Boolean,
  val modeName: String,
  val detectedMisconceptionName: String?,
  val misconceptionTag: String?,
  val timeSpentMs: Long,
  val timestamp: Long,
) {
  fun toDomain(): Attempt =
    Attempt(
      id = id,
      questionId = questionId,
      topicId = topicId,
      subjectId = subjectId,
      selectedOptionId = selectedOptionId,
      isCorrect = isCorrect,
      mode = runCatching { PracticeMode.valueOf(modeName) }.getOrDefault(PracticeMode.INDEPENDENT),
      detectedMisconceptionType =
        detectedMisconceptionName?.let { name ->
          runCatching { MisconceptionType.valueOf(name) }.getOrNull()
        },
      misconceptionTag = misconceptionTag,
      timeSpentMs = timeSpentMs,
      timestamp = timestamp,
    )

  companion object {
    fun fromDomain(attempt: Attempt): AttemptEntity =
      AttemptEntity(
        id = attempt.id,
        questionId = attempt.questionId,
        topicId = attempt.topicId,
        subjectId = attempt.subjectId,
        selectedOptionId = attempt.selectedOptionId,
        isCorrect = attempt.isCorrect,
        modeName = attempt.mode.name,
        detectedMisconceptionName = attempt.detectedMisconceptionType?.name,
        misconceptionTag = attempt.misconceptionTag,
        timeSpentMs = attempt.timeSpentMs,
        timestamp = attempt.timestamp,
      )
  }
}

@Entity(tableName = "learning_mastery")
data class MasteryEntity(
  @PrimaryKey val topicId: String,
  val subjectId: String,
  val masteryScore: Float,
  val independentCorrectCount: Int,
  val independentAttemptCount: Int,
  val streakCount: Int,
  val currentDifficultyName: String,
  val statusName: String,
  val lastPracticedAt: Long,
  val nextReviewDueAt: Long,
) {
  fun toDomain(): LearningMastery =
    LearningMastery(
      topicId = topicId,
      subjectId = subjectId,
      masteryScore = masteryScore,
      independentCorrectCount = independentCorrectCount,
      independentAttemptCount = independentAttemptCount,
      streakCount = streakCount,
      currentDifficulty =
        runCatching { DifficultyLevel.valueOf(currentDifficultyName) }
          .getOrDefault(DifficultyLevel.EASY),
      status =
        runCatching { MasteryStatus.valueOf(statusName) }.getOrDefault(MasteryStatus.LEARNING),
      lastPracticedAt = lastPracticedAt,
      nextReviewDueAt = nextReviewDueAt,
    )

  companion object {
    fun fromDomain(m: LearningMastery): MasteryEntity =
      MasteryEntity(
        topicId = m.topicId,
        subjectId = m.subjectId,
        masteryScore = m.masteryScore,
        independentCorrectCount = m.independentCorrectCount,
        independentAttemptCount = m.independentAttemptCount,
        streakCount = m.streakCount,
        currentDifficultyName = m.currentDifficulty.name,
        statusName = m.status.name,
        lastPracticedAt = m.lastPracticedAt,
        nextReviewDueAt = m.nextReviewDueAt,
      )
  }
}

@Entity(tableName = "case_files")
data class CaseFileEntity(
  @PrimaryKey val id: String,
  val title: String,
  val subjectId: String,
  val topicId: String,
  val statusName: String,
  val primaryMisconceptionName: String,
  val identifiedProblem: String,
  val evidenceSummary: String,
  val detectiveAnalysis: String,
  val learningRecommendation: String,
  val recommendedQuestionIdsCsv: String,
  val prerequisiteTopicId: String?,
  val errorCount: Int,
  val reevaluationSuccessCount: Int,
  val createdAt: Long,
  val updatedAt: Long,
) {
  fun toDomain(): CaseFile =
    CaseFile(
      id = id,
      title = title,
      subjectId = subjectId,
      topicId = topicId,
      status = runCatching { CaseStatus.valueOf(statusName) }.getOrDefault(CaseStatus.NEW),
      primaryMisconception =
        runCatching { MisconceptionType.valueOf(primaryMisconceptionName) }
          .getOrDefault(MisconceptionType.NEEDS_MORE_EVIDENCE),
      identifiedProblem = identifiedProblem,
      evidenceSummary = evidenceSummary,
      detectiveAnalysis = detectiveAnalysis,
      learningRecommendation = learningRecommendation,
      recommendedQuestionIds =
        recommendedQuestionIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
      prerequisiteTopicId = prerequisiteTopicId,
      errorCount = errorCount,
      reevaluationSuccessCount = reevaluationSuccessCount,
      createdAt = createdAt,
      updatedAt = updatedAt,
    )

  companion object {
    fun fromDomain(c: CaseFile): CaseFileEntity =
      CaseFileEntity(
        id = c.id,
        title = c.title,
        subjectId = c.subjectId,
        topicId = c.topicId,
        statusName = c.status.name,
        primaryMisconceptionName = c.primaryMisconception.name,
        identifiedProblem = c.identifiedProblem,
        evidenceSummary = c.evidenceSummary,
        detectiveAnalysis = c.detectiveAnalysis,
        learningRecommendation = c.learningRecommendation,
        recommendedQuestionIdsCsv = c.recommendedQuestionIds.joinToString(","),
        prerequisiteTopicId = c.prerequisiteTopicId,
        errorCount = c.errorCount,
        reevaluationSuccessCount = c.reevaluationSuccessCount,
        createdAt = c.createdAt,
        updatedAt = c.updatedAt,
      )
  }
}

@Entity(tableName = "achievements")
data class AchievementEntity(
  @PrimaryKey val id: String,
  val unlockedAt: Long,
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
  @PrimaryKey val id: Int = 1,
  val displayName: String,
  val gradeName: String,
  val startedAt: Long,
  val totalXp: Int,
  val detectiveLevel: Int,
  val detectiveRankTitle: String,
  val streakDays: Int,
  val lastStudyDayKey: String,
  val solvedCasesCount: Int,
) {
  fun toDomain(): UserProfile =
    UserProfile(
      displayName = displayName,
      gradeName = gradeName,
      startedAt = startedAt,
      totalXp = totalXp,
      detectiveLevel = detectiveLevel,
      detectiveRankTitle = detectiveRankTitle,
      streakDays = streakDays,
      lastStudyDayKey = lastStudyDayKey,
      solvedCasesCount = solvedCasesCount,
    )

  companion object {
    fun fromDomain(p: UserProfile): UserProfileEntity =
      UserProfileEntity(
        id = 1,
        displayName = p.displayName,
        gradeName = p.gradeName,
        startedAt = p.startedAt,
        totalXp = p.totalXp,
        detectiveLevel = p.detectiveLevel,
        detectiveRankTitle = p.detectiveRankTitle,
        streakDays = p.streakDays,
        lastStudyDayKey = p.lastStudyDayKey,
        solvedCasesCount = p.solvedCasesCount,
      )
  }
}

@Entity(tableName = "content_version")
data class ContentVersionEntity(
  @PrimaryKey val id: Int = 1,
  val versionCode: Int,
  val versionName: String,
  val updatedAt: Long,
  val sourceUrl: String,
  val checksumSha256: String,
  val statusMessage: String,
  val isBundled: Boolean,
) {
  fun toDomain(): ContentVersion =
    ContentVersion(
      versionCode = versionCode,
      versionName = versionName,
      updatedAt = updatedAt,
      sourceUrl = sourceUrl,
      checksumSha256 = checksumSha256,
      statusMessage = statusMessage,
      isBundled = isBundled,
    )
}
