package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.EscapeRoomCatalog
import com.example.data.local.datastore.UserPreferencesDataStore
import com.example.domain.engine.EscapeRoomEngine
import com.example.domain.model.AppColorTheme
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.ThemePreference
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
class EscapeRoomRobolectricTest {

  @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `escape room catalog and engine enforce 8 chapters ch1 puzzles clues hints and progression`() {
    val rooms = EscapeRoomCatalog.allRooms
    assertEquals(8, rooms.size)
    rooms.forEach { assertTrue("Expected ${it.id} to be playable", it.isPlayable) }
    assertEquals("math9_ch1", rooms.first().chapterId)

    val room = EscapeRoomCatalog.chapter1SetsRoom
    assertEquals(3, room.zones.size)
    assertEquals(6, room.puzzles.size)
    assertEquals(6, room.clues.size)

    val engine = EscapeRoomEngine()
    var progress = engine.initialProgress(room, nowMs = 1_000L)

    // Zone 2 locked initially
    assertFalse(engine.isZoneUnlocked(room.zoneById("zone_library")!!, progress))
    assertFalse(engine.isZoneUnlocked(room.zoneById("zone_observatory")!!, progress))

    // Wrong multi-select on Puzzle 1 triggers diagnostic & wrong count
    val p1 = room.puzzleById("p1_nested_membership")!!
    val p1Wrong = engine.evaluatePuzzleSubmission(room, progress, p1, selectedOptionIds = setOf("opt_1b"))
    assertFalse(p1Wrong.isCorrect)
    assertTrue(p1Wrong.feedbackMessage.isNotBlank())
    progress = p1Wrong.updatedProgress
    assertEquals(1, progress.wrongAnswersCount)

    // Request hint
    val (afterHint, hint1) = engine.revealNextHint(room, progress, p1)
    assertNotNull(hint1)
    assertEquals(1, afterHint.hintsUsedCount)
    progress = afterHint

    // Solve all 6 puzzles sequentially (testing Persian digits on numeric locks + misconception traps)
    val p1Right = engine.evaluatePuzzleSubmission(room, progress, p1, selectedOptionIds = setOf("opt_1a", "opt_1c"))
    assertTrue(p1Right.isCorrect)
    progress = p1Right.updatedProgress
    assertTrue(engine.isZoneUnlocked(room.zoneById("zone_library")!!, progress))

    val p2 = room.puzzleById("p2_partition_complement")!!
    val p2Trap = engine.evaluatePuzzleSubmission(room, progress, p2, numericInputText = "۱۵")
    assertFalse(p2Trap.isCorrect)
    assertTrue(p2Trap.feedbackMessage.contains("۱۵"))
    val p2Right = engine.evaluatePuzzleSubmission(room, progress, p2, numericInputText = "۱۰")
    assertTrue(p2Right.isCorrect)
    progress = p2Right.updatedProgress

    val p3 = room.puzzleById("p3_pairwise_sum")!!
    val p3Trap = engine.evaluatePuzzleSubmission(room, progress, p3, selectedOptionIds = setOf("opt_3d"))
    assertFalse(p3Trap.isCorrect)
    assertTrue(p3Trap.feedbackMessage.contains("تمایز"))
    val p3Right = engine.evaluatePuzzleSubmission(room, progress, p3, selectedOptionIds = setOf("opt_3a"))
    assertTrue(p3Right.isCorrect)
    progress = p3Right.updatedProgress
    assertTrue(engine.isZoneUnlocked(room.zoneById("zone_observatory")!!, progress))

    val p4 = room.puzzleById("p4_venn_inclusion")!!
    val p4Trap = engine.evaluatePuzzleSubmission(room, progress, p4, numericInputText = "29")
    assertFalse(p4Trap.isCorrect)
    assertTrue(p4Trap.feedbackMessage.contains("فقط C"))
    val p4Right = engine.evaluatePuzzleSubmission(room, progress, p4, numericInputText = "۳۳")
    assertTrue(p4Right.isCorrect)
    progress = p4Right.updatedProgress

    val p5 = room.puzzleById("p5_bijection_codes")!!
    val p5Trap = engine.evaluatePuzzleSubmission(room, progress, p5, numericInputText = "۴۸")
    assertFalse(p5Trap.isCorrect)
    assertTrue(p5Trap.feedbackMessage.contains("تهی"))
    val p5Right = engine.evaluatePuzzleSubmission(room, progress, p5, numericInputText = "49")
    assertTrue(p5Right.isCorrect)
    progress = p5Right.updatedProgress

    val p6 = room.puzzleById("p6_restricted_sample_space")!!
    val p6Trap = engine.evaluatePuzzleSubmission(room, progress, p6, selectedOptionIds = setOf("opt_6b"))
    assertFalse(p6Trap.isCorrect)
    assertTrue(p6Trap.feedbackMessage.contains("۱۱تایی"))
    val p6Right = engine.evaluatePuzzleSubmission(room, progress, p6, selectedOptionIds = setOf("opt_6a"))
    assertTrue(p6Right.isCorrect)
    assertTrue(p6Right.roomJustCompleted)
    progress = p6Right.updatedProgress

    assertTrue(progress.isCompleted)
    assertEquals(6, progress.solvedPuzzleIds.size)
    assertTrue(progress.finalScore > 0)
  }

  @Test
  fun `user completes Chapter 1 2_5D isometric escape room with persistence across recreate and dark theme`() {
    composeRule.waitUntil(timeoutMillis = 20_000) {
      composeRule.onAllNodesWithTag("home_ready_card").fetchSemanticsNodes().isNotEmpty()
    }

    // Apply dark mode + Lilac Purple + Large font to also verify escape room adapts cleanly
    runTest {
      val prefs = UserPreferencesDataStore(ApplicationProvider.getApplicationContext())
      prefs.setColorTheme(AppColorTheme.LILAC_PURPLE)
      prefs.setThemePreference(ThemePreference.DARK)
      prefs.setFontScaleLevel(FontScaleLevel.LARGE)
    }

    // Open Escape Rooms tab
    composeRule.onNodeWithTag("nav_escape_rooms").performClick()
    composeRule.waitUntil(timeoutMillis = 10_000) {
      composeRule.onAllNodesWithTag("escape_rooms_hub_list").fetchSemanticsNodes().isNotEmpty()
    }

    // Verify all 8 chapters exist (Ch1 playable, Ch2..8 coming soon)
    for (ch in 1..8) {
      composeRule.onNodeWithTag("escape_rooms_hub_list").performScrollToNode(hasTestTag("escape_room_card_room_ch$ch"))
      composeRule.onNodeWithTag("escape_room_card_room_ch$ch").assertIsDisplayed()
    }

    // Scroll back to Ch1 and launch Escape Room
    composeRule.onNodeWithTag("escape_rooms_hub_list").performScrollToNode(hasTestTag("escape_room_open_room_ch1"))
    composeRule.onNodeWithTag("escape_room_open_room_ch1").performClick()

    composeRule.waitUntil(timeoutMillis = 10_000) {
      composeRule.onAllNodesWithTag("escape_isometric_canvas").fetchSemanticsNodes().isNotEmpty()
    }

    // 1. Inspect Entrance Board clue in Zone 1 via 2.5D canvas hotspot
    composeRule.onNodeWithTag("iso_object_obj_board_intro").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_clue_modal").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithText("ثبت در ذهن").performClick()
    composeRule.waitForIdle()

    // 2. Tap locked library door -> locked banner displays
    composeRule.onNodeWithTag("iso_object_obj_door_library").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_locked_banner").fetchSemanticsNodes().isNotEmpty()
    }

    // 3. Solve Puzzle 1 (wrong option first -> verify error feedback, then hint, then correct)
    composeRule.onNodeWithTag("iso_object_obj_desk_ledger").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_puzzle_dialog").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_option_opt_1b").performScrollTo().performClick()
    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_feedback_wrong").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_hint_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    // Deselect 1b, select 1a & 1c
    composeRule.onNodeWithTag("escape_option_opt_1b").performScrollTo().performClick()
    composeRule.onNodeWithTag("escape_option_opt_1a").performScrollTo().performClick()
    composeRule.onNodeWithTag("escape_option_opt_1c").performScrollTo().performClick()
    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_feedback_success").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_enter_unlocked_zone_button").performClick()
    composeRule.waitForIdle()

    // 4. Zone 2: Solve Puzzle 2 (partition = 10) & Puzzle 3 (pairwise sum = opt_3a)
    composeRule.onNodeWithTag("iso_object_obj_shelf_partition").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_numeric_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_numeric_input").performScrollTo().performTextReplacement("10")
    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_continue_button").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_continue_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_puzzle_dialog").fetchSemanticsNodes().isEmpty()
    }
    composeRule.waitForIdle()

    // Ensure chest object unlocked (no locked banner) and opens Puzzle 3
    composeRule.onNodeWithTag("iso_object_obj_chest_chain").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_puzzle_dialog").fetchSemanticsNodes().isNotEmpty() ||
        composeRule.onAllNodesWithTag("escape_locked_banner").fetchSemanticsNodes().isNotEmpty()
    }
    assertTrue(
      "Expected Puzzle 3 dialog to open instead of locked banner",
      composeRule.onAllNodesWithTag("escape_puzzle_dialog").fetchSemanticsNodes().isNotEmpty(),
    )
    composeRule.onNodeWithTag("escape_option_opt_3a").performScrollTo().performClick()
    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_enter_unlocked_zone_button").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_enter_unlocked_zone_button").performClick()
    composeRule.waitForIdle()

    // 5. Zone 3: Solve Puzzle 4 (Venn 3 min union = 33), Puzzle 5 (Bijection odd+even = 49), Puzzle 6 (Sample space = opt_6a)
    composeRule.onNodeWithTag("iso_object_obj_venn_board").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_venn3_diagram").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_numeric_input").performScrollTo().performTextReplacement("33")
    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_continue_button").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_continue_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("iso_object_obj_cipher_machine").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_numeric_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_numeric_input").performScrollTo().performTextReplacement("49")
    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_continue_button").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_continue_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("iso_object_obj_exit_gate").performScrollTo().performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_option_opt_6a").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_option_opt_6a").performScrollTo().performClick()
    composeRule.onNodeWithTag("escape_submit_button").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000) {
      composeRule.onAllNodesWithTag("escape_continue_button").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_continue_button").performClick()
    composeRule.waitForIdle()

    // Verify Victory summary card is displayed
    composeRule.onNodeWithTag("escape_room_play_list").performScrollToNode(hasTestTag("escape_victory_card"))
    composeRule.onNodeWithTag("escape_victory_card").assertIsDisplayed()

    // Simulate closing/reopening Activity and verify Navigation + DataStore state restores seamlessly
    composeRule.activityRule.scenario.recreate()
    composeRule.waitUntil(timeoutMillis = 20_000) {
      composeRule.onAllNodesWithTag("escape_room_play_list").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_room_play_list").performScrollToNode(hasTestTag("escape_victory_card"))
    composeRule.onNodeWithTag("escape_victory_card").assertIsDisplayed()

    composeRule.onNodeWithTag("escape_room_play_list").performScrollToNode(hasTestTag("escape_back_button"))
    composeRule.onNodeWithTag("escape_back_button").performClick()
    composeRule.waitUntil(timeoutMillis = 10_000) {
      composeRule.onAllNodesWithTag("escape_rooms_hub_list").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("escape_rooms_hub_list").performScrollToNode(hasTestTag("escape_room_card_room_ch1"))
    composeRule.onNodeWithText("تکمیل‌شده").assertIsDisplayed()

    runTest {
      val prefs = UserPreferencesDataStore(ApplicationProvider.getApplicationContext())
      val saved = prefs.escapeRoomProgressById.first()["room_ch1"]
      assertNotNull(saved)
      assertTrue(saved!!.isCompleted)
      assertEquals(6, saved.solvedPuzzleIds.size)
      assertEquals(1, saved.wrongAnswersCount)
      assertEquals(1, saved.hintsUsedCount)
      assertTrue(saved.finalScore > 0)
      prefs.resetAppearanceDefaults()
      prefs.clearEscapeRoomProgress("room_ch1")
    }
  }
}
