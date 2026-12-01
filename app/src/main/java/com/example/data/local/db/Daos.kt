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
  suspend fun insertAttempt(attempt: AttemptEntity): Long

  @Query("SELECT * FROM learning_mastery")
  fun observeAllMastery(): Flow<List<MasteryEntity>>

  @Query("SELECT * FROM learning_mastery WHERE topicId = :topicId LIMIT 1")
  suspend fun getMasteryForTopic(topicId: String): MasteryEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMastery(mastery: MasteryEntity)

  @Query("SELECT * FROM case_files ORDER BY updatedAt DESC")
  fun observeAllCaseFiles(): Flow<List<CaseFileEntity>>

  @Query("SELECT * FROM case_files WHERE topicId = :topicId LIMIT 1")
  suspend fun getCaseFileByTopic(topicId: String): CaseFileEntity?

  @Query("SELECT * FROM case_files WHERE id = :caseId LIMIT 1")
  suspend fun getCaseFileById(caseId: String): CaseFileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCaseFile(caseFile: CaseFileEntity)

  @Query("SELECT * FROM achievements")
  fun observeUnlockedAchievements(): Flow<List<AchievementEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertUnlockedAchievements(items: List<AchievementEntity>)

  @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
  fun observeUserProfile(): Flow<UserProfileEntity?>

  @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
  suspend fun getUserProfileOnce(): UserProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUserProfile(profile: UserProfileEntity)

  @Query("SELECT * FROM content_version WHERE id = 1 LIMIT 1")
  fun observeContentVersion(): Flow<ContentVersionEntity?>

  @Query("SELECT * FROM content_version WHERE id = 1 LIMIT 1")
  suspend fun getContentVersionOnce(): ContentVersionEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertContentVersion(version: ContentVersionEntity)
}
