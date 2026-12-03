package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class PrerequisiteNode(
  val id: String,
  val title: String,
  val grade: Int,
  val isQuickReminderOnly: Boolean = false,
  val shortReminderText: String = "",
)

@Serializable
data class PrerequisiteEdge(
  val fromNodeId: String,
  val toNodeId: String,
)

@Serializable
data class PrerequisiteGraph(
  val nodes: List<PrerequisiteNode>,
  val edges: List<PrerequisiteEdge>,
)
