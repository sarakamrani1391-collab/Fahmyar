package com.example.domain.engine

import com.example.domain.model.PrerequisiteGraph
import com.example.domain.model.PrerequisiteNode

/**
 * موتور گراف پیش‌نیازها:
 * مباحث پیش‌نیاز مرتبط در ریاضی نهم و «یادآوری‌های کوتاه» پایه هفتم و هشتم را پیشنهاد می‌دهد.
 */
class PrerequisiteGraphEngine {

  fun findDirectPrerequisites(
    topicOrNodeId: String,
    graph: PrerequisiteGraph,
  ): List<PrerequisiteNode> {
    val nodeMap = graph.nodes.associateBy { it.id }
    val directIds = graph.edges.filter { it.toNodeId == topicOrNodeId }.map { it.fromNodeId }
    return directIds.mapNotNull { nodeMap[it] }
  }

  fun findRootChain(
    topicOrNodeId: String,
    graph: PrerequisiteGraph,
  ): List<PrerequisiteNode> {
    val nodeMap = graph.nodes.associateBy { it.id }
    val visited = linkedSetOf<String>()
    val queue = ArrayDeque<String>()
    queue.add(topicOrNodeId)

    while (queue.isNotEmpty()) {
      val current = queue.removeFirst()
      graph.edges
        .filter { it.toNodeId == current }
        .forEach { edge ->
          if (visited.add(edge.fromNodeId)) {
            queue.add(edge.fromNodeId)
          }
        }
    }
    return visited.mapNotNull { nodeMap[it] }
  }
}
