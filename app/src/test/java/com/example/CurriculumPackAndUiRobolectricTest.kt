package com.example

import android.content.Context
import android.graphics.Paint
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.ContentPackLoader
import com.example.data.export.MentalProfilePdfExporter
import com.example.domain.engine.TeachDetectiveEngine
import com.example.domain.model.MentalProfileSummary
import com.example.domain.model.MathDiagramType
import com.example.domain.model.PracticeDifficulty
import com.example.domain.model.PracticeKind
import com.example.domain.model.ProbabilisticMisconceptionSignal
import com.example.domain.model.TeachEvaluationRule
import com.example.domain.model.TeacherReviewStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CurriculumPackAndUiRobolectricTest {

  @Test
  fun `offline curriculum packs pass sha256 verification and cover complete 8 chapters of grade 9 math`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val loader = ContentPackLoader(context)
      val curriculum = loader.loadCurriculum()

      assertEquals("math_9", curriculum.subject.id)
      assertEquals(8, curriculum.chapters.size)
      assertEquals((1..8).toList(), curriculum.chapters.map { it.officialNumber })

      // حفظ شناسه‌های قبلی فصل‌های ۴، ۵ و ۶ + پوشش کامل تمام ۲۹ درس رسمی ۸ فصل کتاب
      val allTopicIds = curriculum.chapters.flatMap { ch -> ch.topics.map { it.id } }.toSet()
      assertEquals(29, allTopicIds.size)
      assertTrue(
        listOf(
          "math9_ch1_t1", "math9_ch1_t2", "math9_ch1_t3", "math9_ch1_t4",
          "math9_ch2_t1", "math9_ch2_t2", "math9_ch2_t3",
          "math9_ch3_t1", "math9_ch3_t2", "math9_ch3_t3", "math9_ch3_t4",
          "math9_ch4_t1", "math9_ch4_t2", "math9_ch4_t3",
          "math9_ch5_t1", "math9_ch5_t2", "math9_ch5_t3", "math9_ch5_t4",
          "math9_ch6_t1", "math9_ch6_t2", "math9_ch6_t3", "math9_ch6_t4",
          "math9_ch7_t1", "math9_ch7_t2", "math9_ch7_t3", "math9_ch7_t4",
          "math9_ch8_t1", "math9_ch8_t2", "math9_ch8_t3",
        ).all { it in allTopicIds }
      )

      // ۱۰۵ صحنه جرم + ۲۸ پرونده به کارآگاه یاد بده + ۳۱ سوءبرداشت
      assertEquals(105, curriculum.crimeSceneCases.size)
      assertEquals(28, curriculum.teachDetectiveCases.size)
      assertEquals(31, curriculum.misconceptionCatalog.size)
      assertEquals(
        TeachEvaluationRule.entries.toSet(),
        curriculum.teachDetectiveCases.map { it.evaluationRule }.toSet(),
      )

      // ۹۶ تمرین درس‌محور + ۶۴ سوال آزمون فصل = ۱۶۰ سوال دارای پاسخ تشریحی مرحله‌به‌مرحله
      val exercises = curriculum.practiceQuestions.filter { it.kind == PracticeKind.LESSON_EXERCISE }
      val exams = curriculum.practiceQuestions.filter { it.kind == PracticeKind.CHAPTER_EXAM }
      assertEquals(96, exercises.size)
      assertEquals(64, exams.size)

      val catalogIds = curriculum.misconceptionCatalog.map { it.id }.toSet()
      assertEquals(160, curriculum.practiceQuestions.map { it.id }.toSet().size)

      // هر ۲۹ مبحث رسمی باید دست‌کم ۳ تمرین مستقل و هر فصل ۱۲ تمرین و ۸ سوال آزمون داشته باشد
      allTopicIds.forEach { topicId ->
        val topicExercises = curriculum.exercisesForTopic(topicId)
        assertTrue("Expected at least 3 exercises for $topicId", topicExercises.size >= 3)
      }
      curriculum.chapters.forEach { ch ->
        assertTrue(ch.hasVisualDiagrams)
        assertEquals(12, curriculum.exercisesForChapter(ch.id).size)
        assertEquals(8, curriculum.examQuestionsForChapter(ch.id).size)
        assertTrue(
          ch.topics.any { topic ->
            topic.lessonSections.any { it.diagram != null } || topic.workedExamples.any { it.diagram != null }
          }
        )
      }

      // کنترل ساختار پاسخ تشریحی، سطوح دشواری، نمودارها و ارجاعات معتبر سوءبرداشت برای تمام ۱۶۰ سوال
      assertEquals(
        setOf(PracticeDifficulty.BASIC, PracticeDifficulty.INTERMEDIATE, PracticeDifficulty.ADVANCED),
        exercises.map { it.difficulty }.toSet(),
      )
      curriculum.practiceQuestions.forEach { q ->
        assertTrue(q.topicId in allTopicIds)
        assertEquals(1, q.options.count { it.isCorrect })
        assertTrue(q.options.count { !it.isCorrect } >= 3)
        assertTrue("Question ${q.id} missing stepByStepSolution", q.stepByStepSolution.size >= 1)
        assertTrue("Question ${q.id} missing commonPitfallNote", q.commonPitfallNote.isNotBlank())
        assertTrue("Question ${q.id} missing finalAnswerSummary", q.finalAnswerSummary.isNotBlank())
        q.relatedMisconceptionId?.let { misId ->
          assertTrue("Unknown relatedMisconceptionId $misId in ${q.id}", misId in catalogIds)
        }
        q.options.filter { !it.isCorrect }.forEach { wrongOpt ->
          val hintId = wrongOpt.misconceptionHintId
          assertTrue("Wrong option in ${q.id} missing valid misconceptionHintId: $hintId", hintId != null && hintId in catalogIds)
        }
        q.diagram?.let { diag ->
          when (diag.type) {
            MathDiagramType.VENN_DIAGRAM -> assertNotNull(diag.vennSpec)
            MathDiagramType.NUMBER_LINE -> assertNotNull(diag.numberLineSpec)
            MathDiagramType.GEOMETRIC_TRIANGLES -> assertNotNull(diag.geometrySpec)
            MathDiagramType.COORDINATE_LINE_GRAPH -> assertNotNull(diag.coordinateSpec)
            MathDiagramType.SOLID_3D_FIGURE -> assertNotNull(diag.solid3dSpec)
            MathDiagramType.ALGEBRA_AREA_MODEL -> assertNotNull(diag.algebraAreaSpec)
          }
        }
      }

      // اطمینان از هماهنگی تمام ۲۸ پرونده «به کارآگاه یاد بده» با TeachDetectiveEngine
      val teachEngine = TeachDetectiveEngine()
      curriculum.teachDetectiveCases.forEach { tc ->
        assertTrue(tc.topicId in allTopicIds)
        assertTrue(tc.relatedMisconceptionId in catalogIds)
        assertFalse(tc.reasoningBlanks.isEmpty())
        val answerMap = tc.reasoningBlanks.mapIndexed { idx, blank -> idx to blank.correctOption }.toMap()
        val convincible =
          tc.candidateFirstValues.any { first ->
            tc.candidateSecondValues.any { second ->
              teachEngine.evaluate(tc, first, second, answerMap).isConvinced
            }
          }
        assertTrue("Teach case ${tc.id} should be convincible by at least one candidate pair", convincible)
      }

      val totalWorkedExamples = curriculum.chapters.sumOf { ch -> ch.topics.sumOf { it.workedExamples.size } }
      assertEquals(76, totalWorkedExamples)
      val totalLessonSections = curriculum.chapters.sumOf { ch -> ch.topics.sumOf { it.lessonSections.size } }
      assertEquals(77, totalLessonSections)
      curriculum.chapters.flatMap { it.topics }.forEach { topic ->
        assertTrue("Topic ${topic.id} should have lessonSections", topic.lessonSections.size >= 2)
        assertTrue("Topic ${topic.id} should have workedExamples", topic.workedExamples.size >= 2)
      }

      val graphNodeIds = curriculum.prerequisiteGraph.nodes.map { it.id }.toSet()
      assertEquals(34, graphNodeIds.size)
      assertTrue(allTopicIds.all { it in graphNodeIds })
      assertTrue(
        curriculum.misconceptionCatalog.any { it.reviewStatus == TeacherReviewStatus.TEACHER_APPROVED }
      )
      assertTrue(
        curriculum.misconceptionCatalog.any { it.reviewStatus == TeacherReviewStatus.DRAFT }
      )
      assertTrue(curriculum.prerequisiteGraph.nodes.any { it.isQuickReminderOnly })
    }

  @Test
  fun `offline pdf exporter builds complete RTL Persian summary sections and StaticLayout`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val exporter = MentalProfilePdfExporter(context)
    val summary =
      MentalProfileSummary(
        studentName = "سارا احمدی",
        totalAttempts = 12,
        overallAccuracyPercent = 83,
        solvedCasesCount = 9,
        convincedCasesCount = 4,
        topMisconceptions =
          listOf(
            ProbabilisticMisconceptionSignal(
              misconceptionId = "mis_alg_binomial_middle",
              title = "حذف جمله وسط در مربع مجموع",
              probability = 0.6f,
              statusLabel = "احتمال بالای سوءبرداشت",
              evidenceCount = 3,
              isDefinitive = true,
              isTeacherApproved = true,
              prerequisiteTopicId = "math9_ch5_t1",
            )
          ),
        strengthTopics = listOf("قوانین توان و نماد علمی"),
        needsPracticeTopics = listOf("معادله خط و شیب"),
        confidenceCalibrationNotes = listOf("هم‌خوانی اطمینان و پاسخ درست مطلوب است."),
        dueSm2Count = 1,
      )

    val sections = exporter.buildReportSections(summary)
    assertTrue(sections.studentSubtitle.contains("سارا احمدی"))
    assertTrue(sections.performanceLine.contains("83٪"))
    assertTrue(sections.misconceptionsLines.first().contains("حذف جمله وسط در مربع مجموع"))
    assertTrue(sections.strengthsText.contains("قوانین توان و نماد علمی"))
    assertTrue(sections.needsPracticeText.contains("معادله خط و شیب"))

    // بررسی ساخت StaticLayout راست‌به‌چپ روی متن فارسی بدون خطا
    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
    val layout =
      StaticLayout.Builder.obtain(sections.performanceLine, 0, sections.performanceLine.length, tp, 520)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setTextDirection(TextDirectionHeuristics.RTL)
        .build()
    assertTrue(layout.lineCount >= 1)
    assertTrue(layout.height > 0)
  }
}
