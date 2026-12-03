package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.example.data.content.EscapeRoomCatalog
import com.example.domain.engine.EscapeRoomEngine
import com.example.domain.engine.TeachDetectiveEngine
import com.example.domain.model.AlgebraAreaSpec
import com.example.domain.model.AppColorTheme
import com.example.domain.model.EscapeBlankSlot
import com.example.domain.model.EscapeObjectKind
import com.example.domain.model.EscapePuzzleOption
import com.example.domain.model.EscapeRoomProgress
import com.example.domain.model.FontScaleLevel
import com.example.domain.model.MathDiagramType
import com.example.domain.model.MathVisualDiagram
import com.example.domain.model.ReasoningBlankStep
import com.example.domain.model.TeachDetectiveCase
import com.example.domain.model.TeachEvaluationRule
import com.example.domain.model.ThemePreference
import com.example.ui.components.EscapeMathDiagramCard
import com.example.ui.components.MultiBlankPuzzleInput
import com.example.ui.theme.KaragahYadgiriTheme
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PreFestivalComprehensiveAuditTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `true BFS playthrough from zone 1 proves zero deadlocks and detective separation across all 8 escape rooms`() {
    val engine = EscapeRoomEngine()
    var totalPuzzles = 0
    var totalClues = 0

    EscapeRoomCatalog.allRooms.forEach { room ->
      // Verify no object overlaps the detective sprite at (0.16, 0.80)
      room.objects.forEach { obj ->
        val distFromDetective = hypot((obj.isoX - 0.16f).toDouble(), (obj.isoY - 0.80f).toDouble())
        assertTrue(
          "${room.id}:${obj.id} overlaps detective corner ($distFromDetective)",
          distFromDetective >= 0.24,
        )
      }

      var progress = engine.initialProgress(room, nowMs = 1_000L)
      val unlockedZones = mutableSetOf(progress.currentZoneId)
      var progressed = true

      while (progressed) {
        progressed = false

        // 1. Discover any unlocked zone doors inside currently unlocked zones
        room.objects
          .filter { it.zoneId in unlockedZones && engine.isObjectUnlocked(it, progress) }
          .forEach { obj ->
            if (obj.kind == EscapeObjectKind.ZONE_DOOR && obj.targetZoneId != null) {
              val tz = obj.targetZoneId
              if (tz !in unlockedZones && room.zoneById(tz)?.let { engine.isZoneUnlocked(it, progress) } == true) {
                progress = engine.moveToZone(room, progress, tz)
                unlockedZones += tz
                progressed = true
              }
            }
          }

        // 2. Inspect clue-only unlocked objects
        room.objects
          .filter { it.zoneId in unlockedZones && it.puzzleId == null && it.id !in progress.inspectedObjectIds && engine.isObjectUnlocked(it, progress) }
          .forEach { obj ->
            val (nextP, _) = engine.inspectObject(room, progress, obj)
            progress = nextP
            progressed = true
          }

        // 3. Solve unlocked puzzles in accessible zones
        room.objects
          .filter { it.zoneId in unlockedZones && it.puzzleId != null && it.puzzleId !in progress.solvedPuzzleIds && engine.isObjectUnlocked(it, progress) }
          .forEach { obj ->
            val puzzle = room.puzzleById(obj.puzzleId!!)!!
            val (inspectedP, _) = engine.inspectObject(room, progress, obj)
            val outcome =
              when (puzzle.inputType) {
                com.example.domain.model.EscapePuzzleInputType.SINGLE_CHOICE,
                com.example.domain.model.EscapePuzzleInputType.MULTI_SELECT ->
                  engine.evaluatePuzzleSubmission(room, inspectedP, puzzle, selectedOptionIds = puzzle.correctOptionIds)
                com.example.domain.model.EscapePuzzleInputType.NUMERIC_INPUT ->
                  engine.evaluatePuzzleSubmission(room, inspectedP, puzzle, numericInputText = puzzle.expectedNumericAnswer.toString())
                com.example.domain.model.EscapePuzzleInputType.ORDERING ->
                  engine.evaluatePuzzleSubmission(room, inspectedP, puzzle, selectedOrderedIds = puzzle.orderingTargetIds)
                com.example.domain.model.EscapePuzzleInputType.MULTI_BLANK ->
                  engine.evaluatePuzzleSubmission(
                    room,
                    inspectedP,
                    puzzle,
                    selectedBlankAnswers = puzzle.blankSlots.associate { it.id to it.correctChoiceId },
                  )
              }
            assertTrue("Expected ${room.id}:${puzzle.id} to solve cleanly", outcome.isCorrect)
            progress = outcome.updatedProgress
            obj.unlocksZoneId?.let { uz ->
              if (room.zoneById(uz)?.let { engine.isZoneUnlocked(it, progress) } == true) {
                unlockedZones += uz
              }
            }
            progressed = true
          }
      }

      assertEquals("${room.id} must unlock all 3 zones via BFS", 3, unlockedZones.size)
      assertEquals("${room.id} must solve all puzzles via BFS", room.puzzles.size, progress.solvedPuzzleIds.size)
      assertEquals("${room.id} must collect all clues via BFS", room.clues.size, progress.collectedClueIds.size)
      assertTrue("${room.id} must complete via BFS", progress.isCompleted)
      totalPuzzles += progress.solvedPuzzleIds.size
      totalClues += progress.collectedClueIds.size
    }

    assertEquals(62, totalPuzzles)
    assertEquals(48, totalClues)
  }

  @Test
  fun `ch3 convex quadrilateral 70_170 and ch2 mediant uniqueness hold by exact computation`() {
    // Ch3: AB=BC=CD=1, angle B=70 deg, angle C=170 deg -> verify angle BAD == 85 deg via vectors
    val b = 0.0 to 0.0
    val c = 1.0 to 0.0
    val rad70 = Math.toRadians(70.0)
    val a = cos(rad70) to sin(rad70)
    // Interior angle at C is 170 deg from CB (-1,0) clockwise/counter-clockwise into upper half-plane:
    // Direction from C to B is 180 deg; turning -170 deg goes to +10 deg! Wait: vector CB=(-1,0), A has y>0,
    // so clockwise from CB (-1,0) by 170 deg gives direction (cos(10 deg), sin(10 deg)).
    val rad10 = Math.toRadians(10.0)
    val d = (c.first + cos(rad10)) to (c.second + sin(rad10))
    val ab = (b.first - a.first) to (b.second - a.second)
    val ad = (d.first - a.first) to (d.second - a.second)
    val dot = ab.first * ad.first + ab.second * ad.second
    val mag = hypot(ab.first, ab.second) * hypot(ad.first, ad.second)
    val badDeg = Math.toDegrees(kotlin.math.acos(dot / mag))
    assertEquals(85.0, badDeg, 1e-6)

    // Ch2: 7/10 < c/d < 5/7 with d < 20 has unique solution 12/17
    val solutions = mutableListOf<Pair<Int, Int>>()
    for (denom in 1..19) {
      for (num in 1 until denom) {
        if (7 * denom < 10 * num && 7 * num < 5 * denom) {
          solutions += num to denom
        }
      }
    }
    assertEquals(listOf(12 to 17), solutions)
  }

  @Test
  fun `escape engine guards empty selections, normalizes Persian commas, scaffolds repeated errors, and decodes legacy json`() {
    val engine = EscapeRoomEngine()
    val ch1 = EscapeRoomCatalog.chapter1SetsRoom
    var p = engine.initialProgress(ch1, nowMs = 1_000L)

    // 1. Empty SINGLE_CHOICE and empty MULTI_SELECT must NOT penalize
    val p6Single = ch1.puzzleById("p6_restricted_sample_space")!!
    val emptySingleOutcome = engine.evaluatePuzzleSubmission(ch1, p, p6Single, selectedOptionIds = emptySet())
    assertFalse(emptySingleOutcome.isCorrect)
    assertEquals(0, emptySingleOutcome.updatedProgress.wrongAnswersCount)

    val p1Multi = ch1.puzzleById("p1_nested_membership")!!
    val emptyMultiOutcome = engine.evaluatePuzzleSubmission(ch1, p, p1Multi, selectedOptionIds = emptySet())
    assertFalse(emptyMultiOutcome.isCorrect)
    assertEquals(0, emptyMultiOutcome.updatedProgress.wrongAnswersCount)

    // 2. Digit normalization (Persian + comma + ZWNJ + Unicode minus) & decimal rejection without penalty
    assertEquals("-1234", EscapeRoomEngine.normalizeDigitsToAscii("−۱٬۲۳۴\u200C "))
    val p2Numeric = ch1.puzzleById("p2_partition_complement")!!
    val decimalReject = engine.evaluatePuzzleSubmission(ch1, p, p2Numeric, numericInputText = "۱۰.۵")
    assertFalse(decimalReject.isCorrect)
    assertEquals(0, decimalReject.updatedProgress.wrongAnswersCount)

    // 3. Adaptive progressive scaffolding after 2 and 3 wrong attempts (no extra hint penalty)
    val wrong1 = engine.evaluatePuzzleSubmission(ch1, p, p2Numeric, numericInputText = "15")
    assertEquals(1, wrong1.updatedProgress.wrongAttemptsByPuzzle[p2Numeric.id])
    assertFalse(wrong1.feedbackMessage.contains("پیشنهاد کارآگاه پس از ۲ تلاش"))
    p = wrong1.updatedProgress

    val wrong2 = engine.evaluatePuzzleSubmission(ch1, p, p2Numeric, numericInputText = "14")
    assertEquals(2, wrong2.updatedProgress.wrongAttemptsByPuzzle[p2Numeric.id])
    assertTrue(wrong2.feedbackMessage.contains("پیشنهاد کارآگاه پس از ۲ تلاش"))
    assertEquals(0, wrong2.updatedProgress.hintsUsedCount)
    p = wrong2.updatedProgress

    val wrong3 = engine.evaluatePuzzleSubmission(ch1, p, p2Numeric, numericInputText = "12")
    assertEquals(3, wrong3.updatedProgress.wrongAttemptsByPuzzle[p2Numeric.id])
    assertTrue(wrong3.feedbackMessage.contains("سرنخ کمکی خودکار"))
    assertEquals(0, wrong3.updatedProgress.hintsUsedCount)

    // 4. Legacy DataStore JSON without wrongAttemptsByPuzzle decodes cleanly
    val json = Json { ignoreUnknownKeys = true }
    val legacyJson =
      """{"roomId":"room_ch1","currentZoneId":"zone_hall","solvedPuzzleIds":["p1_nested_membership"],"finalScore":150,"bestScore":150}"""
    val decoded = json.decodeFromString<EscapeRoomProgress>(legacyJson)
    assertTrue(decoded.wrongAttemptsByPuzzle.isEmpty())
    assertEquals(150, decoded.bestScore)
  }

  @Test
  fun `teach detective engine handles large inputs without 32-bit integer overflow`() {
    val teachEngine = TeachDetectiveEngine()
    val caseBig =
      TeachDetectiveCase(
        id = "teach_overflow",
        chapterId = "math9_ch5",
        topicId = "math9_ch5_t1",
        title = "تست سرریز اعداد بزرگ",
        relatedMisconceptionId = "mis_alg_binomial_middle",
        detectiveWrongBelief = "(a+b)² = a² + b²",
        evaluationRule = TeachEvaluationRule.BINOMIAL_SUM_COUNTEREXAMPLE,
        firstVarLabel = "a",
        secondVarLabel = "b",
        candidateFirstValues = listOf(100000),
        candidateSecondValues = listOf(100000),
        reasoningBlanks =
          listOf(ReasoningBlankStep("چرا؟", listOf("دلیل درست", "غلط"), "دلیل درست")),
        convincedMessage = "عالی",
      )
    val res = teachEngine.evaluate(caseBig, 100_000, 100_000, mapOf(0 to "دلیل درست"))
    assertTrue(res.isConvinced)
    assertTrue(res.lhsDisplay.contains("40000000000"))

    val sphereCase = caseBig.copy(evaluationRule = TeachEvaluationRule.SPHERE_VOLUME_SCALE_WITH_RADIUS)
    val sphereRes = teachEngine.evaluate(sphereCase, 5_000, 2_000, mapOf(0 to "دلیل درست"))
    assertTrue(sphereRes.isConvinced)
    assertTrue(sphereRes.lhsDisplay.contains("8000000000"))
  }

  @Test
  fun `algebra area grid and multi-blank touch targets render cleanly under dark very-large theme`() {
    val diagram =
      MathVisualDiagram(
        id = "diag_area_test",
        type = MathDiagramType.ALGEBRA_AREA_MODEL,
        title = "مدل مساحتی مربع مجموع",
        algebraAreaSpec =
          AlgebraAreaSpec(
            expressionTitle = "(x² + 2)² = x⁴ + 4x² + 4",
            rowParts = listOf("x²", "2"),
            colParts = listOf("x²", "2"),
            cellProducts = listOf("x⁴", "2x²", "2x²", "4"),
            summaryFormula = "مجموع چهار ناحیه = x⁴ + 4x² + 4",
          ),
      )

    val slot =
      EscapeBlankSlot(
        id = "slot_1",
        prompt = "انتخاب جمله میانی",
        choices = listOf(EscapePuzzleOption("c1", "2x²"), EscapePuzzleOption("c2", "4")),
        correctChoiceId = "c1",
      )

    composeRule.setContent {
      KaragahYadgiriTheme(
        themePreference = ThemePreference.DARK,
        colorTheme = AppColorTheme.WARM_ORANGE,
        fontScaleLevel = FontScaleLevel.VERY_LARGE,
      ) {
        Column {
          EscapeMathDiagramCard(diagram = diagram)
          MultiBlankPuzzleInput(
            slots = listOf(slot),
            selectedBySlot = emptyMap(),
            onSelectChoice = { _, _ -> },
          )
        }
      }
    }

    composeRule.onNodeWithTag("escape_algebra_area_grid").assertIsDisplayed()
    composeRule.onNodeWithText("x⁴").assertIsDisplayed()
    composeRule.onNodeWithTag("escape_blank_slot_1_c1").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
  }
}
