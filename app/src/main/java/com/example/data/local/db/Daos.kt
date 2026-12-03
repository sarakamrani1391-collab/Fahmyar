package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningDao {

  @Query("SELECT * FROM attempts ORDER BY timestamp DESC")
  fun observeAllAttempts(): Flow<List<AttemptEntity>>

  @Query("SELECT * FROM attempts WHERE topicId = :topicId ORDER BY timestamp ASC")
  suspend fun getAttemptsForTopic(topicId: String): List<AttemptEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAttempt(entity: AttemptEntity)

  @Query("SELECT * FROM case_room ORDER BY updatedAt DESC")
  fun observeCaseRoom(): Flow<List<CaseRoomEntity>>

  @Query("SELECT * FROM case_room WHERE caseId = :caseId LIMIT 1")
  suspend fun getCaseRoomItem(caseId: String): CaseRoomEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCaseRoomItem(entity: CaseRoomEntity)

  @Query("SELECT * FROM sm2_reviews ORDER BY nextReviewDueAt ASC")
  fun observeSm2Reviews(): Flow<List<Sm2ReviewEntity>>

  @Query("SELECT * FROM sm2_reviews WHERE caseId = :caseId LIMIT 1")
  suspend fun getSm2Review(caseId: String): Sm2ReviewEntity?

  @Query("SELECT * FROM sm2_reviews WHERE topicId = :topicId")
  suspend fun getSm2ReviewsForTopic(topicId: String): List<Sm2ReviewEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSm2Review(entity: Sm2ReviewEntity)

  @Query("SELECT * FROM topic_mastery")
  fun observeTopicMasteries(): Flow<List<TopicMasteryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTopicMastery(entity: TopicMasteryEntity)

  @Query("SELECT * FROM teach_progress")
  fun observeTeachProgress(): Flow<List<TeachProgressEntity>>

  @Query("SELECT * FROM teach_progress WHERE teachCaseId = :teachCaseId LIMIT 1")
  suspend fun getTeachProgress(teachCaseId: String): TeachProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTeachProgress(entity: TeachProgressEntity)

  @Query("SELECT * FROM teacher_approved_overrides")
  fun observeTeacherApprovedOverrides(): Flow<List<TeacherApprovedOverrideEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTeacherApprovedOverride(entity: TeacherApprovedOverrideEntity)

  @Query("DELETE FROM teacher_approved_overrides WHERE misconceptionId = :misconceptionId")
  suspend fun deleteTeacherApprovedOverride(misconceptionId: String)

  @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
  fun observeStudentProfile(): Flow<StudentProfileEntity?>

  @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
  suspend fun getStudentProfileOnce(): StudentProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStudentProfile(entity: StudentProfileEntity)

  @Query("SELECT * FROM unlocked_badges")
  fun observeUnlockedBadges(): Flow<List<UnlockedBadgeEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertUnlockedBadges(entities: List<UnlockedBadgeEntity>)
}
