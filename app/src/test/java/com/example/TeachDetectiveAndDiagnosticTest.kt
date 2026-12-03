package com.example

import com.example.domain.engine.CaseRoomEngine
import com.example.domain.engine.CrimeSceneEvaluator
import com.example.domain.engine.GamificationEngine
import com.example.domain.engine.MisconceptionDiagnosticEngine
import com.example.domain.engine.PrerequisiteGraphEngine
import com.example.domain.engine.TeachDetectiveEngine
import com.example.domain.model.AttemptRecord
import com.example.domain.model.CaseRoomStatus
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ConfidenceOutcomeCell
import com.example.domain.model.CrimeSceneCase
import com.example.domain.model.CrimeSceneDifficulty
import com.example.domain.model.DetectiveMood
import com.example.domain.model.MisconceptionItem
import com.example.domain.model.PrerequisiteEdge
import com.example.domain.model.PrerequisiteGraph
import com.example.domain.model.PrerequisiteNode
import com.example.domain.model.ReasoningBlankStep
import com.example.domain.model.SolutionBuildStep
import com.example.domain.model.SolutionLine
import com.example.domain.model.SolutionStepOption
import com.example.domain.model.TeachDetectiveCase
import com.example.domain.model.TeachEvaluationRule
import com.example.domain.model.TeacherReviewStatus
import com.example.domain.model.WhyWrongOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TeachDetectiveAndDiagnosticTest {

  private val teachEngine = TeachDetectiveEngine()
  private val diagnosticEngine = MisconceptionDiagnosticEngine()
  private val crimeEvaluator = CrimeSceneEvaluator()
  private val caseRoomEngine = CaseRoomEngine()
  private val prereqEngine = PrerequisiteGraphEngine()
  private val gamification = GamificationEngine()

  @Test
  fun `teach detective rejects trivial zero counterexample and gives followUpPrompt`() {
    val teachCase = sampleBinomialTeachCase()
    val res =
      teachEngine.evaluate(
        teachCase = teachCase,
        firstValue = 0,
        secondValue = 2,
        selectedReasoningAnswers = mapOf(0 to "جمله 2ab جا افتاده است"),
      )

    assertFalse(res.isCounterExampleValid)
    assertFalse(res.isConvinced)
    assertNotNull(res.detectiveFollowUpPrompt)
    assertEquals(DetectiveMood.THINKING, res.detectiveMood)
  }

  @Test
  fun `teach detective requires valid counterexample AND correct structured reasoning`() {
    val teachCase = sampleBinomialTeachCase()

    // مثال نقض درست ولی استدلال نادرست
    val partial =
      teachEngine.evaluate(
        teachCase = teachCase,
        firstValue = 1,
        secondValue = 2,
        selectedReasoningAnswers = mapOf(0 to "گزینه نادرست"),
      )
    assertTrue(partial.isCounterExampleValid)
    assertFalse(partial.isReasoningComplete)
    assertFalse(partial.isConvinced)
    assertEquals(DetectiveMood.SURPRISED, partial.detectiveMood)

    // مثال نقض درست + استدلال درست -> قانع شدن قطعی کارآگاه
    val convinced =
      teachEngine.evaluate(
        teachCase = teachCase,
        firstValue = 1,
        secondValue = 2,
        selectedReasoningAnswers = mapOf(0 to "جمله 2ab جا افتاده است"),
      )
    assertTrue(convinced.isCounterExampleValid)
    assertTrue(convinced.isReasoningComplete)
    assertTrue(convinced.isConvinced)
    assertEquals(DetectiveMood.CONVINCED, convinced.detectiveMood)
  }

  @Test
  fun `misconception diagnostic engine requires multiple evidences and filters drafts`() {
    val catalog =
      listOf(
        MisconceptionItem(
          id = "mis_approved",
          subjectId = "math_9",
          chapterId = "math9_ch5",
          title = "حذف جمله ۲ab",
          description = "desc",
          exampleWrong = "w",
          exampleRight = "r",
          possibleRootCause = "rc",
          reviewStatus = TeacherReviewStatus.TEACHER_APPROVED,
        ),
        MisconceptionItem(
          id = "mis_draft",
          subjectId = "math_9",
          chapterId = "math9_ch5",
          title = "مورد پیش‌نویس",
          description = "desc",
          exampleWrong = "w",
          exampleRight = "r",
          possibleRootCause = "rc",
          reviewStatus = TeacherReviewStatus.DRAFT,
        ),
      )

    val oneWrong =
      listOf(
        wrongAttempt("mis_approved", ConfidenceOutcomeCell.HESITANT_WRONG),
        wrongAttempt("mis_draft", ConfidenceOutcomeCell.CERTAIN_WRONG),
      )

    val studentSignals = diagnosticEngine.analyzeProbabilities(oneWrong, catalog, includeDraftsInDisplay = false)
    assertEquals(1, studentSignals.size)
    assertFalse(studentSignals.first().isDefinitive)
    assertTrue(studentSignals.first().statusLabel.contains("نیاز به بررسی بیشتر"))

    val devSignals = diagnosticEngine.analyzeProbabilities(oneWrong, catalog, includeDraftsInDisplay = true)
    assertEquals(2, devSignals.size)

    val twoWrong = oneWrong + wrongAttempt("mis_approved", ConfidenceOutcomeCell.CERTAIN_WRONG)
    val definitiveSignals = diagnosticEngine.analyzeProbabilities(twoWrong, catalog, includeDraftsInDisplay = false)
    assertTrue(definitiveSignals.first().isDefinitive)
  }

  @Test
  fun `crime evaluator and case room engine handle double error and 5-state transitions`() {
    val doubleCase =
      CrimeSceneCase(
        id = "c_double",
        chapterId = "math9_ch6",
        topicId = "math9_ch6_t2",
        title = "دو خطای هم‌زمان",
        studentPersona = "حل آزمایشی",
        difficultyTier = CrimeSceneDifficulty.DOUBLE_ERROR,
        problemStatement = "test",
        suspectLines =
          listOf(
            SolutionLine(1, "step 1", false),
            SolutionLine(2, "step 2", true),
            SolutionLine(3, "step 3", true),
          ),
        primaryMisconceptionId = "mis_1",
        secondaryMisconceptionId = "mis_2",
        distractorMisconceptionIds = listOf("mis_3"),
        whyWrongOptions = listOf(WhyWrongOption("w1", "ok", true), WhyWrongOption("w2", "bad", false)),
        solutionBuilderSteps =
          listOf(
            SolutionBuildStep(
              "g1",
              listOf(SolutionStepOption("s1", "ok", true), SolutionStepOption("s2", "bad", false)),
            )
          ),
        detectiveClosingNote = "note",
      )

    // انتخاب فقط یک خط در پرونده دوخطایی باید نادرست ارزیابی شود
    val missedOne =
      crimeEvaluator.evaluate(
        crimeCase = doubleCase,
        selectedLineNumbers = setOf(2),
        selectedMisconceptionId = "mis_1",
        selectedWhyOptionId = "w1",
        selectedSolutionStepOptions = mapOf(0 to "s1"),
        confidence = ConfidenceLevel.CERTAIN,
        priorWrongCountOnTopic = 0,
      )
    assertFalse(missedOne.isLineCorrect)
    assertFalse(missedOne.isOverallCorrect)
    assertEquals(ConfidenceOutcomeCell.CERTAIN_WRONG, missedOne.outcomeCell)

    val r1 = caseRoomEngine.updateCaseOnAttempt(null, doubleCase, missedOne, "e1", 1000L)
    assertEquals(CaseRoomStatus.NEW, r1.status)
    val r2 = caseRoomEngine.updateCaseOnAttempt(r1, doubleCase, missedOne, "e2", 2000L)
    assertEquals(CaseRoomStatus.NEEDS_PRACTICE, r2.status)

    // حل صحیح کامل پرونده نیازمند تمرین -> در انتظار ارزیابی مجدد -> حل‌شده
    val solvedEval =
      crimeEvaluator.evaluate(
        crimeCase = doubleCase,
        selectedLineNumbers = setOf(2, 3),
        selectedMisconceptionId = "mis_2",
        selectedWhyOptionId = "w1",
        selectedSolutionStepOptions = mapOf(0 to "s1"),
        confidence = ConfidenceLevel.CERTAIN,
        priorWrongCountOnTopic = 2,
      )
    assertTrue(solvedEval.isOverallCorrect)
    val r3 = caseRoomEngine.updateCaseOnAttempt(r2, doubleCase, solvedEval, "ok1", 3000L)
    assertEquals(CaseRoomStatus.AWAITING_REEVALUATION, r3.status)
    val r4 = caseRoomEngine.updateCaseOnAttempt(r3, doubleCase, solvedEval, "ok2", 4000L)
    assertEquals(CaseRoomStatus.SOLVED, r4.status)

    // صفر XP برای پاسخ نادرست یا حدسی
    assertEquals(0, gamification.xpForCrimeScene(CrimeSceneDifficulty.DOUBLE_ERROR, false, ConfidenceOutcomeCell.CERTAIN_WRONG))
    assertEquals(0, gamification.xpForCrimeScene(CrimeSceneDifficulty.DOUBLE_ERROR, true, ConfidenceOutcomeCell.GUESSING_CORRECT))
    assertTrue(gamification.xpForCrimeScene(CrimeSceneDifficulty.DOUBLE_ERROR, true, ConfidenceOutcomeCell.CERTAIN_CORRECT) > 40)
  }

  @Test
  fun `prerequisite graph finds grade 7 and 8 quick reminders`() {
    val graph =
      PrerequisiteGraph(
        nodes =
          listOf(
            PrerequisiteNode("g7_signs", "علامت اعداد", 7, isQuickReminderOnly = true, shortReminderText = "قرینه"),
            PrerequisiteNode("math9_ch5_t1", "اتحادها", 9, isQuickReminderOnly = false),
          ),
        edges = listOf(PrerequisiteEdge("g7_signs", "math9_ch5_t1")),
      )
    val chain = prereqEngine.findRootChain("math9_ch5_t1", graph)
    assertEquals(1, chain.size)
    assertTrue(chain.first().isQuickReminderOnly)
    assertEquals(7, chain.first().grade)
  }

  private fun sampleBinomialTeachCase() =
    TeachDetectiveCase(
      id = "teach_1",
      chapterId = "math9_ch5",
      topicId = "math9_ch5_t1",
      title = "اتحاد مربع مجموع",
      relatedMisconceptionId = "mis_alg_binomial_middle",
      detectiveWrongBelief = "(a+b)^2 = a^2 + b^2",
      evaluationRule = TeachEvaluationRule.BINOMIAL_SUM_COUNTEREXAMPLE,
      firstVarLabel = "a",
      secondVarLabel = "b",
      candidateFirstValues = listOf(0, 1, 2),
      candidateSecondValues = listOf(0, 2, 3),
      reasoningBlanks =
        listOf(
          ReasoningBlankStep(
            prompt = "چرا؟",
            options = listOf("جمله 2ab جا افتاده است", "گزینه نادرست"),
            correctOption = "جمله 2ab جا افتاده است",
          )
        ),
      convincedMessage = "قانع شدم",
    )

  private fun wrongAttempt(misId: String, cell: ConfidenceOutcomeCell) =
    AttemptRecord(
      caseId = "c",
      topicId = "math9_ch5_t1",
      chapterId = "math9_ch5",
      subjectId = "math_9",
      selectedLineNumbers = listOf(2),
      selectedMisconceptionId = misId,
      selectedWhyOptionId = "w1",
      isLineCorrect = false,
      isMisconceptionCorrect = false,
      isWhyCorrect = false,
      isSolutionBuildCorrect = false,
      isOverallCorrect = false,
      confidence = ConfidenceLevel.CERTAIN,
      outcomeCell = cell,
      timeSpentMs = 4000L,
      sessionKey = "2026-12-01",
      timestamp = 1000L,
    )
}
