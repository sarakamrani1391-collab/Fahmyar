package com.example.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.AttemptRecord
import com.example.domain.model.CaseRoomItem
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ConfidenceOutcomeCell
import com.example.domain.model.Sm2ReviewState
import com.example.domain.model.StudentProfile
import com.example.domain.model.TopicMasteryState
import com.example.domain.model.TopicMasteryStatus

@Entity(tableName = "attempts")
data class AttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val caseId: String,
  val topicId: String,
  val chapterId: String,
  val subjectId: String,
  val selectedLineNumbersCsv: String,
  val selectedMisconceptionId: String,
  val selectedWhyOptionId: String,
  val isLineCorrect: Boolean,
  val isMisconceptionCorrect: Boolean,
  val isWhyCorrect: Boolean,
  val isSolutionBuildCorrect: Boolean,
  val isOverallCorrect: Boolean,
  val confidenceName: String,
  val outcomeCellName: String,
  val timeSpentMs: Long,
  val sessionKey: String,
  val timestamp: Long,
) {
  fun toDomain(): AttemptRecord =
    AttemptRecord(
      id = id,
      caseId = caseId,
      topicId = topicId,
      chapterId = chapterId,
      subjectId = subjectId,
      selectedLineNumbers =
        selectedLineNumbersCsv.split(',').mapNotNull { it.trim().toIntOrNull() },
      selectedMisconceptionId = selectedMisconceptionId,
      selectedWhyOptionId = selectedWhyOptionId,
      isLineCorrect = isLineCorrect,
      isMisconceptionCorrect = isMisconceptionCorrect,
      isWhyCorrect = isWhyCorrect,
      isSolutionBuildCorrect = isSolutionBuildCorrect,
      isOverallCorrect = isOverallCorrect,
      confidence = ConfidenceLevel.valueOf(confidenceName),
      outcomeCell = ConfidenceOutcomeCell.valueOf(outcomeCellName),
      timeSpentMs = timeSpentMs,
      sessionKey = sessionKey,
      timestamp = timestamp,
    )

  companion object {
    fun fromDomain(record: AttemptRecord): AttemptEntity =
      AttemptEntity(
        id = record.id,
        caseId = record.caseId,
        topicId = record.topicId,
        chapterId = record.chapterId,
        subjectId = record.subjectId,
        selectedLineNumbersCsv = record.selectedLineNumbers.joinToString(","),
        selectedMisconceptionId = record.selectedMisconceptionId,
        selectedWhyOptionId = record.selectedWhyOptionId,
        isLineCorrect = record.isLineCorrect,
        isMisconceptionCorrect = record.isMisconceptionCorrect,
        isWhyCorrect = record.isWhyCorrect,
        isSolutionBuildCorrect = record.isSolutionBuildCorrect,
        isOverallCorrect = record.isOverallCorrect,
        confidenceName = record.confidence.name,
        outcomeCellName = record.outcomeCell.name,
        timeSpentMs = record.timeSpentMs,
        sessionKey = record.sessionKey,
        timestamp = record.timestamp,
      )
  }
}

@Entity(tableName = "case_room")
data class CaseRoomEntity(
  @PrimaryKey val caseId: String,
  val title: String,
  val chapterId: String,
  val topicId: String,
  val statusName: String,
  val primaryMisconceptionId: String?,
  val evidenceHistoryJoined: String,
  val errorCount: Int,
  val reevaluationSuccessCount: Int,
  val updatedAt: Long,
) {
  fun toDomain(): CaseRoomItem =
    CaseRoomItem(
      caseId = caseId,
      title = title,
      chapterId = chapterId,
      topicId = topicId,
      status = CaseRoomStatus.valueOf(statusName),
      primaryMisconceptionId = primaryMisconceptionId,
      evidenceHistory =
        if (evidenceHistoryJoined.isBlank()) emptyList()
        else evidenceHistoryJoined.split("||"),
      errorCount = errorCount,
      reevaluationSuccessCount = reevaluationSuccessCount,
      updatedAt = updatedAt,
    )

  companion object {
    fun fromDomain(item: CaseRoomItem): CaseRoomEntity =
      CaseRoomEntity(
        caseId = item.caseId,
        title = item.title,
        chapterId = item.chapterId,
        topicId = item.topicId,
        statusName = item.status.name,
        primaryMisconceptionId = item.primaryMisconceptionId,
        evidenceHistoryJoined = item.evidenceHistory.joinToString("||"),
        errorCount = item.errorCount,
        reevaluationSuccessCount = item.reevaluationSuccessCount,
        updatedAt = item.updatedAt,
      )
  }
}

@Entity(tableName = "sm2_reviews")
data class Sm2ReviewEntity(
  @PrimaryKey val caseId: String,
  val topicId: String,
  val chapterId: String,
  val easinessFactor: Float,
  val intervalDays: Int,
  val repetitions: Int,
  val lastReviewedAt: Long,
  val nextReviewDueAt: Long,
) {
  fun toDomain(): Sm2ReviewState =
    Sm2ReviewState(
      caseId = caseId,
      topicId = topicId,
      chapterId = chapterId,
      easinessFactor = easinessFactor,
      intervalDays = intervalDays,
      repetitions = repetitions,
      lastReviewedAt = lastReviewedAt,
      nextReviewDueAt = nextReviewDueAt,
    )

  companion object {
    fun fromDomain(s: Sm2ReviewState): Sm2ReviewEntity =
      Sm2ReviewEntity(
        caseId = s.caseId,
        topicId = s.topicId,
        chapterId = s.chapterId,
        easinessFactor = s.easinessFactor,
        intervalDays = s.intervalDays,
        repetitions = s.repetitions,
        lastReviewedAt = s.lastReviewedAt,
        nextReviewDueAt = s.nextReviewDueAt,
      )
  }
}

@Entity(tableName = "topic_mastery")
data class TopicMasteryEntity(
  @PrimaryKey val topicId: String,
  val chapterId: String,
  val distinctSessionsCount: Int,
  val validNonGuessingAttempts: Int,
  val weightedScore: Float,
  val statusName: String,
  val lastPracticedAt: Long,
) {
  fun toDomain(): TopicMasteryState =
    TopicMasteryState(
      topicId = topicId,
      chapterId = chapterId,
      distinctSessionsCount = distinctSessionsCount,
      validNonGuessingAttempts = validNonGuessingAttempts,
      weightedScore = weightedScore,
      status = TopicMasteryStatus.valueOf(statusName),
      lastPracticedAt = lastPracticedAt,
    )

  companion object {
    fun fromDomain(m: TopicMasteryState): TopicMasteryEntity =
      TopicMasteryEntity(
        topicId = m.topicId,
        chapterId = m.chapterId,
        distinctSessionsCount = m.distinctSessionsCount,
        validNonGuessingAttempts = m.validNonGuessingAttempts,
        weightedScore = m.weightedScore,
        statusName = m.status.name,
        lastPracticedAt = m.lastPracticedAt,
      )
  }
}

@Entity(tableName = "teach_progress")
data class TeachProgressEntity(
  @PrimaryKey val teachCaseId: String,
  val isConvinced: Boolean,
  val attemptsCount: Int,
  val updatedAt: Long,
)

@Entity(tableName = "teacher_approved_overrides")
data class TeacherApprovedOverrideEntity(
  @PrimaryKey val misconceptionId: String,
  val approvedAt: Long,
)

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
  @PrimaryKey val id: Int = 1,
  val displayName: String,
  val gradeName: String,
  val totalXp: Int,
  val level: Int,
  val rankTitle: String,
  val solvedCrimeCasesCount: Int,
  val convincedDetectiveCount: Int,
  val currentSessionKey: String,
) {
  fun toDomain(): StudentProfile =
    StudentProfile(
      displayName = displayName,
      gradeName = gradeName,
      totalXp = totalXp,
      level = level,
      rankTitle = rankTitle,
      solvedCrimeCasesCount = solvedCrimeCasesCount,
      convincedDetectiveCount = convincedDetectiveCount,
      currentSessionKey = currentSessionKey,
    )

  companion object {
    fun fromDomain(p: StudentProfile): StudentProfileEntity =
      StudentProfileEntity(
        id = 1,
        displayName = p.displayName,
        gradeName = p.gradeName,
        totalXp = p.totalXp,
        level = p.level,
        rankTitle = p.rankTitle,
        solvedCrimeCasesCount = p.solvedCrimeCasesCount,
        convincedDetectiveCount = p.convincedDetectiveCount,
        currentSessionKey = p.currentSessionKey,
      )
  }
}

@Entity(tableName = "unlocked_badges")
data class UnlockedBadgeEntity(
  @PrimaryKey val badgeId: String,
  val unlockedAt: Long,
)
