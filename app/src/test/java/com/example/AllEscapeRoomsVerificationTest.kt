package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.EscapeRoomCatalog
import com.example.data.local.datastore.UserPreferencesDataStore
import com.example.domain.engine.EscapeRoomEngine
import com.example.domain.model.AppColorTheme
import com.example.domain.model.EscapePuzzle
import com.example.domain.model.EscapePuzzleInputType
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.ThemePreference
import kotlin.math.hypot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AllEscapeRoomsVerificationTest {

  @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `structural integrity holds across all 8 escape rooms zones objects clues puzzles and non-overlap`() {
    val rooms = EscapeRoomCatalog.allRooms
    assertEquals(8, rooms.size)
    assertEquals(8, rooms.map { it.id }.toSet().size)
    assertEquals(8, rooms.map { it.chapterNumber }.toSet().size)
    assertEquals(8, rooms.map { it.visualTheme }.toSet().size)

    rooms.forEach { room ->
      assertTrue("${room.id} must be playable", room.isPlayable)
      assertTrue("${room.id} badgeTitle missing", room.badgeTitle.isNotBlank())
      assertTrue("${room.id} badgeDescription missing", room.badgeDescription.isNotBlank())
      assertEquals("${room.id} must have 3 zones", 3, room.zones.size)
      assertEquals(listOf(1, 2, 3), room.zones.map { it.orderIndex })
      assertEquals(null, room.zones.first().requiredSolvedPuzzleId)

      if (room.chapterNumber >= 2) {
        assertTrue("${room.id} must have >= 8 puzzles", room.puzzles.size >= 8)
        assertTrue("${room.id} must have >= 6 clues", room.clues.size >= 6)
        assertTrue("${room.id} must have >= 12 objects", room.objects.size >= 12)
      }

      // Unique IDs
      assertEquals(room.zones.size, room.zones.map { it.id }.toSet().size)
      assertEquals(room.clues.size, room.clues.map { it.id }.toSet().size)
      assertEquals(room.puzzles.size, room.puzzles.map { it.id }.toSet().size)
      assertEquals(room.objects.size, room.objects.map { it.id }.toSet().size)

      val puzzleIds = room.puzzles.map { it.id }.toSet()
      val clueIds = room.clues.map { it.id }.toSet()
      val zoneIds = room.zones.map { it.id }.toSet()

      // Zone prerequisite & adjacency validity
      room.zones.forEach { z ->
        z.requiredSolvedPuzzleId?.let { req ->
          assertTrue("${room.id} zone ${z.id} unknown req $req", req in puzzleIds)
        }
        z.adjacentZoneIds.forEach { adj ->
          assertTrue("${room.id} zone ${z.id} unknown adj $adj", adj in zoneIds)
        }
      }

      // Every puzzle quality validation
      room.puzzles.forEach { p ->
        assertTrue("${room.id}:${p.id} needs >=2 hints", p.hints.size >= 2)
        assertTrue("${room.id}:${p.id} needs >=3 explanation steps", p.stepByStepExplanation.size >= 3)
        assertTrue("${room.id}:${p.id} missing misconceptionSummary", p.misconceptionSummary.isNotBlank())
        assertTrue("${room.id}:${p.id} missing conceptTag", p.conceptTag.isNotBlank())

        when (p.inputType) {
          EscapePuzzleInputType.SINGLE_CHOICE,
          EscapePuzzleInputType.MULTI_SELECT -> {
            assertTrue("${p.id} options non-empty", p.options.size >= 3)
            assertTrue("${p.id} correctOptionIds non-empty", p.correctOptionIds.isNotEmpty())
            val optIds = p.options.map { it.id }.toSet()
            assertEquals(p.options.size, optIds.size)
            assertTrue("${p.id} correctOptionIds valid", p.correctOptionIds.all { it in optIds })
            p.options.filter { it.id !in p.correctOptionIds }.forEach { wrong ->
              assertTrue("${room.id}:${p.id}:${wrong.id} needs wrongFeedback", wrong.wrongFeedback.isNotBlank())
            }
          }
          EscapePuzzleInputType.NUMERIC_INPUT -> {
            assertNotNull("${room.id}:${p.id} expectedNumericAnswer missing", p.expectedNumericAnswer)
            assertFalse(
              "${room.id}:${p.id} trap hints cannot contain expected answer",
              p.expectedNumericAnswer!! in p.numericMisconceptionHints.keys,
            )
          }
          EscapePuzzleInputType.ORDERING -> {
            assertTrue("${p.id} ordering needs >=3 options", p.options.size >= 3)
            assertEquals(p.options.map { it.id }.toSet(), p.orderingTargetIds.toSet())
          }
          EscapePuzzleInputType.MULTI_BLANK -> {
            assertTrue("${p.id} multi_blank needs >=2 slots", p.blankSlots.size >= 2)
            p.blankSlots.forEach { slot ->
              assertTrue("${p.id}:${slot.id} needs >=2 choices", slot.choices.size >= 2)
              val chIds = slot.choices.map { it.id }.toSet()
              assertTrue("${p.id}:${slot.id} valid correctChoiceId", slot.correctChoiceId in chIds)
              slot.choices.filter { it.id != slot.correctChoiceId }.forEach { bad ->
                assertTrue("${p.id}:${slot.id}:${bad.id} needs wrongFeedback", bad.wrongFeedback.isNotBlank())
              }
            }
          }
        }
      }

      // Objects references + spatial separation within each zone
      val objectsByZone = room.objects.groupBy { it.zoneId }
      room.objects.forEach { obj ->
        assertTrue("${room.id}:${obj.id} unknown zone ${obj.zoneId}", obj.zoneId in zoneIds)
        obj.clueRewardId?.let { c -> assertTrue("${room.id}:${obj.id} unknown clue $c", c in clueIds) }
        obj.puzzleId?.let { pid -> assertTrue("${room.id}:${obj.id} unknown puzzle $pid", pid in puzzleIds) }
        obj.targetZoneId?.let { tz -> assertTrue("${room.id}:${obj.id} unknown targetZone $tz", tz in zoneIds) }
        obj.unlocksZoneId?.let { uz -> assertTrue("${room.id}:${obj.id} unknown unlocksZone $uz", uz in zoneIds) }
        obj.requiredSolvedPuzzleIds.forEach { req ->
          assertTrue("${room.id}:${obj.id} unknown reqPuzzle $req", req in puzzleIds)
        }
      }

      objectsByZone.forEach { (zoneId, zObjects) ->
        for (i in zObjects.indices) {
          for (j in i + 1 until zObjects.size) {
            val a = zObjects[i]
            val b = zObjects[j]
            val dist = hypot((a.isoX - b.isoX).toDouble(), (a.isoY - b.isoY).toDouble())
            assertTrue(
              "${room.id}:$zoneId objects ${a.id} & ${b.id} overlap too closely ($dist)",
              dist >= 0.14,
            )
          }
        }
      }
    }
  }

  @Test
  fun `full programmatic playthrough of all 56 puzzles in chapters 2 through 8 verifies traps answers clues and bestScore`() {
    val engine = EscapeRoomEngine()
    val newRooms = EscapeRoomCatalog.allRooms.filter { it.chapterNumber in 2..8 }
    assertEquals(7, newRooms.size)

    var totalPuzzlesSolved = 0
    newRooms.forEach { room ->
      var progress = engine.initialProgress(room, nowMs = 1_000L)

      // Inspect every clue-giving or zone-unlocked object reachable along the path
      room.puzzles.forEach { puzzle ->
        val wrongOutcome = submitWrongAttempt(engine, room, progress, puzzle)
        assertFalse("${room.id}:${puzzle.id} wrong attempt should fail", wrongOutcome.isCorrect)
        assertTrue(
          "${room.id}:${puzzle.id} wrong feedback should be non-blank",
          wrongOutcome.feedbackMessage.isNotBlank(),
        )
        progress = wrongOutcome.updatedProgress

        val rightOutcome = submitRightAttempt(engine, room, progress, puzzle)
        assertTrue(
          "${room.id}:${puzzle.id} right attempt should succeed (got: ${rightOutcome.feedbackMessage})",
          rightOutcome.isCorrect,
        )
        progress = rightOutcome.updatedProgress
        totalPuzzlesSolved += 1
      }

      // Inspect all objects now that all puzzles are solved
      room.objects.forEach { obj ->
        val (nextP, _) = engine.inspectObject(room, progress, obj)
        progress = nextP
      }

      assertTrue("${room.id} must be completed", progress.isCompleted)
      assertEquals(room.puzzles.size, progress.solvedPuzzleIds.size)
      assertEquals(room.clues.size, progress.collectedClueIds.size)
      assertTrue("${room.id} bestScore must be > 0", progress.bestScore > 0)
      assertTrue(progress.bestScore >= progress.finalScore)
    }

    assertEquals(56, totalPuzzlesSolved)
  }

  @Test
  fun `escape hub renders all 8 playable rooms and chapter 4 ordering puzzle works interactively under theme change`() {
    composeRule.waitUntil(timeoutMillis = 20_000) {
      composeRule.onAllNodesWithTag("home_ready_card").fetchSemanticsNodes().isNotEmpty()
    }

    runTest {
      val prefs = UserPreferencesDataStore(ApplicationProvider.getApplicationContext())
      prefs.setColorTheme(AppColorTheme.OCEAN_BLUE)
      prefs.setThemePreference(ThemePreference.DARK)
      prefs.setFontScaleLevel(FontScaleLevel.LARGE)
    }

    composeRule.onNodeWithTag("nav_escape_rooms").performClick()
    composeRule.waitUntil(timeoutMillis = 10_000) {
      composeRule.onAllNodesWithTag("escape_rooms_hub_list").fetchSemanticsNodes().isNotEmpty()
    }

    // All 8 rooms present and playable (no upcoming section header)
    assertTrue(composeRule.onAllNodesWithText("در حال ساخت").fetchSemanticsNodes().isEmpty())
    for (ch in 1..8) {
      composeRule
        .onNodeWithTag("escape_rooms_hub_list")
        .performScrollToNode(hasTestTag("escape_room_card_room_ch$ch"))
      composeRule.onNodeWithTag("escape_room_card_room_ch$ch").assertIsDisplayed()
    }

    // Open Chapter 4 (Powers & Roots) -> tests Ordering puzzle + DataStore persistence
    composeRule
      .onNodeWithTag("escape_rooms_hub_list")
      .performScrollToNode(hasTestTag("escape_room_open_room_ch4"))
    composeRule.onNodeWithTag("escape_room_open_room_ch4").performClick()
    composeRule.waitUntil(timeoutMillis = 10_000) {
      composeRule.onAllNodesWithTag("escape_isometric_canvas").fetchSemanticsNodes().isNotEmpty()
    }

    // Inspect clue board first
    composeRule.onNodeWithTag("iso_object_ch4_obj_board_neg").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_clue_modal").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithText("ثبت در ذهن").performClick()
    composeRule.waitForIdle()

    // Open Ordering puzzle on Power Core (options initially [o_a, o_c, o_d, o_b], target [o_a, o_b, o_c, o_d])
    composeRule.onNodeWithTag("iso_object_ch4_obj_core_order").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_order_item_o_b").fetchSemanticsNodes().isNotEmpty()
    }

    // Wrong order check first
    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_feedback_wrong").fetchSemanticsNodes().isNotEmpty()
    }

    // Move o_b up twice so order becomes [o_a, o_b, o_c, o_d]
    composeRule.onNodeWithTag("escape_order_up_o_b").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("escape_order_up_o_b").performScrollTo().performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_feedback_success").fetchSemanticsNodes().isNotEmpty()
    }

    composeRule.onNodeWithTag("escape_continue_button").performClick()
    composeRule.waitForIdle()

    runTest {
      val prefs = UserPreferencesDataStore(ApplicationProvider.getApplicationContext())
      val savedCh4 = prefs.escapeRoomProgressById.first()["room_ch4"]
      assertNotNull(savedCh4)
      assertTrue("p4_1_negative_fraction_order" in savedCh4!!.solvedPuzzleIds)
      assertTrue(savedCh4.bestScore > 0)
      prefs.resetAppearanceDefaults()
      prefs.clearEscapeRoomProgress("room_ch4")
    }
  }

  private fun submitWrongAttempt(
    engine: EscapeRoomEngine,
    room: com.example.domain.model.EscapeRoomDefinition,
    progress: com.example.domain.model.EscapeRoomProgress,
    puzzle: EscapePuzzle,
  ) =
    when (puzzle.inputType) {
      EscapePuzzleInputType.SINGLE_CHOICE -> {
        val wrongOpt = puzzle.options.first { it.id !in puzzle.correctOptionIds }
        engine.evaluatePuzzleSubmission(room, progress, puzzle, selectedOptionIds = setOf(wrongOpt.id))
      }
      EscapePuzzleInputType.MULTI_SELECT -> {
        val wrongOpt = puzzle.options.first { it.id !in puzzle.correctOptionIds }
        engine.evaluatePuzzleSubmission(room, progress, puzzle, selectedOptionIds = setOf(wrongOpt.id))
      }
      EscapePuzzleInputType.NUMERIC_INPUT -> {
        val trap = puzzle.numericMisconceptionHints.keys.firstOrNull() ?: (puzzle.expectedNumericAnswer!! + 1)
        engine.evaluatePuzzleSubmission(room, progress, puzzle, numericInputText = trap.toString())
      }
      EscapePuzzleInputType.ORDERING -> {
        val reversed = puzzle.orderingTargetIds.reversed()
        val wrongOrder = if (reversed == puzzle.orderingTargetIds) puzzle.options.map { it.id } else reversed
        engine.evaluatePuzzleSubmission(room, progress, puzzle, selectedOrderedIds = wrongOrder)
      }
      EscapePuzzleInputType.MULTI_BLANK -> {
        val wrongBlanks =
          puzzle.blankSlots.associate { slot ->
            slot.id to slot.choices.first { it.id != slot.correctChoiceId }.id
          }
        engine.evaluatePuzzleSubmission(room, progress, puzzle, selectedBlankAnswers = wrongBlanks)
      }
    }

  private fun submitRightAttempt(
    engine: EscapeRoomEngine,
    room: com.example.domain.model.EscapeRoomDefinition,
    progress: com.example.domain.model.EscapeRoomProgress,
    puzzle: EscapePuzzle,
  ) =
    when (puzzle.inputType) {
      EscapePuzzleInputType.SINGLE_CHOICE,
      EscapePuzzleInputType.MULTI_SELECT ->
        engine.evaluatePuzzleSubmission(room, progress, puzzle, selectedOptionIds = puzzle.correctOptionIds)
      EscapePuzzleInputType.NUMERIC_INPUT ->
        engine.evaluatePuzzleSubmission(room, progress, puzzle, numericInputText = puzzle.expectedNumericAnswer.toString())
      EscapePuzzleInputType.ORDERING ->
        engine.evaluatePuzzleSubmission(room, progress, puzzle, selectedOrderedIds = puzzle.orderingTargetIds)
      EscapePuzzleInputType.MULTI_BLANK ->
        engine.evaluatePuzzleSubmission(
          room,
          progress,
          puzzle,
          selectedBlankAnswers = puzzle.blankSlots.associate { it.id to it.correctChoiceId },
        )
    }
}
