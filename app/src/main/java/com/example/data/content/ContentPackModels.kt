package com.example.data.content

import com.example.domain.model.Subject
import kotlinx.serialization.Serializable

@Serializable
data class PackFileEntry(
  val subjectId: String,
  val fileName: String,
  val sha256: String = "",
)

@Serializable
data class ContentPackManifest(
  val versionCode: Int,
  val versionName: String,
  val releasedAt: String,
  val notes: String = "",
  val subjects: List<PackFileEntry>,
)

@Serializable
data class SubjectPack(
  val versionCode: Int,
  val subject: Subject,
)
