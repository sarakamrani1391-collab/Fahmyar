package com.example

import com.example.data.content.ChapterCasesPack
import com.example.data.content.LoadedCurriculum
import com.example.domain.engine.TeachDetectiveEngine
import com.example.domain.model.AlgebraAreaSpec
import com.example.domain.model.Chapter
import com.example.domain.model.CoordinateGraphSpec
import com.example.domain.model.CoordinateLineSpec
import com.example.domain.model.CoordinatePointSpec
import com.example.domain.model.DetectiveMood
import com.example.domain.model.GeometryTriangleSpec
import com.example.domain.model.GeometryTrianglesSpec
import com.example.domain.model.Grade9MathSyllabus
import com.example.domain.model.LessonSection
import com.example.domain.model.MathDiagramType
import com.example.domain.model.MathVisualDiagram
import com.example.domain.model.NumberLineInterval
import com.example.domain.model.NumberLinePoint
import com.example.domain.model.NumberLineSpec
import com.example.domain.model.PracticeDifficulty
import com.example.domain.model.PracticeKind
import com.example.domain.model.PracticeOption
import com.example.domain.model.PracticeQuestion
import com.example.domain.model.PrerequisiteGraph
import com.example.domain.model.QuestionInputMode
import com.example.domain.model.ReasoningBlankStep
import com.example.domain.model.Solid3dFigureSpec
import com.example.domain.model.Solid3dKind
import com.example.domain.model.SolutionStepExplanation
import com.example.domain.model.SubjectMeta
import com.example.domain.model.TeachDetectiveCase
import com.example.domain.model.TeachEvaluationRule
import com.example.domain.model.Topic
import com.example.domain.model.VennDiagramSpec
import com.example.domain.model.VennHighlightRegion
import com.example.domain.model.WorkedExample
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhaseOneModelsAndTeachRulesTest {

  private val teachEngine = TeachDetectiveEngine()
  private val json = Json {
    ignoreUnknownKeys = true
    isLenient = false
    encodeDefaults = true
  }

  @Test
  fun `syllabus defines all 8 official chapters and engine supports 23 teach rules`() {
    val slots = Grade9MathSyllabus.officialEightChapters
    assertEquals(8, slots.size)
    assertEquals((1..8).toList(), slots.map { it.officialNumber })
    assertEquals(
      listOf(
        "math9_ch1",
        "math9_ch2",
        "math9_ch3",
        "math9_ch4",
        "math9_ch5",
        "math9_ch6",
        "math9_ch7",
        "math9_ch8",
      ),
      slots.map { it.chapterId },
    )
    assertEquals(23, TeachEvaluationRule.entries.size)
  }

  @Test
  fun `all 11 new teach evaluation rules reject trivial inputs and accept valid counterexamples`() {
    data class RuleVector(
      val rule: TeachEvaluationRule,
      val invalidA: Int,
      val invalidB: Int,
      val validA: Int,
      val validB: Int,
    )

    val vectors =
      listOf(
        // فصل ۵
        RuleVector(TeachEvaluationRule.COMMON_TERM_BINOMIAL_PRODUCT, invalidA = 3, invalidB = -3, validA = 2, validB = 3),
        // فصل ۱
        RuleVector(TeachEvaluationRule.SET_UNION_CARDINALITY_OVERCOUNT, invalidA = 0, invalidB = 3, validA = 2, validB = 3),
        RuleVector(TeachEvaluationRule.SET_DIFFERENCE_NOT_COMMUTATIVE, invalidA = 3, invalidB = 3, validA = 4, validB = 2),
        // فصل ۲
        RuleVector(TeachEvaluationRule.ABS_VALUE_SUM_NOT_SUM_ABS, invalidA = 3, invalidB = 5, validA = -3, validB = 5),
        RuleVector(TeachEvaluationRule.SQRT_OF_SQUARE_ABS, invalidA = 4, invalidB = 0, validA = -4, validB = 0),
        // فصل ۳
        RuleVector(TeachEvaluationRule.TRIANGLE_AAA_NOT_CONGRUENT, invalidA = 1, invalidB = 2, validA = 2, validB = 1),
        RuleVector(TeachEvaluationRule.TRIANGLE_INEQUALITY_CONDITION, invalidA = 6, invalidB = 7, validA = 3, validB = 5),
        // فصل ۷
        RuleVector(TeachEvaluationRule.RATIONAL_EXPR_CANCEL_ADDEND, invalidA = 1, invalidB = 4, validA = 2, validB = 3),
        RuleVector(TeachEvaluationRule.RATIONAL_UNDEFINED_ZERO_DENOMINATOR, invalidA = 5, invalidB = 3, validA = 3, validB = 3),
        // فصل ۸
        RuleVector(TeachEvaluationRule.SPHERE_VOLUME_SCALE_WITH_RADIUS, invalidA = 2, invalidB = 1, validA = 2, validB = 3),
        RuleVector(TeachEvaluationRule.PYRAMID_VS_PRISM_ONE_THIRD, invalidA = 0, invalidB = 5, validA = 6, validB = 4),
      )

    vectors.forEach { v ->
      val testCase = sampleCaseForRule(v.rule)

      // ۱) مثال نقض نامعتبر یا خنثی باید رد شود و پرسش پیگیری بدهد
      val rejected =
        teachEngine.evaluate(
          teachCase = testCase,
          firstValue = v.invalidA,
          secondValue = v.invalidB,
          selectedReasoningAnswers = mapOf(0 to "دلیل درست"),
        )
      assertFalse("${v.rule} should reject (${v.invalidA}, ${v.invalidB})", rejected.isCounterExampleValid)
      assertFalse(rejected.isConvinced)
      assertNotNull(rejected.detectiveFollowUpPrompt)
      assertEquals(DetectiveMood.THINKING, rejected.detectiveMood)

      // ۲) مثال نقض درست ولی استدلال غلط نباید قانع کند
      val wrongReasoning =
        teachEngine.evaluate(
          teachCase = testCase,
          firstValue = v.validA,
          secondValue = v.validB,
          selectedReasoningAnswers = mapOf(0 to "دلیل غلط"),
        )
      assertTrue("${v.rule} should accept counterexample (${v.validA}, ${v.validB})", wrongReasoning.isCounterExampleValid)
      assertFalse(wrongReasoning.isReasoningComplete)
      assertFalse(wrongReasoning.isConvinced)
      assertEquals(DetectiveMood.SURPRISED, wrongReasoning.detectiveMood)

      // ۳) مثال نقض درست + استدلال درست -> قانع شدن قطعی
      val convinced =
        teachEngine.evaluate(
          teachCase = testCase,
          firstValue = v.validA,
          secondValue = v.validB,
          selectedReasoningAnswers = mapOf(0 to "دلیل درست"),
        )
      assertTrue(convinced.isCounterExampleValid)
      assertTrue(convinced.isReasoningComplete)
      assertTrue(convinced.isConvinced)
      assertNull(convinced.detectiveFollowUpPrompt)
      assertEquals(DetectiveMood.CONVINCED, convinced.detectiveMood)
    }
  }

  @Test
  fun `math visual diagrams serialize and deserialize cleanly for all 6 diagram types`() {
    val diagrams =
      listOf(
        MathVisualDiagram(
          id = "diag_venn",
          type = MathDiagramType.VENN_DIAGRAM,
          title = "نمودار ون اشتراک دو مجموعه",
          caption = "نمایش اشتراک و تفاضل A و B",
          vennSpec =
            VennDiagramSpec(
              universalSetLabel = "U",
              firstSetLabel = "A",
              secondSetLabel = "B",
              onlyFirstItems = listOf("۱", "۲"),
              intersectionItems = listOf("۳"),
              onlySecondItems = listOf("۴", "۵"),
              outsideItems = listOf("۶"),
              highlightedRegion = VennHighlightRegion.INTERSECTION,
            ),
        ),
        MathVisualDiagram(
          id = "diag_line",
          type = MathDiagramType.NUMBER_LINE,
          title = "نمایش بازه و عدد گنگ روی محور",
          numberLineSpec =
            NumberLineSpec(
              minValue = -4,
              maxValue = 4,
              points = listOf(NumberLinePoint(1.414, "√2", isIrrational = true)),
              intervals = listOf(NumberLineInterval(-2.0, 3.0, startInclusive = true, endInclusive = false, label = "[-2, 3)")),
            ),
        ),
        MathVisualDiagram(
          id = "diag_geom",
          type = MathDiagramType.GEOMETRIC_TRIANGLES,
          title = "دو مثلث متشابه",
          geometrySpec =
            GeometryTrianglesSpec(
              firstTriangle = GeometryTriangleSpec("ABC", sideLabels = listOf("3", "4", "5"), angleLabels = listOf("90°")),
              secondTriangle = GeometryTriangleSpec("DEF", sideLabels = listOf("6", "8", "10"), angleLabels = listOf("90°")),
              relationLabel = "ABC ~ DEF",
              highlightRule = "AAA",
            ),
        ),
        MathVisualDiagram(
          id = "diag_coord",
          type = MathDiagramType.COORDINATE_LINE_GRAPH,
          title = "تقاطع دو خط",
          coordinateSpec =
            CoordinateGraphSpec(
              lines =
                listOf(
                  CoordinateLineSpec("y = 2x - 1", slope = 2.0, yIntercept = -1.0),
                  CoordinateLineSpec("x = 3", verticalX = 3.0, colorRole = "SECONDARY"),
                ),
              points = listOf(CoordinatePointSpec(3.0, 5.0, "P(3, 5)")),
            ),
        ),
        MathVisualDiagram(
          id = "diag_3d",
          type = MathDiagramType.SOLID_3D_FIGURE,
          title = "مخروط و استوانه هم‌ارتفاع",
          solid3dSpec =
            Solid3dFigureSpec(
              kind = Solid3dKind.CONE,
              radiusLabel = "r = 3",
              heightLabel = "h = 8",
              baseDescription = "قاعده دایره‌ای",
              formulaHint = "V = 1/3 πr²h",
            ),
        ),
        MathVisualDiagram(
          id = "diag_area",
          type = MathDiagramType.ALGEBRA_AREA_MODEL,
          title = "مدل مساحتی مربع مجموع",
          algebraAreaSpec =
            AlgebraAreaSpec(
              expressionTitle = "(a + b)²",
              rowParts = listOf("a", "b"),
              colParts = listOf("a", "b"),
              cellProducts = listOf("a²", "ab", "ab", "b²"),
              summaryFormula = "a² + 2ab + b²",
            ),
        ),
      )

    val encoded = json.encodeToString(diagrams)
    val decoded = json.decodeFromString<List<MathVisualDiagram>>(encoded)

    assertEquals(MathDiagramType.entries.size, decoded.size)
    assertEquals(diagrams, decoded)
  }

  @Test
  fun `chapter pack supports legacy json without new keys AND new practice exam models`() {
    // ۱) JSON قدیمی بدون کلیدهای تمرین، آزمون و نمودار باید بدون خطا لود شود
    val legacyJson =
      """
      {
        "schemaVersion": 1,
        "chapter": {
          "id": "math9_ch4",
          "subjectId": "math_9",
          "officialNumber": 4,
          "title": "فصل ۴: توان و ریشه",
          "description": "توضیح نمونه",
          "targetCaseCount": 15,
          "topics": [
            {
              "id": "math9_ch4_t1",
              "chapterId": "math9_ch4",
              "title": "توان عدد صحیح",
              "summary": "خلاصه",
              "objectives": ["هدف ۱"],
              "lessonSections": [
                { "heading": "بخش ۱", "body": "متن" }
              ],
              "keyPoints": ["نکته ۱"],
              "workedExamples": [
                {
                  "id": "ex1",
                  "title": "مثال ۱",
                  "problem": "2^3 * 2^2",
                  "steps": ["گام ۱"],
                  "finalAnswer": "32",
                  "commonTrap": "دام"
                }
              ]
            }
          ]
        },
        "crimeSceneCases": [],
        "teachDetectiveCases": []
      }
      """.trimIndent()

    val legacyPack = json.decodeFromString<ChapterCasesPack>(legacyJson)
    assertTrue(legacyPack.practiceExercises.isEmpty())
    assertTrue(legacyPack.chapterExamQuestions.isEmpty())
    assertEquals(0, legacyPack.chapter.officialLessonsCount)
    assertFalse(legacyPack.chapter.hasVisualDiagrams)
    assertNull(legacyPack.chapter.topics.first().lessonSections.first().diagram)

    // ۲) JSON جدید با تمرین و آزمون و پاسخ تشریحی مرحله‌به‌مرحله
    val step1 = SolutionStepExplanation(1, "تشخیص نوع عبارت", "(x + 2)(x + 5)", "از اتحاد جمله مشترک استفاده می‌کنیم.")
    val step2 = SolutionStepExplanation(2, "محاسبه جمله وسط و ثابت", "x² + (2+5)x + 2×5 = x² + 7x + 10", "ضریب x برابر جمع ۲ و ۵ است.")
    val exercise =
      PracticeQuestion(
        id = "ex_ch5_1",
        chapterId = "math9_ch5",
        topicId = "math9_ch5_t2",
        kind = PracticeKind.LESSON_EXERCISE,
        difficulty = PracticeDifficulty.INTERMEDIATE,
        inputMode = QuestionInputMode.SINGLE_CHOICE,
        prompt = "حاصل عبارت (x + 2)(x + 5) کدام است؟",
        options =
          listOf(
            PracticeOption("o1", "x² + 10", isCorrect = false, misconceptionHintId = "mis_common_term"),
            PracticeOption("o2", "x² + 7x + 10", isCorrect = true),
          ),
        finalAnswerSummary = "x² + 7x + 10",
        stepByStepSolution = listOf(step1, step2),
        commonPitfallNote = "جمله وسط (a+b)x را فراموش نکن.",
        relatedMisconceptionId = "mis_common_term",
      )
    val examQuestion =
      exercise.copy(
        id = "exam_ch5_1",
        kind = PracticeKind.CHAPTER_EXAM,
        difficulty = PracticeDifficulty.ADVANCED,
      )

    val extendedPack =
      ChapterCasesPack(
        schemaVersion = 2,
        chapter =
          Chapter(
            id = "math9_ch5",
            subjectId = "math_9",
            officialNumber = 5,
            title = "فصل ۵: عبارت‌های جبری",
            description = "شرح",
            targetCaseCount = 15,
            topics =
              listOf(
                Topic(
                  id = "math9_ch5_t2",
                  chapterId = "math9_ch5",
                  title = "اتحادها",
                  summary = "خلاصه",
                  objectives = listOf("یادگیری اتحاد جمله مشترک"),
                  lessonSections = listOf(LessonSection("تعریف", "متن")),
                  keyPoints = listOf("نکته"),
                  workedExamples = listOf(WorkedExample("w1", "مثال", "مسئله", listOf("گام"), "جواب", "دام")),
                  officialLessonNumber = 2,
                )
              ),
            officialLessonsCount = 3,
            hasVisualDiagrams = true,
          ),
        crimeSceneCases = emptyList(),
        teachDetectiveCases = listOf(sampleCaseForRule(TeachEvaluationRule.COMMON_TERM_BINOMIAL_PRODUCT)),
        practiceExercises = listOf(exercise),
        chapterExamQuestions = listOf(examQuestion),
      )

    val encoded = json.encodeToString(extendedPack)
    val decoded = json.decodeFromString<ChapterCasesPack>(encoded)
    assertEquals(1, decoded.practiceExercises.size)
    assertEquals(1, decoded.chapterExamQuestions.size)
    assertEquals(2, decoded.practiceExercises.first().stepByStepSolution.size)
    assertEquals(setOf("o2"), decoded.practiceExercises.first().correctOptionIds)

    val loadedCurriculum =
      LoadedCurriculum(
        versionName = "2.0",
        versionCode = 2,
        manifestChecksum = "abc",
        subject = SubjectMeta("math_9", "ریاضی نهم", "زیرعنوان", "چاپ رسمی", 0xFF000000),
        chapters = listOf(decoded.chapter),
        misconceptionCatalog = emptyList(),
        prerequisiteGraph = PrerequisiteGraph(emptyList(), emptyList()),
        crimeSceneCases = emptyList(),
        teachDetectiveCases = decoded.teachDetectiveCases,
        practiceQuestions = decoded.practiceExercises + decoded.chapterExamQuestions,
      )

    assertEquals(1, loadedCurriculum.exercisesForChapter("math9_ch5").size)
    assertEquals(1, loadedCurriculum.exercisesForTopic("math9_ch5_t2").size)
    assertEquals(1, loadedCurriculum.examQuestionsForChapter("math9_ch5").size)
  }

  private fun sampleCaseForRule(rule: TeachEvaluationRule) =
    TeachDetectiveCase(
      id = "teach_${rule.name.lowercase()}",
      chapterId = "math9_test",
      topicId = "math9_test_t1",
      title = rule.name,
      relatedMisconceptionId = "mis_test",
      detectiveWrongBelief = "باور آزمایشی کارآگاه",
      evaluationRule = rule,
      firstVarLabel = "a",
      secondVarLabel = "b",
      candidateFirstValues = listOf(0, 1, 2, 3),
      candidateSecondValues = listOf(0, 1, 2, 3),
      reasoningBlanks =
        listOf(
          ReasoningBlankStep(
            prompt = "چرا باور کارآگاه غلط است؟",
            options = listOf("دلیل درست", "دلیل غلط"),
            correctOption = "دلیل درست",
          )
        ),
      convincedMessage = "کاملاً متوجه شدم!",
    )
}
